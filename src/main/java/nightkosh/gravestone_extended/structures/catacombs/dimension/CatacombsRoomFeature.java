package nightkosh.gravestone_extended.structures.catacombs.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record CatacombsRoomFeature(RoomType room, int level, Direction facing) implements Feature {
    public static final MapCodec<CatacombsRoomFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(RoomType::values)
                    .fieldOf("room")
                    .forGetter(CatacombsRoomFeature::room),
            Codec.intRange(1, CatacombsUnderground.LEVELS_COUNT)
                    .optionalFieldOf("level", 1)
                    .forGetter(CatacombsRoomFeature::level),
            Direction.CODEC.optionalFieldOf("facing", Direction.SOUTH)
                    .forGetter(CatacombsRoomFeature::facing)
    ).apply(instance, CatacombsRoomFeature::new));

    @Override
    public MapCodec<CatacombsRoomFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        // Only direct placement may replace existing blocks. Never run this in a generation region.
        if (!(world instanceof ServerLevel server) || !Direction.Plane.HORIZONTAL.test(facing)) {
            return false;
        }
        var plan = new Room(room, level, origin, facing);
        var builder = new RoomBuilder(server, plan);
        if (!builder.fits()) {
            return false;
        }
        if (room == RoomType.PORTAL) {
            // Invert Room.portal: the anchor is the lower portal block with the smaller horizontal coordinate.
            var across = Direction.get(Direction.AxisDirection.POSITIVE, facing.getClockWise()
                    .getAxis());
            var portal = origin.above()
                    .relative(facing)
                    .relative(across.getOpposite());
            CatacombsPortal.place(server, portal, facing, plan.bounds());
        } else {
            builder.build(false);
        }
        return true;
    }
}
