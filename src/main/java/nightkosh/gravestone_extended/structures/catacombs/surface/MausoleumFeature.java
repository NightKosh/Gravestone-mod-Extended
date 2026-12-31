package nightkosh.gravestone_extended.structures.catacombs.surface;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record MausoleumFeature(Direction facing) implements Feature {

    public static final MapCodec<MausoleumFeature> CODEC = Direction.CODEC
            .optionalFieldOf("facing", Direction.SOUTH)
            .xmap(MausoleumFeature::new, MausoleumFeature::facing);

    @Override
    public MapCodec<MausoleumFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (!(world instanceof ServerLevel level) || !Direction.Plane.HORIZONTAL.test(facing)) {
            return false;
        }
        int radius = CatacombsStructure.SIZE / 2;
        var mausoleum = new Mausoleum(origin.getX() - radius, origin.getY(), origin.getZ() - radius, facing);
        var corner = origin.offset(-radius, 0, -radius)
                .relative(facing.getOpposite(), CatacombsStructure.SIZE);
        var entrance = new MausoleumEntrance(corner.getX(), corner.getY(), corner.getZ(), facing);
        var box = BoundingBox.encapsulatingBoxes(List.of(mausoleum.getBoundingBox(), entrance.getBoundingBox()))
                .orElseThrow();
        var border = level.getWorldBorder();
        if (!border.isWithinBounds(box.minX(), box.minZ()) || !border.isWithinBounds(box.maxX(), box.maxZ())) {
            return false;
        }
        if (!level.isInsideBuildHeight(box.minY()) || !level.isInsideBuildHeight(box.maxY())) {
            return false;
        }
        var bounds = new BoundingBox(
                box.minX(), level.getMinY(), box.minZ(),
                box.maxX(), level.getMaxY(), box.maxZ());
        box.intersectingChunks().forEach(chunk -> level.getChunk(chunk.x(), chunk.z()));
        mausoleum.postProcess(level, level.structureManager(), generator, random, bounds, ChunkPos.containing(origin), origin);
        entrance.postProcess(level, level.structureManager(), generator, random, bounds, ChunkPos.containing(corner), origin);
        return true;
    }

}
