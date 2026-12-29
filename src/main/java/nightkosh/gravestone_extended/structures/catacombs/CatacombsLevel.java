package nightkosh.gravestone_extended.structures.catacombs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;

import java.util.ArrayList;
import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsLevel {
    private static final int MAX_LAYOUT_ATTEMPTS = 32;
    private final RandomSource random;
    private final List<Room> rooms = new ArrayList<>();
    private final List<Space> occupied = new ArrayList<>();
    private final List<Room.Exit> required = new ArrayList<>();
    private final List<Room.Exit> optional = new ArrayList<>();

    private CatacombsLevel(RandomSource random) {
        this.random = random;
    }

    public static List<Room> plan(BlockPos exit, Direction direction, long seed) {
        var random = RandomSource.create(seed);
        for (int attempt = 0; attempt < MAX_LAYOUT_ATTEMPTS; attempt++) {
            var layout = new CatacombsLevel(random);
            layout.add(Room.portal(exit, direction));
            if (layout.buildLevels()) {
                return List.copyOf(layout.rooms);
            }
        }
        return List.of();
    }

    private boolean buildLevels() {
        var starts = new ArrayList<Room>();
        for (int level = 1; level <= CatacombsUnderground.LEVELS_COUNT; level++) {
            int target = GSEConfigs.CATACOMBS_SIZES.get(level - 1)
                    .sample(random);
            int start = rooms.size();
            // The stairs themselves already occupy both floors. Their reserved landings start this floor.
            for (var room : starts) {
                rooms.add(room);
                optional.addAll(room.exits());
            }
            starts.clear();
            while (rooms.size() - start < target) {
                int before = rooms.size();
                var wave = List.copyOf(required);
                var previous = new ArrayList<>(optional);
                required.clear();
                optional.clear();
                for (var exit : wave) {
                    extend(exit, level, before - start);
                }
                // One successful optional exit per wave. Failed exits are permanently closed.
                while (!previous.isEmpty()) {
                    if (extend(takeRandom(previous), level, before - start)) {
                        break;
                    }
                }
                optional.addAll(previous);
                // TODO Only join branches where both rooms expose matching doorways.
                if (rooms.size() == before) {
                    return false;
                }
            }
            if (!finish(level, starts)) {
                return false;
            }
        }
        return true;
    }

    private boolean extend(Room.Exit exit, int level, int placed) {
        var kind = CatacombsComponentsFactory.choose(exit, random, level, placed);
        var room = exit.next(kind, level);
        if (kind != ERoomType.CORRIDOR && !fits(room)) {
            room = exit.next(ERoomType.CORRIDOR, level);
        }
        if (fits(room)) {
            add(room);
            return true;
        }
        return false;
    }

    private void add(Room room) {
        rooms.add(room);
        occupied.add(new Space(room));
        if (room.type().branches()) {
            required.addAll(room.exits());
        } else {
            optional.addAll(room.exits());
        }
    }

    private record Space(Room room, BoundingBox blocks, BoundingBox limits) {
        Space(Room room) {
            this(room, room.bounds(), room.planningBounds());
        }

        boolean conflicts(Space other) {
            if (room.level() != other.room.level()) {
                return blocks.intersects(other.blocks);
            }
            // Legacy canBePlacedHere ignores one extra row along the new component's travel axis.
            boolean alongX = room.forward().getAxis() == Direction.Axis.X;
            int insetX = alongX ? 1 : 0;
            int insetZ = alongX ? 0 : 1;
            var box = other.limits;
            if (limits.maxX() - insetX > box.minX() &&
                    limits.minX() + insetX < box.maxX() &&
                    limits.maxZ() - insetZ > box.minZ() &&
                    limits.minZ() + insetZ < box.maxZ()) {
                return true;
            }
            // The trap's dispensers sit in its outer walls. Keep both out of later masonry.
            if (other.room.type() == ERoomType.TRAP_CORRIDOR && blocks.intersects(other.blocks)) {
                var trap = other.room;
                var center = trap.entrance().relative(trap.forward(), ERoomType.TRAP_CORRIDOR.length / 2);
                var across = trap.forward().getClockWise();
                int radius = ERoomType.TRAP_CORRIDOR.width / 2;
                if (blocks.isInside(center.relative(across, radius)) ||
                        blocks.isInside(center.relative(across, -radius))) {
                    return true;
                }
            }
            // Only the outermost layer of blocks may be shared.
            var previous = other.blocks;
            return blocks.maxX() > previous.minX() &&
                    blocks.minX() < previous.maxX() &&
                    blocks.maxZ() > previous.minZ() &&
                    blocks.minZ() < previous.maxZ();
        }
    }

    private boolean fits(Room room) {
        var candidate = new Space(room);
        for (var existing : occupied) {
            if (candidate.conflicts(existing)) {
                return false;
            }
        }
        return true;
    }

    private boolean finish(int level, List<Room> starts) {
        boolean last = level == CatacombsUnderground.LEVELS_COUNT;
        int wanted = last ?
                1 :
                stairCount(required.size()) + stairCount(optional.size());
        for (var exits : List.of(required, optional)) {
            while (!exits.isEmpty() && wanted > 0) {
                var exit = takeRandom(exits);
                var kind = last ?
                        ERoomType.WITHER_HALL :
                        ERoomType.STAIRS;
                var end = exit.next(kind, level);
                if (fits(end)) {
                    if (last) {
                        add(end);
                        return true;
                    }
                    var landing = end.exits()
                            .getFirst()
                            .next(ERoomType.CORRIDOR, level + 1);
                    if (fits(landing)) {
                        occupied.add(new Space(end));
                        rooms.add(end);
                        occupied.add(new Space(landing));
                        starts.add(landing);
                        wanted--;
                    }
                }
            }
            exits.clear();
        }
        return !starts.isEmpty();
    }

    // TODO Revisit stair density after playtesting. Keep the legacy distribution for each exit pool.
    private int stairCount(int available) {
        return available <= 1 ?
                available :
                1 + random.nextInt(available - 1);
    }

    private Room.Exit takeRandom(List<Room.Exit> exits) {
        int index = random.nextInt(exits.size());
        var chosen = exits.get(index);
        exits.set(index, exits.getLast());
        exits.removeLast();
        return chosen;
    }

}
