package nightkosh.gravestone_extended.worldgen;

import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import nightkosh.gravestone_extended.core.GSEModInfo;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum EVillageType {
    PLAINS("plains", ProcessorLists.ZOMBIE_PLAINS),
    DESERT("desert", ProcessorLists.ZOMBIE_DESERT),
    SAVANNA("savanna", ProcessorLists.ZOMBIE_SAVANNA),
    SNOWY("snowy", ProcessorLists.ZOMBIE_SNOWY),
    TAIGA("taiga", ProcessorLists.ZOMBIE_TAIGA);

    private final Identifier houses;
    private final Identifier zombieHouses;
    private final Identifier cemetery;
    private final Identifier memorialPool;
    private final Identifier undertaker;

    private final ResourceKey<StructureProcessorList> zombieProcessors;

    EVillageType(String name, ResourceKey<StructureProcessorList> zombieProcessors) {
        this.zombieProcessors = zombieProcessors;
        var root = "village/" + name;
        houses = Identifier.withDefaultNamespace(root + "/houses");
        zombieHouses = Identifier.withDefaultNamespace(root + "/zombie/houses");
        cemetery = Identifier.fromNamespaceAndPath(GSEModInfo.ID, root + "/houses/cemetery");
        memorialPool = Identifier.fromNamespaceAndPath(GSEModInfo.ID, "memorial/" + name);
        undertaker = Identifier.fromNamespaceAndPath(GSEModInfo.ID, root + "/houses/undertaker");
    }

    public Identifier houses() {
        return houses;
    }

    public Identifier zombieHouses() {
        return zombieHouses;
    }

    public ResourceKey<StructureProcessorList> zombieProcessors() {
        return zombieProcessors;
    }

    public Identifier cemetery() {
        return cemetery;
    }

    public Identifier memorialPool() {
        return memorialPool;
    }

    public Identifier undertaker() {
        return undertaker;
    }

}
