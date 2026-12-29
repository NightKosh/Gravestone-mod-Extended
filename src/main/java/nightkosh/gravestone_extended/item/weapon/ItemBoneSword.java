package nightkosh.gravestone_extended.item.weapon;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class ItemBoneSword extends Item implements IBoneSword {

    public ItemBoneSword() {
        this(BoneToolTier.BASIC);
    }

    public ItemBoneSword(BoneToolTier tier) {
        super(tier.properties("sword")
                .sword(tier.material(), 3.0F, -2.4F));
    }
}
