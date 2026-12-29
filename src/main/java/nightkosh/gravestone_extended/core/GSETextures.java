package nightkosh.gravestone_extended.core;

import net.minecraft.resources.Identifier;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSETextures {

    private static final String GUI_LOCATION = "textures/gui/";

    // gui
    public static final Identifier ALTAR_RESURRECTION_GUI = fromNamespaceAndPath(GSEModInfo.ID, GUI_LOCATION + "altar/resurrection.png");
    public static final Identifier ALTAR_ENCHANTMENT_GUI = fromNamespaceAndPath(GSEModInfo.ID, GUI_LOCATION + "altar/enchanting.png");
    public static final Identifier ALTAR_DISENCHANTMENT_GUI = fromNamespaceAndPath(GSEModInfo.ID, GUI_LOCATION + "altar/disenchanting.png");

}
