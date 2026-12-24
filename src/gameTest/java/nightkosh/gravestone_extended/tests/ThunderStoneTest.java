package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEConfigs;

final class ThunderStoneTest {
    private static final int STORM_TICKS = 10000;
    private static final int RENEWAL_THRESHOLD = 1000;

    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var server = level.getServer();
        var weather = level.getWeatherData();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var pos = helper.absolutePos(BlockPos.ZERO.above());
        var stone = GSEBlocks.THUNDER_STONE.get();
        var state = stone.defaultBlockState();
        int clearTime = weather.getClearWeatherTime();
        int rainTime = weather.getRainTime();
        int thunderTime = weather.getThunderTime();
        boolean raining = weather.isRaining();
        boolean thundering = weather.isThundering();
        boolean enabled = GSEConfigs.ENABLE_THUNDER_STONE.get();
        try {
            server.setWeatherParameters(STORM_TICKS, 0, false, false);
            GSEConfigs.ENABLE_THUNDER_STONE.set(false);
            stone.stepOn(level, pos, state, player);
            helper.assertTrue(!weather.isThundering() && !weather.isRaining(), "Disabled Thunder Stone");
            GSEConfigs.ENABLE_THUNDER_STONE.set(true);
            stone.stepOn(level, pos, state, player);
            helper.assertTrue(weather.isThundering() && weather.isRaining() && weather.getClearWeatherTime() == 0 &&
                    weather.getRainTime() == STORM_TICKS && weather.getThunderTime() == STORM_TICKS, "Start storm");
            weather.setThunderTime(RENEWAL_THRESHOLD);
            stone.stepOn(level, pos, state, player);
            helper.assertTrue(weather.getThunderTime() == RENEWAL_THRESHOLD, "Renewed too early");
            weather.setThunderTime(RENEWAL_THRESHOLD - 1);
            stone.stepOn(level, pos, state, player);
            helper.assertTrue(weather.getThunderTime() == STORM_TICKS, "Storm not renewed");
        } finally {
            server.setWeatherParameters(clearTime, rainTime, raining, thundering);
            weather.setThunderTime(thunderTime);
            GSEConfigs.ENABLE_THUNDER_STONE.set(enabled);
        }

        var recipe = ResourceKey.create(Registries.RECIPE, GSEBlocks.THUNDER_STONE_RK.identifier());
        helper.assertTrue(level.recipeAccess()
                .byKey(recipe)
                .isPresent() == GSEConfigs.CRAFTABLE_THUNDER_STONE.get(), "Thunder Stone recipe");
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        var drops = Block.getDrops(state, level, pos, null, player, pick);
        helper.assertTrue(drops.size() == 1 && drops.getFirst()
                .is(Items.STONE_BRICKS), "Ordinary pickaxe");
        pick.enchant(level.registryAccess()
                .getOrThrow(Enchantments.SILK_TOUCH), 1);
        var silkDrops = Block.getDrops(state, level, pos, null, player, pick);
        helper.assertTrue(silkDrops.size() == 1 && silkDrops.getFirst()
                .is(stone.asItem()), "Silk Touch");
        helper.succeed();
    }
}
