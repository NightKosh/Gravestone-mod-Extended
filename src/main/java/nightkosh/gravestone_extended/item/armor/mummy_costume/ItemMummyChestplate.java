package nightkosh.gravestone_extended.item.armor.mummy_costume;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.Costume;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class ItemMummyChestplate extends Item {

    public ItemMummyChestplate() {
        super(Costume.MUMMY.properties(ArmorType.CHESTPLATE));
    }
}
