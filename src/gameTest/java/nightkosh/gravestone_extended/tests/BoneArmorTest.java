package nightkosh.gravestone_extended.tests;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEItems;
import nightkosh.gravestone_extended.core.GSEMaterials;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.item.armor.bone.IBoneArmor;

final class BoneArmorTest {
    static void check(GameTestHelper helper) {
        checkPiece(helper, ArmorType.HELMET, ItemTags.HEAD_ARMOR, Items.NETHERITE_HELMET,
                GSEItems.BONE_HELMET.get(), GSEItems.NETHERITE_BONE_HELMET.get());
        checkPiece(helper, ArmorType.CHESTPLATE, ItemTags.CHEST_ARMOR, Items.NETHERITE_CHESTPLATE,
                GSEItems.BONE_CHESTPLATE.get(), GSEItems.NETHERITE_BONE_CHESTPLATE.get());
        checkPiece(helper, ArmorType.LEGGINGS, ItemTags.LEG_ARMOR, Items.NETHERITE_LEGGINGS,
                GSEItems.BONE_LEGGINGS.get(), GSEItems.NETHERITE_BONE_LEGGINGS.get());
        checkPiece(helper, ArmorType.BOOTS, ItemTags.FOOT_ARMOR, Items.NETHERITE_BOOTS,
                GSEItems.BONE_BOOTS.get(), GSEItems.NETHERITE_BONE_BOOTS.get());
        helper.succeed();
    }

    private static void checkPiece(GameTestHelper helper, ArmorType type, TagKey<Item> tag,
                                   Item netherite, Item basic, Item netheriteBone) {
        checkStats(helper, basic, type, tag, ArmorMaterials.LEATHER);
        checkStats(helper, netheriteBone, type, tag, ArmorMaterials.NETHERITE);
        helper.assertTrue(new ItemStack(basic).isValidRepairItem(new ItemStack(GSEBlocks.BONE_BLOCK.get())),
                "Missing bone block repair " + type);
        helper.assertTrue(new ItemStack(netheriteBone).isValidRepairItem(new ItemStack(Items.NETHERITE_INGOT)),
                "Missing netherite repair " + type);

        var level = helper.getLevel();
        var recipes = level.getServer()
                .getRecipeManager();
        var recipeId = Identifier.fromNamespaceAndPath(GSEModInfo.ID, "armor/bone/" + type.getName());
        var recipe = recipes.byKey(ResourceKey.create(Registries.RECIPE, recipeId))
                .orElseThrow()
                .value();
        helper.assertTrue(recipe instanceof ShapedRecipe shaped && shaped.assemble(CraftingInput.EMPTY)
                .is(basic), "Wrong recipe output " + type);

        var upgradeId = Identifier.fromNamespaceAndPath(GSEModInfo.ID, "armor/bone/netherite_" + type.getName());
        var upgrade = recipes.byKey(ResourceKey.create(Registries.RECIPE, upgradeId))
                .orElseThrow()
                .value();
        var base = new ItemStack(netherite);
        var enchantment = level.registryAccess()
                .getOrThrow(Enchantments.UNBREAKING);
        var name = Component.literal("Test armor");
        base.set(DataComponents.CUSTOM_NAME, name);
        base.enchant(enchantment, 2);
        base.setDamageValue(17);
        var input = new SmithingRecipeInput(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                base, new ItemStack(basic));
        if (upgrade instanceof SmithingTransformRecipe smithing && smithing.matches(input, level)) {
            var result = smithing.assemble(input);
            helper.assertTrue(result.is(netheriteBone) && result.getDamageValue() == base.getDamageValue() &&
                    name.equals(result.get(DataComponents.CUSTOM_NAME)) && result.getEnchantments()
                    .getLevel(enchantment) == 2, "Wrong smithing result " + type);
        } else {
            helper.fail("Wrong smithing ingredients " + type);
        }
    }

    private static void checkStats(GameTestHelper helper, Item item, ArmorType type, TagKey<Item> tag,
                                   ArmorMaterial reference) {
        var stack = new ItemStack(item);
        var slot = type.getSlot();
        helper.assertTrue(item instanceof IBoneArmor && stack.is(tag), "Wrong armor type " + type);
        var equipment = stack.get(DataComponents.EQUIPPABLE);
        helper.assertTrue(equipment != null && equipment.slot() == slot && equipment.assetId()
                .orElseThrow()
                .identifier()
                .equals(GSEMaterials.boneArmorId(type)), "Wrong equipment asset or slot " + type);
        var modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        helper.assertTrue(modifiers != null && modifiers.compute(Attributes.ARMOR, 0, slot) == reference.defense().get(type) &&
                modifiers.compute(Attributes.ARMOR_TOUGHNESS, 0, slot) == reference.toughness() &&
                modifiers.compute(Attributes.KNOCKBACK_RESISTANCE, 0, slot) == reference.knockbackResistance(), "Wrong armor attributes " + type);
        helper.assertTrue(stack.getMaxDamage() == type.getDurability(reference.durability()) && stack.get(DataComponents.ENCHANTABLE)
                .value() == reference.enchantmentValue(), "Wrong durability or enchantability " + type);
        helper.assertTrue(stack.has(DataComponents.DAMAGE_RESISTANT) == (reference == ArmorMaterials.NETHERITE),
                "Wrong fire resistance " + type);
    }
}
