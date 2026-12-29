package nightkosh.gravestone_extended.teleporter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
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
    private static final int LEGACY_EXIT_Y = 151;
    private static final int PORTAL_HEIGHT = 4;
    private static final int HALL_WIDTH = 3;

    private TeleporterCatacombs() {
    }

    public static boolean supports(Level level) {
        return level.dimension() == Level.OVERWORLD || level.dimension() == GSEDimensions.CATACOMBS;
    }

    public static @Nullable TeleportTransition destination(ServerLevel source, Entity entity, BlockPos pos) {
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
        if (anchor == null || !target.getWorldBorder().isWithinBounds(anchor)) {
            return null;
        }

        var exit = entering ?
                hallExit(target, anchor) :
                surfaceExit(source, anchor);
        if (!target.isInsideBuildHeight(exit) || !target.isInsideBuildHeight(exit.above())) {
            return null;
        }

        // A standalone creative portal may lead straight into bedrock. Never carve or repair the exit.
        float yaw = player.getYRot();
        if (isPortal(target, exit)) {
            var exitAxis = target.getBlockState(exit)
                    .getValue(NetherPortalBlock.AXIS);
            var landing = landing(target, exit, Direction.get(Direction.AxisDirection.POSITIVE, exitAxis));
            if (landing == null) {
                return null;
            }
            exit = landing.feet();
            yaw = landing.direction()
                    .toYRot();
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

    private static BlockPos surfaceExit(ServerLevel caves, BlockPos anchor) {
        var links = caves.getChunkAt(anchor)
                .getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get());
        return (links == null) ?
                anchor :
                links.stream()
                        .filter(p -> p.getX() == anchor.getX() && p.getZ() == anchor.getZ())
                        .findFirst()
                        .orElse(anchor);
    }

    private static @Nullable BlockPos bottomCorner(ServerLevel level, BlockPos pos, Direction across) {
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

    private static @Nullable Landing landing(ServerLevel level, BlockPos corner, Direction across) {
        for (int lane = 0; lane < HALL_WIDTH; lane++) {
            var portal = corner.relative(across, lane);
            if (!isPortal(level, portal)) {
                break;
            }
            for (var direction : List.of(across.getClockWise(), across.getCounterClockWise())) {
                var feet = portal.relative(direction);
                var floor = feet.below();
                if (level.isInsideBuildHeight(feet.above()) && level.getWorldBorder()
                        .isWithinBounds(feet) && level.getBlockState(floor)
                        .isFaceSturdy(level, floor, Direction.UP) && clear(level, feet) && clear(level, feet.above())) {
                    return new Landing(feet, direction);
                }
            }
        }
        return null;
    }

    private static boolean clear(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.COBWEB);
    }

}
