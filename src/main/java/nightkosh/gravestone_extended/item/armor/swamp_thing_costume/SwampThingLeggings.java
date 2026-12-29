package nightkosh.gravestone_extended.item.armor.swamp_thing_costume;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.Costume;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class SwampThingLeggings extends Item {

    public SwampThingLeggings() {
        super(Costume.SWAMP_THING.properties(ArmorType.LEGGINGS));
    }
}
