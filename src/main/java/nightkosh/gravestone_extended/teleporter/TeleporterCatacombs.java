package nightkosh.gravestone_extended.teleporter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.core.GSEBlocks;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class TeleporterCatacombs {
    private static final int AVERAGE_EXIT = 12;
    private static final int LEGACY_EXIT_Y = 151;
    private static final int PORTAL_HEIGHT = 4;
    private static final int HALL_WIDTH = 3;

    public static boolean supports(Level level) {
        return level.dimension() == Level.OVERWORLD || level.dimension() == GSEDimensions.CATACOMBS;
    }

    @Nullable
    public static TeleportTransition destination(ServerLevel source, Entity entity, BlockPos pos) {
        if (!(entity instanceof ServerPlayer player) ||
                !supports(source) ||
                player.isVehicle() ||
                !player.canUsePortal(false) ||
                !isPortal(source, pos)) {
            return null;
        }
        boolean entering = source.dimension() == Level.OVERWORLD;
        var target = source.getServer().getLevel(entering ?
                GSEDimensions.CATACOMBS :
                Level.OVERWORLD);
        if (target == null || !source.isAllowedToEnterPortal(target) || !player.canTeleport(source, target)) {
            return null;
        }

        var axis = source.getBlockState(pos)
                .getValue(NetherPortalBlock.AXIS);
        var across = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        var anchor = bottomCorner(source, pos, across);
        if (anchor == null && !entering) {
            anchor = pos.immutable();
        }
        if (anchor == null || !target.getWorldBorder().isWithinBounds(anchor)) {
            return null;
        }

        float yaw = player.getYRot();
        BlockPos exit;
        if (entering) {
            exit = hallExit(target, anchor);
            if (!target.isInsideBuildHeight(exit) || !target.isInsideBuildHeight(exit.above())) {
                return null;
            }
            if (isPortal(target, exit)) {
                var landing = portalLanding(target, exit);
                if (landing == null) {
                    return null;
                }
                exit = landing.feet();
                yaw = landing.direction().toYRot();
            }
        } else {
            var landing = surfaceExit(source, target, anchor, across);
            if (landing != null) {
                exit = landing.feet();
                yaw = landing.direction().toYRot();
            } else {
                exit = nearestFloor(target, pos);
                if (exit == null) {
                    return null;
                }
            }
        }
        return new TeleportTransition(target, Vec3.atBottomCenterOf(exit), Vec3.ZERO, yaw, player.getXRot(),
                TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
    }

    private static BlockPos hallExit(ServerLevel caves, BlockPos anchor) {
        var hall = anchor.atY(GSEDimensions.CATACOMBS_EXIT_Y);
        var legacy = anchor.atY(LEGACY_EXIT_Y);
        if (!isPortal(caves, hall) && isPortal(caves, legacy)) {
            return legacy;
        }
        return hall;
    }

    @Nullable
    private static Landing surfaceExit(ServerLevel caves, ServerLevel world, BlockPos anchor, Direction across) {
        for (int lane = 0; lane < HALL_WIDTH; lane++) {
            var column = anchor.relative(across, lane);
            if (!isPortal(caves, column) || !world.getWorldBorder().isWithinBounds(column)) {
                break;
            }
            var landing = searchColumn(world, column, expectedPortalY(caves, world, column), pos -> {
                if (!isPortal(world, pos)) {
                    return null;
                }
                var base = portalBase(world, pos.mutable());
                var normal = portalLanding(world, base);
                if (normal != null) {
                    return normal;
                }
                // A manual portal may have a floor only at the ends or directly underneath.
                for (var side : Direction.Plane.HORIZONTAL) {
                    var feet = base.relative(side);
                    if (canStand(world, feet)) {
                        return new Landing(feet, side);
                    }
                }
                if (solidFloor(world, base) && (clear(world, base.above()) || isPortal(world, base.above()))) {
                    return new Landing(base, across.getClockWise());
                }
                return null;
            });
            if (landing != null) {
                return landing;
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos nearestFloor(ServerLevel world, BlockPos pos) {
        if (!world.getWorldBorder().isWithinBounds(pos)) {
            return null;
        }
        return searchColumn(world, pos, pos.getY(), feet -> canStand(world, feet) ? feet.immutable() : null);
    }

    @Nullable
    private static <T> T searchColumn(ServerLevel world, BlockPos column, int hint,
                                               java.util.function.Function<BlockPos, @Nullable T> check) {
        int min = world.getMinY();
        int max = world.getMaxY();
        int start = Math.clamp(hint, min, max);
        var cursor = new BlockPos.MutableBlockPos(column.getX(), start, column.getZ());
        for (int distance = 0; start + distance <= max || start - distance >= min; distance++) {
            if (start + distance <= max) {
                var result = check.apply(cursor.setY(start + distance));
                if (result != null) {
                    return result;
                }
            }
            if (distance > 0 && start - distance >= min) {
                var result = check.apply(cursor.setY(start - distance));
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static int expectedPortalY(ServerLevel caves, ServerLevel world, BlockPos anchor) {
        var links = caves.getChunkAt(anchor).getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get());
        if (links != null) {
            for (var link : links) {
                if (link.getX() == anchor.getX() && link.getZ() == anchor.getZ()) {
                    return link.getY();
                }
            }
        }
        return world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, anchor.getX(), anchor.getZ()) - AVERAGE_EXIT;
    }

    private static BlockPos portalBase(ServerLevel world, BlockPos.MutableBlockPos cursor) {
        while (cursor.getY() > world.getMinY() && isPortal(world, cursor.below())) {
            cursor.move(Direction.DOWN);
        }
        return cursor.immutable();
    }

    @Nullable
    private static BlockPos bottomCorner(ServerLevel level, BlockPos pos, Direction across) {
        var corner = pos.immutable();
        for (int i = 1; i < PORTAL_HEIGHT && isPortal(level, corner.below()); i++) {
            corner = corner.below();
        }
        var previous = across.getOpposite();
        for (int i = 1; i < HALL_WIDTH && isPortal(level, corner.relative(previous)); i++) {
            corner = corner.relative(previous);
        }
        if (isPortal(level, corner.below()) || isPortal(level, corner.relative(previous))) {
            return null;
        }
        return corner;
    }

    private static boolean isPortal(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).is(GSEBlocks.PORTAL_CATACOMBS.get());
    }

    private record Landing(BlockPos feet, Direction direction) {
    }

    @Nullable
    private static Landing portalLanding(ServerLevel level, BlockPos corner) {
        var axis = level.getBlockState(corner).getValue(NetherPortalBlock.AXIS);
        var across = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        for (int lane = 0; lane < HALL_WIDTH; lane++) {
            var portal = corner.relative(across, lane);
            if (!isPortal(level, portal)) {
                break;
            }
            for (var direction : List.of(across.getClockWise(), across.getCounterClockWise())) {
                var feet = portal.relative(direction);
                if (canStand(level, feet)) {
                    return new Landing(feet, direction);
                }
            }
        }
        return null;
    }

    private static boolean canStand(ServerLevel level, BlockPos feet) {
        return clear(level, feet) &&
                clear(level, feet.above()) &&
                solidFloor(level, feet);
    }

    private static boolean solidFloor(ServerLevel level, BlockPos feet) {
        var floor = feet.below();
        return level.isInsideBuildHeight(feet.above()) && level.isInsideBuildHeight(floor) &&
                level.getWorldBorder().isWithinBounds(feet) &&
                level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    private static boolean clear(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.COBWEB);
    }

}
