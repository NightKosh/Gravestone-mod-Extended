package nightkosh.gravestone_extended.tests;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.GameType;
import nightkosh.gravestone_extended.core.GSEItems;

final class CostumeTest {
    static void check(GameTestHelper helper) {
        checkSlot(helper, ArmorType.HELMET, ItemTags.HEAD_ARMOR,
                GSEItems.MUMMY_HELMET.get(), GSEItems.SWAMP_THING_HELMET.get(), GSEItems.DIVING_HELMET.get());
        checkSlot(helper, ArmorType.CHESTPLATE, ItemTags.CHEST_ARMOR,
                GSEItems.MUMMY_CHESTPLATE.get(), GSEItems.SWAMP_THING_CHESTPLATE.get(), GSEItems.DIVING_CHESTPLATE.get());
        checkSlot(helper, ArmorType.LEGGINGS, ItemTags.LEG_ARMOR,
                GSEItems.MUMMY_LEGGINGS.get(), GSEItems.SWAMP_THING_LEGGINGS.get(), GSEItems.DIVING_LEGGINGS.get());
        checkSlot(helper, ArmorType.BOOTS, ItemTags.FOOT_ARMOR,
                GSEItems.MUMMY_BOOTS.get(), GSEItems.SWAMP_THING_BOOTS.get(), GSEItems.DIVING_BOOTS.get());
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var helmet = new ItemStack(GSEItems.DIVING_HELMET.get());
        player.setAirSupply(0);
        helmet.inventoryTick(helper.getLevel(), player, null);
        helper.assertTrue(player.getAirSupply() == 0, "Carried helmet grants air");
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        helmet.inventoryTick(helper.getLevel(), player, EquipmentSlot.HEAD);
        helper.assertTrue(player.getAirSupply() == player.getMaxAirSupply(), "Equipped helmet fails to restore air");
        helper.succeed();
    }

    private static void checkSlot(GameTestHelper helper, ArmorType type, TagKey<Item> tag, Item... pieces) {
        for (var item : pieces) {
            var material = item == GSEItems.DIVING_HELMET.get()
                    ? ArmorMaterials.IRON
                    : ArmorMaterials.LEATHER;
            var repair = material == ArmorMaterials.IRON
                    ? Items.IRON_INGOT
                    : Items.LEATHER;
            var id = BuiltInRegistries.ITEM.getKey(item);
            var stack = new ItemStack(item);
            var equipment = stack.get(DataComponents.EQUIPPABLE);
            helper.assertTrue(stack.is(tag) && equipment != null && equipment.slot() == type.getSlot() &&
                    equipment.assetId()
                            .orElseThrow()
                            .identifier()
                            .equals(id), "Wrong costume slot or asset " + id);
            var defense = stack.get(DataComponents.ATTRIBUTE_MODIFIERS)
                    .compute(Attributes.ARMOR, 0, type.getSlot());
            helper.assertTrue(defense == material.defense().get(type) &&
                    stack.getMaxDamage() == type.getDurability(material.durability()) &&
                    stack.isValidRepairItem(new ItemStack(repair)), "Wrong costume material " + id);
        }
    }
}
