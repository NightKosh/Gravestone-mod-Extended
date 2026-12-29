package nightkosh.gravestone_extended.item.tools.axe;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class ItemBoneAxe extends Item implements IBoneAxe {

    public ItemBoneAxe() {
        this(BoneToolTier.BASIC);
    }

    public ItemBoneAxe(BoneToolTier tier) {
        super(properties(tier));
    }

    // Vanilla axe attack damage and speed depend on the material.
    private static Properties properties(BoneToolTier tier) {
        var properties = tier.properties("axe");
        if (tier == BoneToolTier.NETHERITE) {
            return properties.axe(tier.material(), 5.0F, -3.0F);
        }
        return properties.axe(tier.material(), 7.0F, -3.2F);
    }
}
