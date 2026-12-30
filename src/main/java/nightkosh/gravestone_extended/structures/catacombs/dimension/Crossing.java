package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import nightkosh.gravestone_extended.core.GSEBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.List;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class Crossing {

    private static List<DeferredHolder<Block, Block>> SPAWNERS = List.of(
            GSEBlocks.SPAWNER_SKELETON,
            GSEBlocks.SPAWNER_STRAY,
            GSEBlocks.SPAWNER_BOGGED,
            GSEBlocks.SPAWNER_PARCHED,
            GSEBlocks.SPAWNER_ZOMBIE,
            GSEBlocks.SPAWNER_HUSK,
            GSEBlocks.SPAWNER_FROSTBITE,
            GSEBlocks.SPAWNER_DROWNED,
            GSEBlocks.SPAWNER_PIGLIN);

    public static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 11, 4, 11, AIR);
        // floor
        b.fill(0, 0, 0, 0, 0, 12, BRICK);
        b.fill(4, 0, 0, 4, 0, 12, BRICK);
        b.fill(8, 0, 0, 8, 0, 12, BRICK);
        b.fill(12, 0, 0, 12, 0, 12, BRICK);
        b.fill(1, 0, 4, 11, 0, 4, BRICK);
        b.fill(1, 0, 8, 11, 0, 8, BRICK);
        b.fill(1, 0, 12, 11, 0, 12, BRICK);
        b.fill(1, 0, 0, 11, 0, 0, NIGHT_STONE);
        b.masonry(1, 0, 1, 3, 0, 3);
        b.masonry(1, 0, 5, 3, 0, 7);
        b.masonry(1, 0, 9, 3, 0, 11);
        b.masonry(5, 0, 1, 7, 0, 3);
        b.masonry(5, 0, 9, 7, 0, 11);
        b.masonry(9, 0, 1, 11, 0, 3);
        b.masonry(9, 0, 5, 11, 0, 7);
        b.masonry(9, 0, 9, 11, 0, 11);
        b.fill(5, 0, 5, 7, 0, 7, CHISELED_STONE_BRICKS);
        // ceiling
        b.fill(0, 5, 0, 0, 5, 12, BRICK);
        b.fill(4, 5, 0, 4, 5, 12, BRICK);
        b.fill(8, 5, 0, 8, 5, 12, BRICK);
        b.fill(12, 5, 0, 12, 5, 12, BRICK);
        b.fill(1, 5, 0, 11, 5, 0, BRICK);
        b.fill(1, 5, 4, 11, 5, 4, BRICK);
        b.fill(1, 5, 8, 11, 5, 8, BRICK);
        b.fill(1, 5, 12, 11, 5, 12, BRICK);
        b.masonry(1, 5, 1, 3, 5, 3);
        b.masonry(1, 5, 5, 3, 5, 7);
        b.masonry(1, 5, 9, 3, 5, 11);
        b.masonry(5, 5, 1, 7, 5, 3);
        b.masonry(5, 5, 9, 7, 5, 11);
        b.masonry(9, 5, 1, 11, 5, 3);
        b.masonry(9, 5, 5, 11, 5, 7);
        b.masonry(9, 5, 9, 11, 5, 11);
        b.fill(5, 5, 5, 7, 5, 7, CHISELED_STONE_BRICKS);
        // walls
        b.fill(0, 1, 0, 0, 4, 12, BRICK);
        b.fill(12, 1, 0, 12, 4, 12, BRICK);
        b.fill(1, 1, 12, 11, 4, 12, BRICK);
        b.fill(1, 1, 0, 11, 4, 0, BRICK);
        // other
        b.bonePiles(1, 1, 12, 12);
        b.webs(1, 1, 1, 11, 4, 11);
        b.place(SPAWNERS.get(b.randomAt(6, 1, 6).nextInt(SPAWNERS.size()))
                        .get()
                        .defaultBlockState(),
                6, 1, 6);
        // columns
        b.masonry(4, 1, 8, 4, 4, 8);
        b.masonry(4, 1, 4, 4, 4, 4);
        b.masonry(8, 1, 8, 8, 4, 8);
        b.masonry(8, 1, 4, 8, 4, 4);
        // TODO too bright !!!
//        b.place(Blocks.NETHERRACK.defaultBlockState(), 1, 1, 11);
//        b.place(Blocks.NETHERRACK.defaultBlockState(), 1, 1, 1);
//        b.place(Blocks.NETHERRACK.defaultBlockState(), 11, 1, 11);
//        b.place(Blocks.NETHERRACK.defaultBlockState(), 11, 1, 1);
//        b.place(Blocks.FIRE.defaultBlockState(), 1, 2, 11);
//        b.place(Blocks.FIRE.defaultBlockState(), 1, 2, 1);
//        b.place(Blocks.FIRE.defaultBlockState(), 11, 2, 11);
//        b.place(Blocks.FIRE.defaultBlockState(), 11, 2, 1);
//        var back = b.stair(b.forward().getOpposite(), Half.BOTTOM);
//        var front = b.stair(b.forward(), Half.BOTTOM);
//        var left = b.stair(b.right(), Half.BOTTOM);
//        var right = b.stair(b.right().getOpposite(), Half.BOTTOM);
//        b.place(back, 1, 1, 2);
//        b.place(right, 2, 1, 2);
//        b.place(right, 2, 1, 1);
//        b.place(back, 11, 1, 2);
//        b.place(left, 10, 1, 2);
//        b.place(left, 10, 1, 1);
//        b.place(front, 1, 1, 10);
//        b.place(right, 2, 1, 10);
//        b.place(right, 2, 1, 11);
//        b.place(front, 11, 1, 10);
//        b.place(left, 10, 1, 10);
//        b.place(left, 10, 1, 11);

        // exit
        b.masonry(5, 1, 12, 7, 3, 12);
        b.masonry(0, 1, 5, 0, 3, 7);
        b.masonry(12, 1, 5, 12, 3, 7);
        // clear entrance
        b.fill(5, 1, 0, 7, 3, 0, AIR);
    }

}
