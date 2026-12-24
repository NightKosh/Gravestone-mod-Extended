package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import nightkosh.gravestone_extended.core.GSEBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.List;

import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.NIGHT_STONE;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class Crossing {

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

    private Crossing() {
    }

    static void build(RoomBuilder b) {
        b.fill(1, 1, 1, 11, 4, 11, AIR);
        for (int y : new int[]{0, 5}) {
            var grid = (y == 0) ?
                    NIGHT_STONE :
                    BRICK;
            for (int line = 0; line <= 12; line += 4) {
                b.fill(line, y, 0, line, y, 12, grid);
                b.fill(1, y, line, 11, y, line, grid);
            }
            for (int x = 1; x <= 9; x += 4) {
                for (int z = 1; z <= 9; z += 4) {
                    if (x == 5 && z == 5) {
                        b.fill(x, y, z, x + 2, y, z + 2, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                    } else {
                        b.masonry(x, y, z, x + 2, y, z + 2);
                    }
                }
            }
        }
        b.fill(0, 1, 0, 0, 4, 12, BRICK);
        b.fill(12, 1, 0, 12, 4, 12, BRICK);
        b.fill(1, 1, 12, 11, 4, 12, BRICK);
        b.fill(1, 1, 0, 11, 4, 0, BRICK);
        b.masonry(4, 1, 8, 4, 4, 8);
        b.masonry(4, 1, 4, 4, 4, 4);
        b.masonry(8, 1, 8, 8, 4, 8);
        b.masonry(8, 1, 4, 8, 4, 4);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 1, 1, 11);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 1, 1, 1);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 11, 1, 11);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 11, 1, 1);
        b.place(Blocks.FIRE.defaultBlockState(), 1, 2, 11);
        b.place(Blocks.FIRE.defaultBlockState(), 1, 2, 1);
        b.place(Blocks.FIRE.defaultBlockState(), 11, 2, 11);
        b.place(Blocks.FIRE.defaultBlockState(), 11, 2, 1);
        var back = b.stair(b.forward().getOpposite(), Half.BOTTOM);
        var front = b.stair(b.forward(), Half.BOTTOM);
        var left = b.stair(b.right(), Half.BOTTOM);
        var right = b.stair(b.right().getOpposite(), Half.BOTTOM);
        b.place(back, 1, 1, 2);
        b.place(right, 2, 1, 2);
        b.place(right, 2, 1, 1);
        b.place(back, 11, 1, 2);
        b.place(left, 10, 1, 2);
        b.place(left, 10, 1, 1);
        b.place(front, 1, 1, 10);
        b.place(right, 2, 1, 10);
        b.place(right, 2, 1, 11);
        b.place(front, 11, 1, 10);
        b.place(left, 10, 1, 10);
        b.place(left, 10, 1, 11);
        b.masonry(5, 1, 12, 7, 3, 12);
        b.masonry(0, 1, 5, 0, 3, 7);
        b.masonry(12, 1, 5, 12, 3, 7);
        b.fill(5, 1, 0, 7, 3, 0, AIR);
        b.webs(1, 1, 1, 11, 4, 11);
        var random = b.randomAt(6, 1, 6);
        b.place(SPAWNERS.get(random.nextInt(SPAWNERS.size()))
                        .get()
                        .defaultBlockState(),
                6, 1, 6);
        b.bonePiles(1, 1, 12, 12);
    }

}
