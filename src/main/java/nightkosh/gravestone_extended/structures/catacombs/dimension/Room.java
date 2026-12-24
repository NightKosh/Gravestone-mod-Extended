package nightkosh.gravestone_extended.structures.catacombs.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsBaseComponent.ComponentSide;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
// Entrance is the center of the first row of floor blocks, not the player's feet.
public record Room(RoomType type, int level, BlockPos entrance, Direction forward) {
    public static final Codec<Room> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StringRepresentable.fromEnum(RoomType::values)
                    .fieldOf("type")
                    .forGetter(Room::type),
            Codec.INT.fieldOf("level")
                    .forGetter(Room::level),
            BlockPos.CODEC.fieldOf("entrance")
                    .forGetter(Room::entrance),
            Direction.CODEC.fieldOf("forward")
                    .forGetter(Room::forward))
            .apply(instance, Room::new));

    public static Room portal(BlockPos corner, Direction direction) {
        var across = Direction.get(Direction.AxisDirection.POSITIVE, direction.getClockWise().getAxis());
        var entrance = corner.below()
                .relative(across)
                .relative(direction.getOpposite());
        return new Room(RoomType.PORTAL, 1, entrance, direction);
    }

    public BoundingBox bounds() {
        return BoundingBox.orientBox(entrance.getX(), entrance.getY(), entrance.getZ(),
                -type.width / 2, -type.belowFloor, 0, type.width, type.height, type.length, forward);
    }

    // The old generator used inclusive extents, sometimes counting the extra block beyond a wall.
    // These are placement limits only. Construction and bedrock checks use the actual block spans.
    public BoundingBox planningBounds() {
        int width = switch (type) {
            case ENDER_HALL, GRAVE_HALL, TRAP_CORRIDOR, TREASURY -> type.width;
            default -> type.width + 1;
        };
        int length = switch (type) {
            case ENDER_HALL, GRAVE_HALL, BRIDGE -> type.length;
            default -> type.length + 1;
        };
        return BoundingBox.orientBox(entrance.getX(), entrance.getY(), entrance.getZ(),
                -type.width / 2, -type.belowFloor, 0, width, type.height, length, forward);
    }

    public record Exit(RoomType from, ComponentSide side, BlockPos start, Direction direction) {
        public Room next(RoomType kind, int level) {
            return new Room(kind, level, start, direction);
        }
    }

    public List<Exit> exits() {
        if (type == RoomType.TREASURY || type == RoomType.WITHER_HALL) {
            return List.of();
        }
        // All passages share a wall except the landing beyond the final stair.
        int distance = (type == RoomType.STAIRS) ?
                type.length :
                type.length - 1;
        var end = entrance.relative(forward, distance);
        if (type == RoomType.STAIRS) {
            end = end.below(type.belowFloor);
        }
        var front = new Exit(type, ComponentSide.FRONT, end, forward);
        if (type.branches() || type == RoomType.CORRIDOR) {
            return List.of(front,
                    side(ComponentSide.LEFT, forward.getCounterClockWise()),
                    side(ComponentSide.RIGHT, forward.getClockWise()));
        }
        return List.of(front);
    }

    private Exit side(ComponentSide side, Direction direction) {
        var start = entrance.relative(forward, type.length / 2)
                .relative(direction, type.width / 2);
        return new Exit(type, side, start, direction);
    }
}
