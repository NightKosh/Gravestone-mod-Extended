package nightkosh.gravestone_extended.helper;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.equine.Horse;
import nightkosh.gravestone.api.GraveStoneAPI;
import nightkosh.gravestone_extended.core.GSEConfigs;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveGenerationHelper extends nightkosh.gravestone.helper.GraveGenerationHelper {

    protected static final Random rand = new Random();
    private static final int TYPE_SELECTION_OUTCOMES = 5;
    private static final int HUMAN_SELECTION_OUTCOMES = 4;

    public static EnumGraveTypeByEntity resolveGraveType(EnumGraveTypeByEntity type, RandomSource random) {
        return switch (type) {
            case ALL_GRAVES -> getRandomGraveType(random);
            case HUMAN_GRAVES -> getRandomHumanGraveType(random);
            case PETS_GRAVES -> getRandomPetGraveType(random);
            case PLAYER_GRAVES, VILLAGERS_GRAVES, DOGS_GRAVES, CATS_GRAVES, HORSE_GRAVES -> type;
            default -> EnumGraveTypeByEntity.PLAYER_GRAVES;
        };
    }

    public static EnumGraveTypeByEntity getRandomGraveType(RandomSource random) {
        // Preserve the old condition: humans 80%, pets 20% (the old comments were reversed).
        if (random.nextInt(TYPE_SELECTION_OUTCOMES) < HUMAN_SELECTION_OUTCOMES) {
            return getRandomHumanGraveType(random);
        } else {
            return getRandomPetGraveType(random);
        }
    }

    public static EnumGraveTypeByEntity getRandomHumanGraveType(RandomSource random) {
        return random.nextBoolean() ?
                EnumGraveTypeByEntity.PLAYER_GRAVES :
                EnumGraveTypeByEntity.VILLAGERS_GRAVES;
    }

    public static EnumGraveTypeByEntity getRandomPetGraveType(RandomSource random) {
        // Within pet graves: horses 20%, dogs 40%, cats 40%.
        if (random.nextInt(TYPE_SELECTION_OUTCOMES) == 0) {
            return EnumGraveTypeByEntity.HORSE_GRAVES;
        } else if (random.nextBoolean()) {
            return EnumGraveTypeByEntity.DOGS_GRAVES;
        } else {
            return EnumGraveTypeByEntity.CATS_GRAVES;
        }
    }

    public static void addMobsItemsHandlers() {
        if (GSEConfigs.DEBUG_MODE.get()) {
            LOGGER.info("Going to inject mobs items handlers");
        }
        GraveStoneAPI.graveGenerationAtDeath.addVillagerItemsHandler((villager, source) -> {
            if (GSEConfigs.CREATE_VILLAGERS_CORPSES.get()) {
                return List.of(CorpseHelper.addVillagerCorpse(villager));
            } else {
                return Collections.EMPTY_LIST;
            }
        });
        GraveStoneAPI.graveGenerationAtDeath.addDogItemsHandler((dog, source) -> {
            if (GSEConfigs.CREATE_DOGS_CORPSES.get()) {
                return List.of(CorpseHelper.addDogCorpse(dog));
            } else {
                return Collections.EMPTY_LIST;
            }
        });
        GraveStoneAPI.graveGenerationAtDeath.addCatItemsHandler((cat, source) -> {
            if (GSEConfigs.CREATE_CATS_CORPSES.get()) {
                return List.of(CorpseHelper.getCatCorpse(cat));
            } else {
                return Collections.EMPTY_LIST;
            }
        });
        GraveStoneAPI.graveGenerationAtDeath.addHorseItemsHandler((horse, source) -> {
            if (GSEConfigs.CREATE_HORSES_CORPSES.get() && horse instanceof Horse horse1) {
                return List.of(CorpseHelper.getHorseCorpse(horse1));
            } else {
                return Collections.EMPTY_LIST;
            }
        });
    }

}
