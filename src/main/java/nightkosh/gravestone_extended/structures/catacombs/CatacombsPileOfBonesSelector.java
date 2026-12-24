package nightkosh.gravestone_extended.structures.catacombs;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.block.pile_of_bones.PileOfBones;
import nightkosh.gravestone_extended.core.GSEBlocks;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsPileOfBonesSelector {

    private static final float GENERATION_CHANCE = 0.35F;
    private static final int SKULL_CHANCE_DENOMINATOR = 30;

    private CatacombsPileOfBonesSelector() {
    }

    public static boolean shouldPlace(RandomSource random) {
        return random.nextFloat() <= GENERATION_CHANCE;
    }

    public static BlockState select(RandomSource random) {
        var pile = GSEBlocks.PILE_OF_BONES;
        if (random.nextInt(SKULL_CHANCE_DENOMINATOR) == 0) {
            pile = random.nextBoolean() ?
                    GSEBlocks.PILE_OF_BONES_SKULL_SKELETON :
                    GSEBlocks.PILE_OF_BONES_SKULL;
        }
        return pile.get()
                .defaultBlockState()
                .setValue(PileOfBones.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
    }

}
