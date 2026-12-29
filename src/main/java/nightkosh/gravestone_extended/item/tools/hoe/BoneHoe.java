package nightkosh.gravestone_extended.item.tools.hoe;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class BoneHoe extends Item implements IBoneHoe {

    public BoneHoe() {
        this(BoneToolTier.BASIC);
    }

    public BoneHoe(BoneToolTier tier) {
        super(properties(tier));
    }

    // Vanilla hoe attack damage and speed depend on the material.
    private static Properties properties(BoneToolTier tier) {
        var properties = tier.properties("hoe");
        if (tier == BoneToolTier.NETHERITE) {
            return properties.hoe(tier.material(), -4, 0);
        }
        return properties.hoe(tier.material(), -1, -2);
    }
}
