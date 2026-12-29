package nightkosh.gravestone_extended.item.armor.bone;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneArmorTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public abstract class AbstractBoneArmor extends Item implements IBoneArmor {

    protected AbstractBoneArmor(ArmorType type, BoneArmorTier tier) {
        super(properties(type, tier));
    }

    private static Item.Properties properties(ArmorType type, BoneArmorTier tier) {
        var properties = new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, tier.itemId(type)))
                .humanoidArmor(tier.material(type), type);
        if (tier == BoneArmorTier.NETHERITE) {
            properties.fireResistant();
        }
        return properties;
    }
}
