package nightkosh.gravestone_extended.item.tools.hoe;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class ItemBoneHoe extends Item implements IBoneHoe {

    public ItemBoneHoe() {
        this(BoneToolTier.BASIC);
    }

    public ItemBoneHoe(BoneToolTier tier) {
        super(properties(tier));
    }

    // Vanilla hoe attack damage and speed depend on the material.
    private static Properties properties(BoneToolTier tier) {
        var properties = tier.properties("hoe");
        if (tier == BoneToolTier.NETHERITE) {
            return properties.hoe(tier.material(), -4.0F, 0.0F);
        }
        return properties.hoe(tier.material(), -1.0F, -2.0F);
    }
}
