package nightkosh.gravestone_extended.core;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.gravestone_extended.helper.GSEEnchantmentHelper;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSETabs {

    public static final DeferredRegister<CreativeModeTab> GSE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GSEModInfo.ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MEMORIALS =
            GSE_TAB.register("gravestone_extended_enchanted_memorials", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(GSEBlocks.MEMORIALS.getFirst().get()))
                    .title(Component.translatable("tab.gravestone_extended.memorials"))
                    .displayItems((parameters, output) ->
                            GSEBlocks.MEMORIALS.forEach(block -> output.accept(block.get())))
                    .build()
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ENCHANTED_SKULLS =
            GSE_TAB.register("gravestone_extended_enchanted_skulls", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(GSEItems.ENCHANTED_SKELETON_SKULL.get()))
                    .title(Component.translatable("tab.gravestone_extended.skulls"))
                    .displayItems((parameters, output) -> {
                        // skeleton skulls
                        parameters.holders()
                                .lookup(Registries.ENCHANTMENT)
                                .ifPresent(registryLookup ->
                                        generateEnchantedBooks(output, registryLookup, GSEItems.ENCHANTED_SKELETON_SKULL.get()));

                        // wither skulls
                        parameters.holders()
                                .lookup(Registries.ENCHANTMENT)
                                .ifPresent(registryLookup ->
                                        generateEnchantedBooks(output, registryLookup, GSEItems.ENCHANTED_WITHER_SKULL.get()));
                    }).build()
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GRAVESTONE_EXTENDED =
            GSE_TAB.register("gravestone_extended_items_and_blocks", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(GSEItems.IMP_SKULL.get()))
                    .title(Component.translatable("tab.gravestone_extended.items"))
                    .displayItems((parameters, output) -> {

                        // tools and armor
                        output.accept(GSEItems.BONE_SWORD.get());
                        output.accept(GSEItems.NETHERITE_BONE_SWORD.get());
                        output.accept(GSEItems.BONE_SHIELD.get());

                        output.accept(GSEItems.BONE_PICKAXE.get());
                        output.accept(GSEItems.NETHERITE_BONE_PICKAXE.get());
                        output.accept(GSEItems.BONE_AXE.get());
                        output.accept(GSEItems.NETHERITE_BONE_AXE.get());
                        output.accept(GSEItems.BONE_SHOVEL.get());
                        output.accept(GSEItems.NETHERITE_BONE_SHOVEL.get());
                        output.accept(GSEItems.BONE_HOE.get());
                        output.accept(GSEItems.NETHERITE_BONE_HOE.get());
                        output.accept(GSEItems.BONE_FISHING_POLE.get());
                        output.accept(GSEItems.WITHERED_FISHING_POLE.get());

                        output.accept(GSEItems.BONE_HELMET.get());
                        output.accept(GSEItems.BONE_CHESTPLATE.get());
                        output.accept(GSEItems.BONE_LEGGINGS.get());
                        output.accept(GSEItems.BONE_BOOTS.get());

                        output.accept(GSEItems.NETHERITE_BONE_HELMET.get());
                        output.accept(GSEItems.NETHERITE_BONE_CHESTPLATE.get());
                        output.accept(GSEItems.NETHERITE_BONE_LEGGINGS.get());
                        output.accept(GSEItems.NETHERITE_BONE_BOOTS.get());

                        output.accept(GSEItems.MUMMY_HELMET.get());
                        output.accept(GSEItems.MUMMY_CHESTPLATE.get());
                        output.accept(GSEItems.MUMMY_LEGGINGS.get());
                        output.accept(GSEItems.MUMMY_BOOTS.get());

                        output.accept(GSEItems.SWAMP_THING_HELMET.get());
                        output.accept(GSEItems.SWAMP_THING_CHESTPLATE.get());
                        output.accept(GSEItems.SWAMP_THING_LEGGINGS.get());
                        output.accept(GSEItems.SWAMP_THING_BOOTS.get());

                        output.accept(GSEItems.DIVING_HELMET.get());
                        output.accept(GSEItems.DIVING_CHESTPLATE.get());
                        output.accept(GSEItems.DIVING_LEGGINGS.get());
                        output.accept(GSEItems.DIVING_BOOTS.get());

                        // keys
                        output.accept(GSEItems.CEMETERY_KEY.get());
                        if (parameters.hasPermissions()) {
                            output.accept(GSEItems.CEMETERY_KEY_SERVER.get());
                        }

                        // compasses
                        output.accept(GSEItems.SLIME_CHUNK.get());
                        output.accept(GSEItems.IMP_SKULL.get());
                        output.accept(GSEItems.ENDER_SKULL.get());
                        output.accept(GSEItems.FROZEN_MIRROR.get());

                        // liquid
                        output.accept(GSEItems.BLIGHTWATER_BUCKET.get());

                        // altar
                        output.accept(GSEBlocks.ALTAR.get());

                        // corpses
                        output.accept(GSEItems.CORPSE_VILLAGER.get());
                        output.accept(GSEItems.CORPSE_DOG.get());
                        output.accept(GSEItems.CORPSE_CAT.get());
                        output.accept(GSEItems.CORPSE_HORSE.get());

                        // skull candles
                        output.accept(GSEBlocks.SKULL_CANDLE_SKELETON.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_STRAY.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_BOGGED.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_PARCHED.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_WITHER.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_ZOMBIE.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_HUSK.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_FROSTBITE.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_DROWNED.get());
                        output.accept(GSEBlocks.SKULL_CANDLE_PIGLIN.get());

                        // haunted chests
                        output.accept(GSEBlocks.CHEST_WITH_BATS.get());
                        output.accept(GSEBlocks.CHEST_WITH_SKELETON.get());
                        output.accept(GSEBlocks.CHEST_WITH_GHOST.get());

                        // spawners
                        output.accept(GSEBlocks.SPAWNER_SKELETON.get());
                        output.accept(GSEBlocks.SPAWNER_STRAY.get());
                        output.accept(GSEBlocks.SPAWNER_BOGGED.get());
                        output.accept(GSEBlocks.SPAWNER_PARCHED.get());
                        output.accept(GSEBlocks.SPAWNER_WITHER.get());
                        output.accept(GSEBlocks.SPAWNER_ZOMBIE.get());
                        output.accept(GSEBlocks.SPAWNER_HUSK.get());
                        output.accept(GSEBlocks.SPAWNER_FROSTBITE.get());
                        output.accept(GSEBlocks.SPAWNER_DROWNED.get());
                        output.accept(GSEBlocks.SPAWNER_PIGLIN.get());
                        output.accept(GSEBlocks.SPAWNER_SPIDER.get());

                        output.accept(GSEBlocks.WITHERED_GLASS.get());
                        output.accept(GSEBlocks.WITHERED_BRICKS.get());

                        output.accept(GSEBlocks.FROZEN_LAVA.get());

                        output.accept(GSEBlocks.PORTAL_CATACOMBS.get());
                        output.accept(GSEBlocks.NIGHT_STONE.get());
                        output.accept(GSEBlocks.THUNDER_STONE.get());
                        output.accept(GSEBlocks.GALLOWS.get());
                        output.accept(GSEBlocks.GIBBET.get());
                        output.accept(GSEBlocks.STOCKS.get());
                        output.accept(GSEBlocks.BURNING_STAKE.get());

                        // pile of bones
                        output.accept(GSEBlocks.PILE_OF_BONES.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_SKELETON.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_STRAY.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_BOGGED.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_PARCHED.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_WITHER.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_ZOMBIE.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_HUSK.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_FROSTBITE.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_DROWNED.get());
                        output.accept(GSEBlocks.PILE_OF_BONES_SKULL_PIGLIN.get());

                        // bone blocks
                        output.accept(GSEBlocks.BONE_BLOCK.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL.get());
                        output.accept(GSEBlocks.BONE_SLAB.get());
                        output.accept(GSEBlocks.BONE_STAIRS.get());

                        output.accept(GSEBlocks.BONE_BLOCK_SKELETON_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_SKELETON_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_STRAY_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_STRAY_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_BOGGED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_BOGGED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_PARCHED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_PARCHED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_WITHER_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_WITHER_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_ZOMBIE_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_ZOMBIE_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_HUSK_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_HUSK_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_FROSTBITE_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_FROSTBITE_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_DROWNED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_DROWNED_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_PIGLIN_CRAWLER.get());
                        output.accept(GSEBlocks.BONE_BLOCK_SKULL_PIGLIN_CRAWLER.get());
                    }).build()
            );

    private static void generateEnchantedBooks(
            CreativeModeTab.Output output, HolderLookup<Enchantment> enchantments, Item skull) {
        enchantments.listElements()
                .map(reference -> GSEEnchantmentHelper.createSkull(reference, skull))
                .forEach(stack -> output.accept(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
    }

    public static void register(IEventBus modEventBus) {
        GSE_TAB.register(modEventBus);
    }

}
