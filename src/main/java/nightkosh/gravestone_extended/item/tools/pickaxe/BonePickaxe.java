package nightkosh.gravestone_extended.item.tools.pickaxe;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class BonePickaxe extends Item implements IBonePickaxe {

    public BonePickaxe() {
        this(BoneToolTier.BASIC);
    }

    public BonePickaxe(BoneToolTier tier) {
        super(tier.properties("pickaxe")
                .pickaxe(tier.material(), 1, -2.8F));
    }
}
