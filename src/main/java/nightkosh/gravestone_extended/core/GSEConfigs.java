package nightkosh.gravestone_extended.core;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.dimension.DimensionType;
import net.neoforged.neoforge.common.ModConfigSpec;
import nightkosh.gravestone_extended.block_entity.GraveStoneSpawn;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEConfigs {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static ModConfigSpec.ConfigValue<Boolean> CREATE_VILLAGERS_CORPSES;
    public static ModConfigSpec.ConfigValue<Boolean> CREATE_DOGS_CORPSES;
    public static ModConfigSpec.ConfigValue<Boolean> CREATE_CATS_CORPSES;
    public static ModConfigSpec.ConfigValue<Boolean> CREATE_HORSES_CORPSES;

    public static ModConfigSpec.ConfigValue<Boolean> SPAWN_CRAWLERS_AT_BLOCK_DESTRUCTION;
    public static ModConfigSpec.ConfigValue<Boolean> SPAWN_CRAWLERS_AT_PILES_DESTRUCTION;

    public static ModConfigSpec.ConfigValue<Boolean> INFERNO_DEALS_DAMAGE_TO_PLAYERS;
    public static ModConfigSpec.ConfigValue<Boolean> BLIZZARD_DEALS_DAMAGE_TO_PLAYERS;

    // graves
    public static ModConfigSpec.BooleanValue GENERATE_SINGLE_GRAVES;
    public static ModConfigSpec.DoubleValue SINGLE_GRAVE_GENERATION_CHANCE;
    public static ModConfigSpec.BooleanValue GENERATE_GRAVES_IN_MUSHROOM_BIOMES;
    public static ModConfigSpec.ConfigValue<Boolean> GRAVES_FOG_ENABLED;
    public static ModConfigSpec.ConfigValue<Boolean> SPAWN_MOBS_BY_GRAVES;
    public static ModConfigSpec.ConfigValue<Integer> GRAVE_MAX_SPAWN_DELAY;
    public static ModConfigSpec.ConfigValue<Boolean> SPAWN_MOB_AT_GRAVE_DESTRUCTION;
    public static ModConfigSpec.IntValue GROUPED_GRAVE_SPAWN_CHANCE;

    // haunted chests
    public static ModConfigSpec.BooleanValue REPLACE_HAUNTED_CHEST;

    // village
    public static ModConfigSpec.ConfigValue<Boolean> GENERATE_UNDERTAKER_HOUSE;
    public static ModConfigSpec.ConfigValue<Boolean> GENERATE_VILLAGE_CEMETERIES;
    public static ModConfigSpec.ConfigValue<Boolean> GENERATE_VILLAGE_MEMORIALS;

    // fluid
    public static ModConfigSpec.ConfigValue<Boolean> BLIGHTWATER_CONVERT_BLOCKS;
    public static ModConfigSpec.ConfigValue<Boolean> BLIGHTWATER_SPREAD;
    public static ModConfigSpec.ConfigValue<Boolean> BLIGHTWATER_AUTO_REMOVE;

    // compatibility
    public static ModConfigSpec.ConfigValue<Boolean> SOPHISTICATED_WOLVES_COMPATIBILITY;

    // catacombs
    public static final ModConfigSpec.BooleanValue GENERATE_CATACOMBS;
    public static final ModConfigSpec.IntValue MAX_CATACOMBS_HEIGHT;
    public static final ModConfigSpec.BooleanValue GENERATE_CATACOMBS_GRAVEYARD;
    public static final ModConfigSpec.BooleanValue GENERATE_PILES_OF_BONES;
    public static final List<LevelSize> CATACOMBS_SIZES;

    public record LevelSize(ModConfigSpec.IntValue minimum, ModConfigSpec.IntValue maximum) {
        private static final int MAX_COMPONENTS = 1024;

        private LevelSize(int level, int min, int max) {
            this(BUILDER.defineInRange("CATACOMBS_MIN_ROOMS_" + level, min, 1, MAX_COMPONENTS),
                    BUILDER.defineInRange("CATACOMBS_MAX_ROOMS_" + level, max, 1, MAX_COMPONENTS));
        }

        public int sample(RandomSource random) {
            int min = minimum.get();
            int max = maximum.get();
            // Legacy upper bound is exclusive. Equal bounds request a fixed size.
            return max > min ?
                    min + random.nextInt(max - min) :
                    min;
        }
    }

    public static ModConfigSpec.ConfigValue<Boolean> DEBUG_MODE;
    public static ModConfigSpec.BooleanValue ENABLE_NIGHT_STONE;
    public static ModConfigSpec.BooleanValue SHOW_NIGHT_STONE_MESSAGE;
    public static ModConfigSpec.BooleanValue CRAFTABLE_NIGHT_STONE;

    static {
        BUILDER.push("Configs for Gravestone mod - Extended");

        ENABLE_NIGHT_STONE = BUILDER.comment("Allow Night Stone to change the Overworld time")
                .define("ENABLE_NIGHT_STONE", true);
        SHOW_NIGHT_STONE_MESSAGE = BUILDER.comment("Warn the player when Night Stone brings dusk")
                .define("SHOW_NIGHT_STONE_MESSAGE", true);
        CRAFTABLE_NIGHT_STONE = BUILDER.comment("Enable the Night Stone recipe on data reload")
                .define("CRAFTABLE_NIGHT_STONE", true);

        // corpses
        CREATE_VILLAGERS_CORPSES = BUILDER.comment("Generate villager corpse item at villager death")
                .define("CREATE_VILLAGERS_CORPSES", true);
        CREATE_DOGS_CORPSES = BUILDER.comment("Generate dog corpse item at tamed dog death")
                .define("CREATE_DOGS_CORPSES", true);
        CREATE_CATS_CORPSES = BUILDER.comment("Generate cat corpse item at tamed cat death")
                .define("CREATE_CATS_CORPSES", true);
        CREATE_HORSES_CORPSES = BUILDER.comment("Generate horse corpse item at tamed horse death")
                .define("CREATE_HORSES_CORPSES", true);

        // mobs
        SPAWN_CRAWLERS_AT_BLOCK_DESTRUCTION = BUILDER.comment("Spawn skull crawlers at bone block destruction")
                .define("SPAWN_CRAWLERS_AT_BLOCK_DESTRUCTION", true);
        SPAWN_CRAWLERS_AT_PILES_DESTRUCTION = BUILDER.comment("Spawn skull crawlers at pile of bones destruction")
                .define("SPAWN_CRAWLERS_AT_PILES_DESTRUCTION", true);

        // potions
        INFERNO_DEALS_DAMAGE_TO_PLAYERS = BUILDER.comment("Should Inferno potion ignite other players")
                .define("INFERNO_DEALS_DAMAGE_TO_PLAYERS", true);

        BLIZZARD_DEALS_DAMAGE_TO_PLAYERS = BUILDER.comment("Should Blizzard potion freeze other players")
                .define("BLIZZARD_DEALS_DAMAGE_TO_PLAYERS", true);

        // graves
        GENERATE_SINGLE_GRAVES = BUILDER.define("GENERATE_SINGLE_GRAVES", true);
        SINGLE_GRAVE_GENERATION_CHANCE = BUILDER.comment("Candidate chance per chunk before the 100-block spacing filter. Applies to new chunks.")
                .defineInRange("SINGLE_GRAVE_GENERATION_CHANCE", 0.1, 0, 1);
        GENERATE_GRAVES_IN_MUSHROOM_BIOMES = BUILDER.define("GENERATE_GRAVES_IN_MUSHROOM_BIOMES", true);
        GRAVES_FOG_ENABLED = BUILDER.define("GRAVES_FOG_ENABLED", true);
        SPAWN_MOBS_BY_GRAVES = BUILDER.define("GRAVES_SPAWN_MOBS", true);
        GRAVE_MAX_SPAWN_DELAY = BUILDER.defineInRange("GRAVE_MAX_SPAWN_DELAY", GraveStoneSpawn.MAX_DELAY, 600, 10000);
        SPAWN_MOB_AT_GRAVE_DESTRUCTION = BUILDER.define("SPAWN_MOB_AT_GRAVE_DESTRUCTION", true);
        GROUPED_GRAVE_SPAWN_CHANCE = BUILDER.comment("Percent chance per grave when its catacombs group activates")
                .defineInRange("GROUPED_GRAVE_SPAWN_CHANCE", 80, 0, 100);

        // haunted chests
        REPLACE_HAUNTED_CHEST = BUILDER.comment("Replace a haunted chest with an ordinary chest after activation")
                .define("REPLACE_HAUNTED_CHEST", true);

        // village
        GENERATE_UNDERTAKER_HOUSE = BUILDER.define("GENERATE_UNDERTAKER_HOUSE", true);
        GENERATE_VILLAGE_CEMETERIES = BUILDER.define("GENERATE_VILLAGE_CEMETERIES", true);
        GENERATE_VILLAGE_MEMORIALS = BUILDER.define("GENERATE_VILLAGE_MEMORIALS", true);

        // fluid
        BLIGHTWATER_CONVERT_BLOCKS = BUILDER.define("BLIGHTWATER_CONVERT_BLOCKS", true);
        BLIGHTWATER_SPREAD = BUILDER.define("BLIGHTWATER_SPREAD", true);
        BLIGHTWATER_AUTO_REMOVE = BUILDER.comment("This option can be used to replace blightwater by water.")
                .define("BLIGHTWATER_AUTO_REMOVE", false);

        // compatibility
        SOPHISTICATED_WOLVES_COMPATIBILITY = BUILDER.comment("Enable sophisticated wolves mod compatibility")
                .define("SOPHISTICATED_WOLVES_COMPATIBILITY", true);

        // catacombs
        GENERATE_CATACOMBS = BUILDER.comment("Generate catacombs naturally in the Overworld")
                .define("GENERATE_CATACOMBS", true);
        MAX_CATACOMBS_HEIGHT = BUILDER.comment("Exclusive average surface height limit for natural catacombs")
                .defineInRange("MAX_CATACOMBS_HEIGHT", 75, DimensionType.MIN_Y, DimensionType.MAX_Y);
        GENERATE_CATACOMBS_GRAVEYARD = BUILDER.comment("Generate the graveyard and fence around the mausoleum")
                .define("GENERATE_CATACOMBS_GRAVEYARD", true);
        GENERATE_PILES_OF_BONES = BUILDER.comment("Generate piles of bones in catacombs rooms and corridors")
                .define("GENERATE_PILES_OF_BONES", true);
        CATACOMBS_SIZES = List.of(
                new LevelSize(1, 30, 60),
                new LevelSize(2, 60, 120),
                new LevelSize(3, 90, 180),
                new LevelSize(4, 160, 320));


        DEBUG_MODE = BUILDER.comment("Enable additional dev logs")
                .define("Debug Mode", false);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    //TODO
    // catacombs
    public static List<Integer> structuresDimensionIds;
//
//    private static void structures() {
//        // catacombs
//        structuresDimensionIds = ConfigsHelper.getDimensionList(config, CATEGORY_STRUCTURES_CATACOMBS, "StructuresDimensionIds", GraveStoneWorldGenerator.DEFAULT_DIMENSION_ID,
//                "List of dimension id in which structures generation is allowed. \"dimension_id_1;dimension_id_2;.....\".");
//
//        catacombsGenerationChance = config.get(CATEGORY_STRUCTURES_CATACOMBS, "CatacombsGenerationChance", CatacombsGenerator.DEFAULT_GENERATION_CHANCE).getDouble();
//    }
//TODO
//    public static boolean enableThunderStone;
//    public static boolean craftableThunderStone;
//    private static void otherConfigs() {
//        // trap blocks
//        enableThunderStone = config.get(Configuration.CATEGORY_GENERAL, "EnableThunderStone", true).getBoolean();
//        craftableThunderStone = config.get(CATEGORY_RECIPES, "CraftableThunderStone", true).getBoolean();
//    }
//

}
