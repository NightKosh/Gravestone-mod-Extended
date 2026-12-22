package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEFeatures;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsPiece;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class Mausoleum extends CatacombsPiece {
    private static final int HEIGHT = 9;

    public Mausoleum(int x, int floor, int z, Direction direction) {
        super(GSEFeatures.MAUSOLEUM.get(), makeBoundingBox(x, floor, z, direction,
                CatacombsStructure.SIZE, HEIGHT, CatacombsStructure.SIZE), CatacombsStructure.SIZE, CatacombsStructure.SIZE, direction);
    }

    public Mausoleum(CompoundTag tag) {
        super(GSEFeatures.MAUSOLEUM.get(), tag);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        var stoneBricks = new StoneBricks();
        generateAirBox(level, bounds, 2, 1, 2, 11, 5, 11);
        generateAirBox(level, bounds, 1, 1, 0, 12, 5, 1);
        generateAirBox(level, bounds, 6, 0, 6, 7, 0, 8);

        webs(level, bounds, random, 4, 1, 4, 9, 3, 9);
        // brick floor
        generateBox(level, bounds, 3, 0, 3, 10, 0, 10, false, random, stoneBricks);

        // nether floor
        fill(level, bounds, 5, 0, 3, 5, 0, 10, NETHER_BRICK);
        fill(level, bounds, 8, 0, 3, 8, 0, 10, NETHER_BRICK);
        fill(level, bounds, 3, 0, 5, 5, 0, 5, NETHER_BRICK);
        fill(level, bounds, 8, 0, 5, 10, 0, 5, NETHER_BRICK);
        fill(level, bounds, 3, 0, 8, 5, 0, 8, NETHER_BRICK);
        fill(level, bounds, 8, 0, 8, 10, 0, 8, NETHER_BRICK);

        // nether walls
        fill(level, bounds, 2, 0, 1, 2, 4, 2, NETHER_BRICK);
        fill(level, bounds, 1, 0, 2, 1, 4, 2, NETHER_BRICK);
        fill(level, bounds, 5, 0, 1, 5, 4, 2, NETHER_BRICK);
        fill(level, bounds, 8, 0, 1, 8, 4, 2, NETHER_BRICK);
        fill(level, bounds, 11, 0, 1, 11, 4, 2, NETHER_BRICK);
        fill(level, bounds, 12, 0, 2, 12, 4, 2, NETHER_BRICK);
        fill(level, bounds, 2, 0, 11, 2, 4, 12, NETHER_BRICK);
        fill(level, bounds, 1, 0, 11, 1, 4, 11, NETHER_BRICK);
        fill(level, bounds, 5, 0, 11, 5, 4, 12, NETHER_BRICK);
        fill(level, bounds, 8, 0, 11, 8, 4, 12, NETHER_BRICK);
        fill(level, bounds, 11, 0, 12, 11, 4, 12, NETHER_BRICK);
        fill(level, bounds, 11, 0, 11, 12, 4, 11, NETHER_BRICK);
        fill(level, bounds, 1, 0, 5, 2, 4, 5, NETHER_BRICK);
        fill(level, bounds, 11, 0, 5, 12, 4, 5, NETHER_BRICK);
        fill(level, bounds, 1, 0, 8, 2, 4, 8, NETHER_BRICK);
        fill(level, bounds, 11, 0, 8, 12, 4, 8, NETHER_BRICK);

        // brick walls
        generateBox(level, bounds, 3, 0, 2, 4, 4, 2, false, random, stoneBricks);
        generateBox(level, bounds, 6, 3, 2, 7, 4, 2, false, random, stoneBricks);
        generateBox(level, bounds, 9, 0, 2, 10, 4, 2, false, random, stoneBricks);
        generateBox(level, bounds, 3, 0, 11, 4, 4, 11, false, random, stoneBricks);
        generateBox(level, bounds, 6, 0, 11, 7, 4, 11, false, random, stoneBricks);
        generateBox(level, bounds, 9, 0, 11, 10, 4, 11, false, random, stoneBricks);
        generateBox(level, bounds, 2, 0, 3, 2, 4, 4, false, random, stoneBricks);
        generateBox(level, bounds, 2, 0, 6, 2, 4, 7, false, random, stoneBricks);
        generateBox(level, bounds, 2, 0, 9, 2, 4, 10, false, random, stoneBricks);
        generateBox(level, bounds, 11, 0, 3, 11, 4, 4, false, random, stoneBricks);
        generateBox(level, bounds, 11, 0, 6, 11, 4, 7, false, random, stoneBricks);
        generateBox(level, bounds, 11, 0, 9, 11, 4, 10, false, random, stoneBricks);

        fill(level, bounds, 6, 0, 2, 7, 0, 2, GSEBlocks.NIGHT_STONE.get()
                .defaultBlockState());

        // brick columns
        generateBox(level, bounds, 5, 1, 5, 5, 4, 5, false, random, stoneBricks);
        generateBox(level, bounds, 8, 1, 5, 8, 4, 5, false, random, stoneBricks);
        generateBox(level, bounds, 5, 1, 8, 5, 4, 8, false, random, stoneBricks);
        generateBox(level, bounds, 8, 1, 8, 8, 4, 8, false, random, stoneBricks);

        // roof 1
        fill(level, bounds, 0, 5, 0, 0, 5, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 13, 5, 0, 13, 5, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 2, 5, 0, 11, 5, 0, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 2, 5, 13, 11, 5, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 1, 5, 1, 12, 5, 12, NETHER_BRICK);
        placeBlock(level, NETHER_BRICK, 1, 5, 0, bounds);
        placeBlock(level, NETHER_BRICK, 12, 5, 0, bounds);
        placeBlock(level, NETHER_BRICK, 1, 5, 13, bounds);
        placeBlock(level, NETHER_BRICK, 12, 5, 13, bounds);

        // roof 2
        fill(level, bounds, 2, 6, 0, 2, 6, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 11, 6, 0, 11, 6, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 3, 6, 0, 3, 6, 13, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 10, 6, 0, 10, 6, 13, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 3, 6, 1, 10, 6, 1, NETHER_BRICK);
        fill(level, bounds, 3, 6, 12, 10, 6, 12, NETHER_BRICK);

        // roof 3
        fill(level, bounds, 4, 7, 0, 4, 7, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 9, 7, 0, 9, 7, 13, NETHERBRICK_SLAB_BOTTOM);
        fill(level, bounds, 5, 7, 0, 5, 7, 13, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 8, 7, 0, 8, 7, 13, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 5, 7, 1, 8, 7, 1, NETHER_BRICK);
        fill(level, bounds, 5, 7, 12, 8, 7, 12, NETHER_BRICK);

        // roof 4
        fill(level, bounds, 6, 8, 0, 7, 8, 13, NETHERBRICK_SLAB_BOTTOM);

        for (int x = 2; x < 12; x++) {
            for (int z = 2; z < 12; z++) {
                fillColumnDown(level, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), x, -1, z, bounds);
            }
        }

        fillColumnDown(level, NETHER_BRICK, 2, -1, 1, bounds);
        fillColumnDown(level, NETHER_BRICK, 5, -1, 1, bounds);
        fillColumnDown(level, NETHER_BRICK, 8, -1, 1, bounds);
        fillColumnDown(level, NETHER_BRICK, 11, -1, 1, bounds);
        fillColumnDown(level, NETHER_BRICK, 2, -1, 12, bounds);
        fillColumnDown(level, NETHER_BRICK, 5, -1, 12, bounds);
        fillColumnDown(level, NETHER_BRICK, 8, -1, 12, bounds);
        fillColumnDown(level, NETHER_BRICK, 11, -1, 12, bounds);
        fillColumnDown(level, NETHER_BRICK, 1, -1, 2, bounds);
        fillColumnDown(level, NETHER_BRICK, 1, -1, 5, bounds);
        fillColumnDown(level, NETHER_BRICK, 1, -1, 8, bounds);
        fillColumnDown(level, NETHER_BRICK, 1, -1, 11, bounds);
        fillColumnDown(level, NETHER_BRICK, 12, -1, 2, bounds);
        fillColumnDown(level, NETHER_BRICK, 12, -1, 5, bounds);
        fillColumnDown(level, NETHER_BRICK, 12, -1, 8, bounds);
        fillColumnDown(level, NETHER_BRICK, 12, -1, 11, bounds);
        spawnBats(level, bounds, random);
    }

    private void spawnBats(WorldGenLevel level, BoundingBox bounds, RandomSource random) {
        int attempts = random.nextIntBetweenInclusive(3, 10);
        for (int i = 0; i < attempts; i++) {
            var pos = getWorldPos(random.nextIntBetweenInclusive(5, 9), 1, random.nextIntBetweenInclusive(5, 9));
            if (bounds.isInside(pos) && level.isEmptyBlock(pos) &&
                    Bat.checkBatSpawnRules(EntityTypes.BAT, level, EntitySpawnReason.STRUCTURE, pos, random)) {
                var bat = EntityTypes.BAT.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (bat != null) {
                    bat.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                    level.addFreshEntity(bat);
                }
            }
        }
    }

    public CatacombsEntrance descent(RandomSource random) {
        return CatacombsEntrance.create(getWorldPos(5, 0, 5), getOrientation(), random);
    }
}
