package nightkosh.gravestone_extended.item.armor.bone;

import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneArmorTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ItemBoneHelmet extends AbstractBoneArmor {

    public ItemBoneHelmet(BoneArmorTier tier) {
        super(ArmorType.HELMET, tier);
    }
}
