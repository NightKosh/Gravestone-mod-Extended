package nightkosh.gravestone_extended.structures.catacombs.dimension;

import nightkosh.gravestone_extended.core.GSEBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.properties.Half;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.AIR;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BLIGHTWATER;
import static nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder.BRICK;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class WitherHall {

    public static void build(RoomBuilder b, Room room) {
        LOGGER.info("Wither hall entrance at {}", room.entrance());
        
        var step = b.stair(b.forward(), Half.BOTTOM);
        b.fill(1, 1, 2, 21, 9, 22, AIR);
        b.fill(10, 0, 0, 12, 0, 4, BRICK);
        b.fill(5, 0, 5, 17, 0, 16, BRICK);
        b.fill(1, 10, 1, 21, 10, 22, BRICK);
        b.fill(0, 0, 1, 0, 10, 23, BRICK);
        b.fill(22, 0, 1, 22, 10, 23, BRICK);
        b.fill(1, 0, 1, 21, 10, 1, BRICK);
        b.fill(1, 0, 23, 21, 10, 23, BRICK);
        b.fill(10, 1, 0, 12, 3, 1, AIR);
        b.fill(9, 0, 0, 9, 4, 0, BRICK);
        b.fill(13, 0, 0, 13, 4, 0, BRICK);
        b.fill(10, 4, 0, 12, 4, 0, BRICK);
        b.fill(1, 0, 2, 9, 0, 4, BLIGHTWATER);
        b.fill(1, 0, 5, 4, 0, 19, BLIGHTWATER);
        b.fill(1, 0, 20, 8, 0, 22, BLIGHTWATER);
        b.fill(13, 0, 2, 21, 0, 4, BLIGHTWATER);
        b.fill(18, 0, 5, 21, 0, 19, BLIGHTWATER);
        b.fill(14, 0, 20, 21, 0, 22, BLIGHTWATER);
        b.place(BLIGHTWATER, 0, 6, 3);
        b.place(BLIGHTWATER, 0, 6, 9);
        b.place(BLIGHTWATER, 0, 6, 15);
        b.place(BLIGHTWATER, 0, 6, 21);
        b.place(BLIGHTWATER, 22, 6, 3);
        b.place(BLIGHTWATER, 22, 6, 9);
        b.place(BLIGHTWATER, 22, 6, 15);
        b.place(BLIGHTWATER, 22, 6, 21);
        b.place(BLIGHTWATER, 4, 6, 23);
        b.place(BLIGHTWATER, 18, 6, 23);
        b.place(BLIGHTWATER, 4, 6, 1);
        b.place(BLIGHTWATER, 18, 6, 1);
        b.place(BLIGHTWATER, 9, 6, 1);
        b.place(BLIGHTWATER, 13, 6, 1);
        b.fill(9, 1, 12, 13, 1, 14, BRICK);
        b.fill(9, 2, 13, 13, 2, 14, BRICK);
        b.fill(9, 3, 14, 13, 3, 14, BRICK);
        b.fill(10, 1, 12, 12, 1, 14, step);
        b.fill(10, 2, 13, 12, 2, 14, step);
        b.fill(10, 3, 14, 12, 3, 14, step);
        b.fill(8, 0, 15, 14, 3, 21, BRICK);
        b.fill(5, 0, 17, 7, 3, 19, BRICK);
        b.fill(15, 0, 17, 17, 3, 19, BRICK);
        b.fill(7, 0, 20, 7, 3, 20, BRICK);
        b.fill(15, 0, 20, 15, 3, 20, BRICK);
        b.fill(9, 0, 22, 13, 2, 22, BRICK);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 9, 3, 15);
        b.place(Blocks.FIRE.defaultBlockState(), 9, 4, 15);
        b.place(Blocks.NETHERRACK.defaultBlockState(), 13, 3, 15);
        b.place(Blocks.FIRE.defaultBlockState(), 13, 4, 15);
        b.fill(9, 3, 22, 13, 3, 22, Blocks.OBSIDIAN.defaultBlockState());
        b.fill(9, 7, 22, 13, 7, 22, Blocks.OBSIDIAN.defaultBlockState());
        b.fill(9, 4, 22, 9, 6, 22, Blocks.OBSIDIAN.defaultBlockState());
        b.fill(13, 4, 22, 13, 6, 22, Blocks.OBSIDIAN.defaultBlockState());
        var portal = Blocks.NETHER_PORTAL
                .defaultBlockState()
                .setValue(NetherPortalBlock.AXIS, b.right().getAxis());
        b.fill(10, 4, 22, 12, 6, 22, portal);
        b.fill(10, 3, 17, 12, 3, 19, Blocks.DIAMOND_BLOCK.defaultBlockState());
        b.place(Blocks.EMERALD_BLOCK.defaultBlockState(), 11, 3, 18);
        b.place(GSEBlocks.SPAWNER_WITHER.get().defaultBlockState(), 11, 4, 18);

        for (int z : new int[]{6, 12, 18}) {
            for (int x : new int[]{6, 16}) {
                int base = (z == 18) ? 4 : 1;
                b.place(Blocks.NETHERRACK.defaultBlockState(), x, base, z);
                b.place(Blocks.FIRE.defaultBlockState(), x, base + 1, z);
                b.trim(x, base, z, Half.BOTTOM);
                b.place(Blocks.GLOWSTONE.defaultBlockState(), x, 9, z);
                b.trim(x, 9, z, Half.TOP);
            }
            column(b, 1, 2, z);
            column(b, 21, 20, z);
        }
    }

    private static void column(RoomBuilder b, int wall, int inner, int z) {
        b.fill(Math.min(wall, inner), 0, z - 1, Math.max(wall, inner), 0, z + 1, BRICK);
        b.fill(wall, 1, z, wall, 9, z, BRICK);
        var inward = (wall < inner) ?
                b.right().getOpposite() :
                b.right();
        for (var half : Half.values()) {
            int y = (half == Half.BOTTOM) ? 1 : 9;
            for (int x : new int[]{wall, inner}) {
                b.place(b.stair(b.forward(), half), x, y, z - 1);
                b.place(b.stair(b.forward().getOpposite(), half), x, y, z + 1);
            }
            b.place(b.stair(inward, half), inner, y, z);
        }
    }

}
