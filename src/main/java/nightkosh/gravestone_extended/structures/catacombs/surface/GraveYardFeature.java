package nightkosh.gravestone_extended.structures.catacombs.surface;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record GraveYardFeature(Direction facing) implements Feature {
    public static final MapCodec<GraveYardFeature> CODEC = Direction.CODEC.optionalFieldOf("facing", Direction.SOUTH)
            .xmap(GraveYardFeature::new, GraveYardFeature::facing);

    @Override
    public MapCodec<GraveYardFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (!(world instanceof ServerLevel level) || !Direction.Plane.HORIZONTAL.test(facing)) {
            return false;
        }
        int radius = CatacombsStructure.SIZE / 2;
        var yard = new GraveYard(origin.getX() - radius, origin.getY(), origin.getZ() - radius, facing);
        var box = yard.getBoundingBox();
        var border = level.getWorldBorder();
        if (!border.isWithinBounds(box.minX(), box.minZ()) || !border.isWithinBounds(box.maxX(), box.maxZ())) {
            return false;
        }
        // /place feature only requires the immediate neighbours of the origin to be loaded.
        box.intersectingChunks()
                .forEach(chunk -> level.getChunk(chunk.x(), chunk.z()));
        yard.build(level, box);
        return true;
    }

}
