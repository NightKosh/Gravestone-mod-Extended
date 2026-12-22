package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSDimensions;
import nightkosh.gravestone_extended.dimension.catacombs.ChunkGeneratorCatacombs;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomType;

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
        checkArchitecture(helper, level);
        helper.succeed();
    }

    private static void checkArchitecture(GameTestHelper helper, ServerLevel level) {
        // Separate test rooms from the maze and space them by more than the longest hall.
        int x = 2048;
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (var type : RoomType.values()) {
                if (type == RoomType.PORTAL || type == RoomType.STAIRS) {
                    continue;
                }
                var origin = new BlockPos(x, 120, 2048);
                x += 32;
                var room = new Room(type, 3, origin, direction);
                new RoomBuilder(level, room).build();
                var right = direction.getClockWise();
                switch (type) {
                    case CORRIDOR -> expect(helper, level, origin, GSEBlocks.NIGHT_STONE.get());
                    case GRAVE_CORRIDOR -> expect(helper, level, origin.relative(direction, 2)
                            .relative(right, 2), Blocks.NETHER_BRICKS);
                    case TRAP_CORRIDOR -> {
                        var dispenser = origin.relative(direction, 2)
                                .relative(right, -3)
                                .above(2);
                        expect(helper, level, dispenser, Blocks.DISPENSER);
                        helper.assertTrue(level.getBlockState(dispenser)
                                .getValue(DispenserBlock.FACING) == right, "Dispenser facing");
                    }
                    case SPIDERS_CORRIDOR -> expect(helper, level, origin.relative(direction, 8),
                            GSEBlocks.NIGHT_STONE.get());
                    case CROSSING -> expect(helper, level, origin.relative(direction, 6)
                            .above(5), Blocks.CHISELED_STONE_BRICKS);
                    case CREEPER_ROOM -> expect(helper, level, origin.relative(direction, 2)
                            .below(7), GSEBlocks.BLIGHTWATER.get());
                    case ENDER_HALL -> {
                        expect(helper, level, origin.relative(direction, 18)
                                .relative(right, 2)
                                .above(2), Blocks.NETHER_BRICKS);
                        expect(helper, level, origin.relative(direction, 9)
                                .above(2), Blocks.NETHER_BRICKS);
                    }
                    case GRAVE_HALL -> expect(helper, level, origin.relative(direction, 6)
                            .relative(right, 3)
                            .above(3), Blocks.NETHER_BRICKS);
                    case STATUES_HALL -> expect(helper, level, origin.relative(direction, 12)
                            .relative(right, 5)
                            .above(3), Blocks.NETHER_BRICKS);
                    case BRIDGE -> expect(helper, level, origin.relative(direction, 3), Blocks.NETHER_BRICK_SLAB);
                    case TREASURY -> {
                        var wall = level.getBlockState(origin.above());
                        helper.assertTrue(wall.isSolidRender() && !wall.is(Blocks.BEDROCK), "Hidden door");
                    }
                    case WITHER_HALL -> {
                        expect(helper, level, origin.relative(direction, 18)
                                .above(3), Blocks.EMERALD_BLOCK);
                        expect(helper, level, origin.relative(direction, 22)
                                .above(7), Blocks.OBSIDIAN);
                        expect(helper, level, origin.relative(direction, 6)
                                .above(10), Blocks.NETHER_BRICKS);
                    }
                }
            }
        }
    }

    private static void expect(GameTestHelper helper, ServerLevel level, BlockPos pos, Block block) {
        helper.assertTrue(level.getBlockState(pos)
                .is(block), "Expected " + block + " at " + pos);
    }
}
