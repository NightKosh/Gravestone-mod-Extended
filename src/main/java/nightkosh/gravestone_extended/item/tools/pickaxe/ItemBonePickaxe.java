package nightkosh.gravestone_extended.item.tools.pickaxe;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class ItemBonePickaxe extends Item implements IBonePickaxe {

    public ItemBonePickaxe() {
        this(BoneToolTier.BASIC);
    }

    public ItemBonePickaxe(BoneToolTier tier) {
        super(tier.properties("pickaxe")
                .pickaxe(tier.material(), 1.0F, -2.8F));
    }
}
