package nightkosh.gravestone_extended.core.compatibility;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;
import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class WitheredLandsCompatibility extends ACompatibility {

    public static final String WITHERED_LANDS_ID = "withered_lands";

    public static final String PHANTOM_DIVER_LOOT_TABLE = "withered_lands:entities/phantom_diver";

    // mobs - crawlers
    public static final Identifier SKELETON_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_skeleton");
    public static final Identifier STRAY_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_stray");
    public static final Identifier BOGGED_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_bogged");
    public static final Identifier PARCHED_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_parched");
    public static final Identifier WITHER_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_wither");
    public static final Identifier ZOMBIE_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_zombie");
    public static final Identifier HUSK_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_husk");
    public static final Identifier FROSTBITE_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_frostbite");
    public static final Identifier DROWNED_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_drowned");
    public static final Identifier PIGLIN_CRAWLER = fromNamespaceAndPath(WITHERED_LANDS_ID, "skull_crawler_piglin");
    // mobs - bats
    public static final Identifier BAT_CAVE = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_cave");
    public static final Identifier BAT_VAMPIRE = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_vampire");
    public static final Identifier BAT_ICE = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_ice");
    public static final Identifier BAT_FLYING_FOX = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_flying_fox");
    public static final Identifier BAT_BLAZING = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_blazing");
    public static final Identifier BAT_WITHERED = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_withered");
    public static final Identifier BAT_VOLATILE = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_volatile");
    public static final Identifier BAT_CHORUS = fromNamespaceAndPath(WITHERED_LANDS_ID, "bat_chorus");
    // mobs - dogs
    public static final Identifier SKELETON_DOG = fromNamespaceAndPath(WITHERED_LANDS_ID, "skeleton_dog");
    public static final Identifier ZOMBIE_DOG = fromNamespaceAndPath(WITHERED_LANDS_ID, "zombie_dog");
    // mobs - cats
    public static final Identifier SKELETON_CAT = fromNamespaceAndPath(WITHERED_LANDS_ID, "skeleton_cat");
    public static final Identifier ZOMBIE_CAT = fromNamespaceAndPath(WITHERED_LANDS_ID, "zombie_cat");
    // mobs - horses
    public static final Identifier SKELETON_HORSE = fromNamespaceAndPath(WITHERED_LANDS_ID, "horse_skeleton");
    public static final Identifier ZOMBIE_HORSE = fromNamespaceAndPath(WITHERED_LANDS_ID, "horse_zombie");
    // mobs - ghosts
    public static final Identifier GHOST_LOST_SOUL = fromNamespaceAndPath(WITHERED_LANDS_ID, "ghost_lost_soul");
    // mobs - creepers
    public static final Identifier CREEPER_CAVE = fromNamespaceAndPath(WITHERED_LANDS_ID, "creeper_cave");
    // mobs - other
    public static final Identifier SHIELD_SKELETON = fromNamespaceAndPath(WITHERED_LANDS_ID, "skeleton");
    public static final Identifier MUMMY = fromNamespaceAndPath(WITHERED_LANDS_ID, "mummy");
    public static final Identifier DROWNED_SAILOR = fromNamespaceAndPath(WITHERED_LANDS_ID, "drowned_sailor");
    public static final Identifier PHANTOM_DIVER = fromNamespaceAndPath(WITHERED_LANDS_ID, "phantom_diver");
    public static final Identifier POSSESSED_ARMOR = fromNamespaceAndPath(WITHERED_LANDS_ID, "possessed_armor");
    public static final Identifier SKELETON = fromNamespaceAndPath(WITHERED_LANDS_ID, "skeleton");

    // effects
    public static final Identifier BLEEDING_EFFECT = fromNamespaceAndPath(WITHERED_LANDS_ID, "bleeding");
    public static final Identifier CALL_OF_THE_ABYSS_EFFECT = fromNamespaceAndPath(WITHERED_LANDS_ID, "call_of_the_abyss");
    public static final Identifier RUST_EFFECT = fromNamespaceAndPath(WITHERED_LANDS_ID, "rust");

    // items
    public static final Item SLIME_GEL = getItem("slime_gel");
    public static final Item SLIME_GEL_CHUNK = getItem("slime_gel_chunk");
    public static final Item BAT_WING = getItem("bat_wing");
    public static final Item SKULL_HUSK = getItem("skull_husk");
    public static final Item SKULL_FROSTBITE = getItem("skull_frostbite");
    public static final Item SKULL_DROWNED = getItem("skull_drowned");
    public static final Item SKULL_STRAY = getItem("skull_stray");
    public static final Item SKULL_BOGGED = getItem("skull_bogged");
    public static final Item SKULL_PARCHED = getItem("skull_parched");
    public static final Item SKULL_PIGLIN = getItem("skull_piglin");

    private static Item getItem(String id) {
        var holder = BuiltInRegistries.ITEM.get(fromNamespaceAndPath(WITHERED_LANDS_ID, id));
        return holder.isPresent() ?
                holder.get().value() :
                Items.NETHER_STAR;
    }

    public static Holder.Reference<MobEffect> getRustEffect() {
        var effect = BuiltInRegistries.MOB_EFFECT.get(RUST_EFFECT);
        if (!effect.isPresent()) {
            LOGGER.info("Missing effect: " + RUST_EFFECT);
            return null;
        }
        return effect.get();
    }

    public static boolean loaded() {
        return loaded(WITHERED_LANDS_ID);
    }

}
