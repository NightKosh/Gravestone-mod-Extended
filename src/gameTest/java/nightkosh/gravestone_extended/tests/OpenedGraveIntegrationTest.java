package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.worldgen.EGraveVariant;
import nightkosh.gravestone_extended.worldgen.SingleGraveFeature;

/** Tests opened-grave geometry and rejection before world modification. */
public final class OpenedGraveIntegrationTest {
    public static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new BlockPos(0, 5, 0));
        var feature = new SingleGraveFeature(false, EGraveVariant.OPENED);
        var directions = java.util.EnumSet.noneOf(Direction.class);
        for (int seed = 0; seed < 40; seed++) {
            prepare(helper, origin);
            helper.assertTrue(feature.place(level, level.getChunkSource()
                    .getGenerator(), RandomSource.create(seed), origin), "Opened grave placement failed");
            helper.assertTrue(level.getBlockEntity(origin) instanceof GraveStoneBlockEntity generatedGrave &&
                    generatedGrave.isSpawner(), "Inactive or missing grave at " + origin);
            var facing = level.getBlockState(origin)
                    .getValue(BlockGraveStone.FACING);
            directions.add(facing);
            for (int distance = 1; distance <= 2; distance++) {
                var column = origin.relative(facing, distance);
                var expected = distance == 1 ?
                        GSEBlocks.PILE_OF_BONES_SKULL :
                        GSEBlocks.PILE_OF_BONES;
                helper.assertTrue(level.getBlockState(column.below(2))
                        .is(expected.get()), "Wrong bones at the bottom of the pit");
                for (int height = -1; height <= 1; height++) {
                    helper.assertTrue(level.isEmptyBlock(column.above(height)), "Pit must be clear");
                }
            }
            helper.assertTrue(level.getBlockState(origin.below())
                    .is(Blocks.DIRT), "Gravestone support must remain intact");
        }
        helper.assertTrue(directions.size() == 4, "All four orientations must be covered");
        // Match the default superflat surface, including its negative world height.
        var flatOrigin = new BlockPos(origin.getX(), level.getMinY() + 4, origin.getZ());
        var registeredFeature = level.registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.FEATURE)
                .getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                        "gravestone_extended", "opened_grave_manual"));
        helper.assertTrue(registeredFeature != null, "Missing manual opened grave feature");
        for (int seed = 0; seed < 40; seed++) {
            prepare(helper, flatOrigin);
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    level.setBlockAndUpdate(flatOrigin.offset(x, -4, z), Blocks.BEDROCK.defaultBlockState());
                    level.setBlockAndUpdate(flatOrigin.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState());
                }
            }
            helper.assertTrue(registeredFeature.place(level, level.getChunkSource()
                    .getGenerator(), RandomSource.create(seed), flatOrigin),
                    "Registered manual opened grave failed on default superflat layers, seed " + seed);
        }
        for (var obstacle : new net.minecraft.world.level.block.Block[]{Blocks.CHEST, Blocks.WATER, Blocks.BEDROCK}) {
            prepare(helper, origin);
            for (var facing : Direction.Plane.HORIZONTAL) {
                level.setBlockAndUpdate(origin.relative(facing)
                        .below(), obstacle.defaultBlockState());
            }
            helper.assertTrue(!feature.place(level, level.getChunkSource()
                    .getGenerator(), RandomSource.create(1), origin), "Unsafe excavation must fail");
            helper.assertTrue(level.isEmptyBlock(origin), "Failed excavation must not leave a gravestone");
            for (var facing : Direction.Plane.HORIZONTAL) {
                helper.assertTrue(level.getBlockState(origin.relative(facing)
                        .below()).is(obstacle), "Failed excavation must preserve obstacles");
            }
        }
        var random = RandomSource.create(1);
        int opened = 0;
        for (int i = 0; i < 10000; i++) {
            if (EGraveVariant.RANDOM.resolve(random) == EGraveVariant.OPENED) {
                opened++;
            }
        }
        helper.assertTrue(opened > 2300 && opened < 2700, "Opened selection must be approximately 25%");
        helper.succeed();
    }

    private static void prepare(GameTestHelper helper, BlockPos origin) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -3; y <= 1; y++) {
                    var state = y < 0 ?
                            Blocks.DIRT.defaultBlockState() :
                            Blocks.AIR.defaultBlockState();
                    helper.getLevel()
                            .setBlockAndUpdate(origin.offset(x, y, z), state);
                }
            }
        }
    }
}
