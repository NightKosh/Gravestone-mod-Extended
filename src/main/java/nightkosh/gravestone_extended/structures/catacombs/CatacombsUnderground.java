package nightkosh.gravestone_extended.structures.catacombs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.structures.catacombs.dimension.CatacombsPortal;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsUnderground {
    public static final int LEVELS_COUNT = 4;
    // Finish the current room before yielding. Chunk loading may take longer than the budget.
    private static final long TICK_BUDGET = TimeUnit.MILLISECONDS.toNanos(5);

    public record Construction(BlockPos entrance, List<Room> rooms, boolean checked, int next) {
        public static final Codec<Construction> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("entrance")
                        .forGetter(Construction::entrance),
                Room.CODEC.listOf()
                        .fieldOf("rooms")
                        .forGetter(Construction::rooms),
                Codec.BOOL.fieldOf("checked")
                        .forGetter(Construction::checked),
                Codec.INT.fieldOf("next")
                        .forGetter(Construction::next))
                .apply(instance, Construction::new));
    }

    private CatacombsUnderground() {
    }

    public static void build(ServerLevel surface, BlockPos entrance, Direction direction) {
        var server = surface.getServer();
        if (surface.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!server.isSameThread()) {
            server.execute(() -> build(surface, entrance, direction));
            return;
        }
        var level = server.getLevel(GSEDimensions.CATACOMBS);
        if (level == null) {
            return;
        }
        var exit = entrance.atY(GSEDimensions.CATACOMBS_EXIT_Y);
        var links = level.getChunkAt(exit).getExistingDataOrNull(GSEDimensions.RETURN_PORTALS.get());
        if (links != null && links.stream().anyMatch(link -> sameColumn(link, entrance))) {
            return;
        }
        var type = GSEDimensions.CATACOMBS_QUEUE.get();
        var pending = level.getData(type);
        if (pending.stream().anyMatch(job -> sameColumn(job.entrance(), entrance))) {
            return;
        }
        var rooms = CatacombsLevel.plan(exit, direction, level.getSeed() + Mth.getSeed(exit));
        if (rooms.isEmpty()) {
            LOGGER.warn("No complete catacombs layout found for {}", entrance);
            return;
        }
        LOGGER.info("Planned {} catacombs components at {}", rooms.size(), exit);
        var queue = new ArrayList<>(pending);
        queue.add(new Construction(entrance.immutable(), rooms, false, 0));
        level.setData(type, List.copyOf(queue));
    }

    private static boolean sameColumn(BlockPos first, BlockPos second) {
        return first.getX() == second.getX() && first.getZ() == second.getZ();
    }

    public static void tick(ServerLevel level) {
        var type = GSEDimensions.CATACOMBS_QUEUE.get();
        var pending = level.getExistingDataOrNull(type);
        if (pending == null || pending.isEmpty()) {
            return;
        }
        var job = pending.getFirst();
        var rooms = job.rooms();
        int next = job.next();
        boolean checked = job.checked();
        long start = System.nanoTime();
        do {
            var room = rooms.get(next);
            var builder = new RoomBuilder(level, room);
            // Preflight the entire layout, then recheck each room before overwriting bedrock.
            var built = checked ?
                    rooms.subList(0, next) :
                    List.<Room>of();
            if (!builder.untouched(built)) {
                LOGGER.warn("Catacombs at {} blocked by occupied volume {}", job.entrance(), room.bounds());
                level.setData(type, List.copyOf(pending.subList(1, pending.size())));
                return;
            }
            if (checked) {
                if (next == 0 || rooms.get(next - 1).level() != room.level()) {
                    LOGGER.info("Starting catacombs level {} at {}", room.level(), room.entrance());
                }
                if (room.type() == RoomType.PORTAL) {
                    var exit = job.entrance().atY(GSEDimensions.CATACOMBS_EXIT_Y);
                    if (!CatacombsPortal.create(level, exit, room.forward())) {
                        LOGGER.warn("Cannot place catacombs portal at {}", exit);
                        level.setData(type, List.copyOf(pending.subList(1, pending.size())));
                        return;
                    }
                } else {
                    // At the portal the row behind the shared wall contains the iron grilles.
                    var portal = rooms.getFirst().bounds();
                    builder.build(!portal.isInside(room.entrance()));
                }
                if (next + 1 == rooms.size() || rooms.get(next + 1).level() != room.level()) {
                    LOGGER.info("Finished catacombs level {}", room.level());
                }
            }
            next++;
            if (next == rooms.size()) {
                if (checked) {
                    finish(level, job);
                    level.setData(type, List.copyOf(pending.subList(1, pending.size())));
                    return;
                }
                checked = true;
                next = 0;
            }
        } while (System.nanoTime() - start < TICK_BUDGET);
        var queue = new ArrayList<>(pending);
        queue.set(0, new Construction(job.entrance(), rooms, checked, next));
        level.setData(type, List.copyOf(queue));
    }

    private static void finish(ServerLevel level, Construction job) {
        var chunk = level.getChunkAt(job.entrance());
        var type = GSEDimensions.RETURN_PORTALS.get();
        var links = new ArrayList<>(chunk.getData(type));
        links.add(job.entrance());
        chunk.setData(type, List.copyOf(links));
        LOGGER.info("Finished catacombs at {} with {} components", job.entrance(), job.rooms().size());
    }
}
