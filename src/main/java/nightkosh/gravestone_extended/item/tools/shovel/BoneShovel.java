package nightkosh.gravestone_extended.item.tools.shovel;

import net.minecraft.world.item.Item;
import nightkosh.gravestone_extended.core.GSEMaterials.BoneToolTier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class BoneShovel extends Item implements IBoneShovel {

    public BoneShovel() {
        this(BoneToolTier.BASIC);
    }

    public BoneShovel(BoneToolTier tier) {
        super(tier.properties("shovel")
                .shovel(tier.material(), 1.5F, -3));
    }
}
