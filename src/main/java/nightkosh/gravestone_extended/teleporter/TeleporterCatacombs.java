package nightkosh.gravestone_extended.teleporter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import nightkosh.gravestone_extended.ModGravestoneExtended;
import nightkosh.gravestone_extended.core.GSDimensions;
import nightkosh.gravestone_extended.core.GSEBlocks;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletionException;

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
        return level.dimension() == Level.OVERWORLD || level.dimension() == GSDimensions.CATACOMBS;
    }

    public static @Nullable TeleportTransition destination(ServerLevel source, Entity entity, BlockPos pos) {
        if (!(entity instanceof ServerPlayer player) || !supports(source) || player.isVehicle() ||
                !player.canUsePortal(false) || !isPortal(source, pos)) {
            return null;
        }
        boolean entering = source.dimension() == Level.OVERWORLD;
        var target = source.getServer()
                .getLevel(entering
                        ? GSDimensions.CATACOMBS
                        : Level.OVERWORLD);
        if (target == null || !source.isAllowedToEnterPortal(target) || !player.canTeleport(source, target)) {
            return null;
        }

        var axis = source.getBlockState(pos)
                .getValue(NetherPortalBlock.AXIS);
        var across = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        var anchor = bottomCorner(source, pos, across);
        if (anchor == null || !target.getWorldBorder()
                .isWithinBounds(anchor)) {
            return null;
        }

        if (!existingChunk(target, anchor) || (entering && landing(source, anchor, across) == null)) {
            return null;
        }

        // Both portals share the lowest X/Z corner.
        var catacombs = entering
                ? target
                : source;
        var chunk = catacombs.getChunkAt(anchor);
        var links = chunk.getExistingDataOrNull(GSDimensions.RETURN_PORTALS.get());
        if (links == null) {
            return null;
        }
        var surface = links.stream()
                .filter(p -> p.getX() == anchor.getX() && p.getZ() == anchor.getZ())
                .findFirst()
                .orElse(null);

        if (surface == null || (entering && !anchor.equals(surface))) {
            return null;
        }
        var hall = anchor.atY(GSDimensions.CATACOMBS_EXIT_Y);
        // Keep existing links usable without rebuilding the room or overwriting player edits.
        if (!isPortal(catacombs, hall) && isPortal(catacombs, anchor.atY(LEGACY_EXIT_Y))) {
            hall = anchor.atY(LEGACY_EXIT_Y);
        }
        if (!entering && !anchor.equals(hall)) {
            return null;
        }
        var exit = entering
                ? hall
                : surface;
        if (!isPortal(target, exit) || target.getBlockState(exit)
                .getValue(NetherPortalBlock.AXIS) != axis) {
            return null;
        }
        var landing = landing(target, exit, across);
        if (landing == null) {
            return null;
        }
        return new TeleportTransition(target, Vec3.atBottomCenterOf(landing.feet()), Vec3.ZERO,
                landing.direction()
                        .toYRot(), player.getXRot(),
                TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
    }

    // A creative portal can point at untouched terrain. Only load a previously generated chunk.
    private static boolean existingChunk(ServerLevel level, BlockPos pos) {
        var chunk = ChunkPos.containing(pos);
        var source = level.getChunkSource();
        if (source.hasChunk(chunk.x(), chunk.z())) {
            return true;
        }
        var status = new CollectFields(new FieldSelector(StringTag.TYPE, SerializableChunkData.STATUS_TAG));
        try {
            source.chunkScanner()
                    .scanChunk(chunk, status)
                    .join();
        } catch (CompletionException e) {
            ModGravestoneExtended.LOGGER.warn("Could not check portal destination {} in {}", chunk, level.dimension(), e);
            return false;
        }
        return status.getResult() instanceof CompoundTag tag &&
                SerializableChunkData.getChunkStatusFromTag(tag) == ChunkStatus.FULL;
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
        return level.getBlockState(pos)
                .is(GSEBlocks.PORTAL_CATACOMBS.get());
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
