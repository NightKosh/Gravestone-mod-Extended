package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSERecipes {

    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ModInfo.ID);

    public static void register(IEventBus bus) {
        CONDITIONS.register("craftable_night_stone", () -> NightStoneRecipe.CODEC);
        CONDITIONS.register("craftable_thunder_stone", () -> ThunderStoneRecipe.CODEC);
        CONDITIONS.register(bus);
    }

    private record NightStoneRecipe() implements ICondition {
        private static final MapCodec<NightStoneRecipe> CODEC = MapCodec.unit(new NightStoneRecipe());

        @Override
        public boolean test(IContext context) {
            return GSEConfigs.CRAFTABLE_NIGHT_STONE.get();
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    private record ThunderStoneRecipe() implements ICondition {
        private static final MapCodec<ThunderStoneRecipe> CODEC = MapCodec.unit(new ThunderStoneRecipe());

        @Override
        public boolean test(IContext context) {
            return GSEConfigs.CRAFTABLE_THUNDER_STONE.get();
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }
    //TODO
//    public static void registration() {
//        if (ExtendedConfig.craftableWitherSpawner) {
//            GameRegistry.addShapedRecipe(new ResourceLocation(ModInfo.ID, "wither_spawner"), GROUP, new ItemStack(GSBlock.SPAWNER, 1, EnumSpawner.WITHER_SPAWNER.ordinal()),
//                    "bcb", "cec", "cbc",
//                    'c', new ItemStack(GSBlock.SKULL_CANDLE_WITHER, 1),
//                    'b', new ItemStack(Items.DYE, 1, EnumDyeColor.WHITE.getDyeDamage()), 'e', Items.ENDER_EYE);
//        }
//        if (ExtendedConfig.craftableSpawners) {
//            GameRegistry.addShapedRecipe(new ResourceLocation(ModInfo.ID, "skeleton_spawner"), GROUP, new ItemStack(GSBlock.SPAWNER, 1, EnumSpawner.SKELETON_SPAWNER.ordinal()),
//                    "bcb", "cec", "cbc",
//                    'c', new ItemStack(GSBlock.SKULL_CANDLE_SKELETON, 1),
//                    'b', new ItemStack(Items.DYE, 1, EnumDyeColor.WHITE.getDyeDamage()), 'e', Items.ENDER_EYE);
//
//            GameRegistry.addShapedRecipe(new ResourceLocation(ModInfo.ID, "zombie_spawner"), GROUP, new ItemStack(GSBlock.SPAWNER, 1, EnumSpawner.ZOMBIE_SPAWNER.ordinal()),
//                    "bcb", "cec", "cbc",
//                    'c', new ItemStack(GSBlock.SKULL_CANDLE_ZOMBIE, 1),
//                    'b', new ItemStack(Items.DYE, 1, EnumDyeColor.WHITE.getDyeDamage()), 'e', Items.ENDER_EYE);
//
//            GameRegistry.addShapedRecipe(new ResourceLocation(ModInfo.ID, "spider_spawner"), GROUP, new ItemStack(GSBlock.SPAWNER, 1, EnumSpawner.SPIDER_SPAWNER.ordinal()),
//                    "www", "ses", "www",
//                    'w', Blocks.WEB, 's', Items.SPIDER_EYE, 'e', Items.ENDER_EYE);
//        }
//    }

}
