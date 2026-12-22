package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEConfigs;

final class NightStoneTest {
    private static final long DAY_START = 3 * 24000L;

    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var clock = level.registryAccess()
                .getOrThrow(WorldClocks.OVERWORLD);
        var clocks = level.getServer()
                .clockManager();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var pos = helper.absolutePos(BlockPos.ZERO.above());
        var stone = GSEBlocks.NIGHT_STONE.get();
        var state = stone.defaultBlockState();
        long original = level.getOverworldClockTime();
        boolean enabled = GSEConfigs.ENABLE_NIGHT_STONE.get();
        try {
            GSEConfigs.ENABLE_NIGHT_STONE.set(true);
            for (var test : new int[][]{{0, 12000}, {11999, 12000}, {12000, 12000}, {15000, 15000},
                    {20000, 20000}, {20001, 14000}, {22499, 14000}, {22500, 22500}, {22501, 12000}}) {
                clocks.setTotalTicks(clock, DAY_START + test[0]);
                stone.stepOn(level, pos, state, player);
                helper.assertTrue(level.getOverworldClockTime() == DAY_START + test[1], "Night Stone at " + test[0]);
            }
            GSEConfigs.ENABLE_NIGHT_STONE.set(false);
            clocks.setTotalTicks(clock, DAY_START);
            stone.stepOn(level, pos, state, player);
            helper.assertTrue(level.getOverworldClockTime() == DAY_START, "Disabled Night Stone");
        } finally {
            clocks.setTotalTicks(clock, original);
            GSEConfigs.ENABLE_NIGHT_STONE.set(enabled);
        }

        var recipe = ResourceKey.create(Registries.RECIPE, GSEBlocks.NIGHT_STONE_RK.identifier());
        helper.assertTrue(level.recipeAccess()
                .byKey(recipe)
                .isPresent() == GSEConfigs.CRAFTABLE_NIGHT_STONE.get(), "Night Stone recipe");
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        var drops = Block.getDrops(state, level, pos, null, player, pick);
        helper.assertTrue(drops.size() == 1 && drops.getFirst()
                .is(Items.NETHER_BRICKS), "Ordinary pickaxe");
        pick.enchant(level.registryAccess()
                .getOrThrow(Enchantments.SILK_TOUCH), 1);
        var silkDrops = Block.getDrops(state, level, pos, null, player, pick);
        helper.assertTrue(silkDrops.size() == 1 && silkDrops.getFirst()
                .is(stone.asItem()), "Silk Touch");
        helper.succeed();
    }
}
