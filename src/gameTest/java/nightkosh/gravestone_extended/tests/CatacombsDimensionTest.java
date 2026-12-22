package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import nightkosh.gravestone_extended.core.GSDimensions;
import nightkosh.gravestone_extended.dimension.catacombs.ChunkGeneratorCatacombs;

final class CatacombsDimensionTest {
    static void check(GameTestHelper helper) {
        var level = helper.getLevel()
                .getServer()
                .getLevel(GSDimensions.CATACOMBS);
        if (level == null) {
            helper.fail("Catacombs dimension was not loaded");
            return;
        }

        var type = level.dimensionType();
        helper.assertTrue(level.getMinY() == 0 && level.getMaxY() == 255, "Catacombs height");
        helper.assertTrue(level.getSeaLevel() == 150, "Catacombs sea level");
        helper.assertTrue(type.hasFixedTime() && !type.hasSkyLight() && !level.canHaveWeather(),
                "Catacombs sky and weather");
        helper.assertTrue(type.coordinateScale() == 1, "Catacombs coordinate scale");
        var attributes = level.environmentAttributes();
        var bed = attributes.getValue(EnvironmentAttributes.BED_RULE, BlockPos.ZERO);
        var strawBed = attributes.getValue(EnvironmentAttributes.STRAW_BED_RULE, BlockPos.ZERO);
        helper.assertTrue(!bed.canSetSpawn(level) && !strawBed.canSetSpawn(level) &&
                !attributes.getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, BlockPos.ZERO),
                "Respawn must be disabled in the catacombs");
        helper.assertTrue(level.getChunkSource()
                .getGenerator() instanceof ChunkGeneratorCatacombs, "Catacombs generator");

        for (int coordinate : new int[]{-1, 0, 16}) {
            var column = new BlockPos(coordinate, 0, coordinate);
            var chunk = level.getChunkAt(column);
            helper.assertTrue(chunk.getAllStarts()
                    .isEmpty(), "Unexpected structure in catacombs");
            helper.assertTrue(level.getBiome(column)
                    .is(Biomes.THE_VOID), "Expected void biome");
            for (int y = 0; y < level.getMaxY(); y++) {
                var pos = column.above(y);
                helper.assertTrue(chunk.getBlockState(pos)
                        .is(Blocks.BEDROCK), "Expected bedrock at " + pos);
            }
            helper.assertTrue(level.isEmptyBlock(column.above(level.getMaxY())), "Expected air at Y=255");
        }
        helper.succeed();
    }
}
