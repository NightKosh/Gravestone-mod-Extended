package nightkosh.gravestone_extended.worldgen;

import net.minecraft.resources.Identifier;
import nightkosh.gravestone_extended.core.ModInfo;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum VillageType {
    PLAINS("plains"),
    DESERT("desert"),
    SAVANNA("savanna"),
    SNOWY("snowy"),
    TAIGA("taiga");

    private final Identifier houses;
    private final Identifier zombieHouses;
    private final Identifier cemetery;
    private final Identifier undertaker;

    VillageType(String name) {
        var root = "village/" + name;
        houses = Identifier.withDefaultNamespace(root + "/houses");
        zombieHouses = Identifier.withDefaultNamespace(root + "/zombie/houses");
        cemetery = Identifier.fromNamespaceAndPath(ModInfo.ID, root + "/houses/cemetery");
        undertaker = Identifier.fromNamespaceAndPath(ModInfo.ID, root + "/houses/undertaker");
    }

    public Identifier houses() {
        return houses;
    }

    public Identifier zombieHouses() {
        return zombieHouses;
    }

    public Identifier cemetery() {
        return cemetery;
    }

    public Identifier undertaker() {
        return undertaker;
    }
}
