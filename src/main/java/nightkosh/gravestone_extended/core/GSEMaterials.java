package nightkosh.gravestone_extended.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEMaterials {

    private static final String BONE_PREFIX = "bone_";

    public enum Costume {
        MUMMY("mummy_"),
        SWAMP_THING("swamp_thing_"),
        DIVING("diving_");

        private final String prefix;

        Costume(String prefix) {
            this.prefix = prefix;
        }

        public Item.Properties properties(ArmorType type) {
            return properties(type, ArmorMaterials.LEATHER);
        }

        public Item.Properties properties(ArmorType type, ArmorMaterial reference) {
            var id = Identifier.fromNamespaceAndPath(GSEModInfo.ID, prefix + type.getName());
            var material = new ArmorMaterial(reference.durability(), reference.defense(), reference.enchantmentValue(),
                    reference.equipSound(), reference.toughness(), reference.knockbackResistance(),
                    reference.repairIngredient(), ResourceKey.create(EquipmentAssets.ROOT_ID, id));
            return new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id))
                    .humanoidArmor(material, type);
        }
    }

    public enum BoneArmorTier {
        BASIC(BONE_PREFIX, ArmorMaterials.LEATHER,
                TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(GSEModInfo.ID, "repairs_bone_armor"))),
        NETHERITE("netherite_bone_", ArmorMaterials.NETHERITE, ArmorMaterials.NETHERITE.repairIngredient());

        private final String prefix;
        private final ArmorMaterial reference;
        private final TagKey<Item> repair;

        BoneArmorTier(String prefix, ArmorMaterial reference, TagKey<Item> repair) {
            this.prefix = prefix;
            this.reference = reference;
            this.repair = repair;
        }

        public Identifier itemId(ArmorType type) {
            return Identifier.fromNamespaceAndPath(GSEModInfo.ID, prefix + type.getName());
        }

        public ArmorMaterial material(ArmorType type) {
            return new ArmorMaterial(reference.durability(), reference.defense(), reference.enchantmentValue(),
                    reference.equipSound(), reference.toughness(), reference.knockbackResistance(),
                    repair, ResourceKey.create(EquipmentAssets.ROOT_ID, boneArmorId(type)));
        }
    }

    // Both tiers share one equipment asset per slot.
    public static Identifier boneArmorId(ArmorType type) {
        return Identifier.fromNamespaceAndPath(GSEModInfo.ID, BONE_PREFIX + type.getName());
    }

    private static ToolMaterial basicToolMaterial() {
        var stone = ToolMaterial.STONE;
        return new ToolMaterial(stone.incorrectBlocksForDrops(), stone.durability(), stone.speed(),
                stone.attackDamageBonus(), stone.enchantmentValue(),
                TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(GSEModInfo.ID, "repairs_bone_tools")));
    }

    public enum BoneToolTier {
        BASIC(BONE_PREFIX, basicToolMaterial()),
        NETHERITE("netherite_bone_", ToolMaterial.NETHERITE);

        private final String prefix;
        private final ToolMaterial material;

        BoneToolTier(String prefix, ToolMaterial material) {
            this.prefix = prefix;
            this.material = material;
        }

        public Item.Properties properties(String tool) {
            var id = Identifier.fromNamespaceAndPath(GSEModInfo.ID, prefix + tool);
            var properties = new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, id));
            if (this == NETHERITE) {
                properties.fireResistant();
            }
            return properties;
        }

        public ToolMaterial material() {
            return material;
        }
    }
}
