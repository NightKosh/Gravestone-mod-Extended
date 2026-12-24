package nightkosh.gravestone_extended.structures.catacombs.surface;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEFeatures;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsPiece;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class MausoleumPortal extends CatacombsPiece {
    private static final int WIDTH = 22;
    private static final int HEIGHT = 14;
    private static final int DEPTH = 15;
    private static final int BRIDGE_Y = 7;
    private static final int ENTRANCE_X = 9;
    private static final BlockState LANTERN = Blocks.SEA_LANTERN.defaultBlockState();
    private static final BlockState GLASS = Blocks.STAINED_GLASS.lime()
            .defaultBlockState();
    private static final BlockState ARCH = Blocks.NETHER_BRICK_STAIRS.defaultBlockState()
            .setValue(StairBlock.HALF, Half.TOP);
    private static final BlockState FRONT = ARCH.setValue(StairBlock.FACING, Direction.SOUTH);
    private static final BlockState BACK = ARCH.setValue(StairBlock.FACING, Direction.NORTH);
    private static final BlockState LEFT = ARCH.setValue(StairBlock.FACING, Direction.EAST);
    private static final BlockState RIGHT = ARCH.setValue(StairBlock.FACING, Direction.WEST);

    static MausoleumPortal create(BlockPos landing, Direction direction) {
        var box = BoundingBox.orientBox(landing.getX(), landing.getY(), landing.getZ(),
                -ENTRANCE_X, -BRIDGE_Y, 0, WIDTH, HEIGHT, DEPTH, direction);
        return new MausoleumPortal(box, direction);
    }

    private MausoleumPortal(BoundingBox box, Direction direction) {
        super(GSEFeatures.MAUSOLEUM_PORTAL.get(), box, WIDTH, DEPTH, direction);
    }

    public MausoleumPortal(CompoundTag tag) {
        super(GSEFeatures.MAUSOLEUM_PORTAL.get(), tag);
    }

    int bridgeY() {
        return getWorldY(BRIDGE_Y);
    }

    BlockPos portalCorner() {
        return getWorldPos(10, BRIDGE_Y + 1, 13)
                .immutable();
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        fill(level, bounds, 0, 0, 0, 21, 13, 14, NETHER_BRICK);
        generateAirBox(level, bounds, 2, 2, 2, 19, 12, 12);
        webs(level, bounds, random, 2, 4, 2, 19, 12, 12);
        var bricks = new StoneBricks();
        for (int y : new int[]{1, 13}) {
            generateBox(level, bounds, 2, y, 2, 19, y, 12, false, random, bricks);
            for (int z : new int[]{5, 9}) {
                fill(level, bounds, 1, y, z, 20, y, z, NETHER_BRICK);
            }
            for (int x : new int[]{5, 9, 12, 16}) {
                fill(level, bounds, x, y, 2, x, y, 12, NETHER_BRICK);
            }
        }
        for (int z : new int[]{5, 9}) {
            for (int x : new int[]{5, 9, 12, 16}) {
                placeBlock(level, LANTERN, x, 0, z, bounds);
                placeBlock(level, GLASS, x, 1, z, bounds);
            }
        }
        walls(level, bounds, random, bricks);
        ceiling(level, bounds);
        bridge(level, bounds);
        fill(level, bounds, 9, 7, 0, 12, 12, 1, NETHER_BRICK);
        generateAirBox(level, bounds, 10, 8, 0, 11, 10, 1);
        fill(level, bounds, 9, 7, 13, 12, 12, 13, NETHER_BRICK);
        fill(level, bounds, 10, 8, 14, 11, 11, 14, LANTERN);
        var portal = GSEBlocks.PORTAL_CATACOMBS.get()
                .defaultBlockState()
                .setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
        fill(level, bounds, 10, 8, 13, 11, 11, 13, portal);
    }

    private void walls(WorldGenLevel level, BoundingBox bounds, RandomSource random, StoneBricks bricks) {
        var water = GSEBlocks.BLIGHTWATER.get()
                .defaultBlockState();
        fill(level, bounds, 2, 2, 2, 19, 3, 12, water);
        for (int x : new int[]{1, 20}) {
            generateBox(level, bounds, x, 2, 2, x, 12, 12, false, random, bricks);
            fill(level, bounds, x, 7, 2, x, 7, 12, NETHER_BRICK);
            for (int z : new int[]{5, 9}) {
                fill(level, bounds, x, 2, z, x, 12, z, NETHER_BRICK);
                placeBlock(level, GLASS, x, 7, z, bounds);
                placeBlock(level, water, x, 10, z, bounds);
                int outsideX = x == 1
                        ? 0
                        : 21;
                placeBlock(level, LANTERN, outsideX, 7, z, bounds);
            }
        }
        for (int z : new int[]{1, 13}) {
            generateBox(level, bounds, 2, 2, z, 19, 12, z, false, random, bricks);
            fill(level, bounds, 2, 7, z, 19, 7, z, NETHER_BRICK);
            for (int x : new int[]{5, 9, 12, 16}) {
                fill(level, bounds, x, 2, z, x, 12, z, NETHER_BRICK);
            }
            for (int x : new int[]{5, 16}) {
                placeBlock(level, GLASS, x, 7, z, bounds);
                placeBlock(level, water, x, 10, z, bounds);
                int outsideZ = z == 1
                        ? 0
                        : 14;
                placeBlock(level, LANTERN, x, 7, outsideZ, bounds);
            }
        }
        for (int x : new int[]{2, 19}) {
            for (int z : new int[]{2, 12}) {
                fill(level, bounds, x, 2, z, x, 12, z, NETHER_BRICK);
            }
        }
    }

    private void ceiling(WorldGenLevel level, BoundingBox bounds) {
        fill(level, bounds, 3, 12, 12, 18, 12, 12, BACK);
        fill(level, bounds, 3, 12, 2, 18, 12, 2, FRONT);
        fill(level, bounds, 2, 12, 3, 2, 12, 11, RIGHT);
        fill(level, bounds, 19, 12, 3, 19, 12, 11, LEFT);
        for (int x : new int[]{5, 16}) {
            fill(level, bounds, x, 12, 4, x, 12, 10, NETHERBRICK_SLAB_TOP);
            placeBlock(level, FRONT, x, 11, 2, bounds);
            placeBlock(level, FRONT, x, 12, 3, bounds);
            placeBlock(level, NETHER_BRICK, x, 12, 2, bounds);
            placeBlock(level, BACK, x, 11, 12, bounds);
            placeBlock(level, BACK, x, 12, 11, bounds);
            placeBlock(level, NETHER_BRICK, x, 12, 12, bounds);
        }
        for (int z : new int[]{5, 9}) {
            fill(level, bounds, 4, 12, z, 17, 12, z, NETHERBRICK_SLAB_TOP);
            placeBlock(level, RIGHT, 2, 11, z, bounds);
            placeBlock(level, RIGHT, 3, 12, z, bounds);
            placeBlock(level, NETHER_BRICK, 2, 12, z, bounds);
            placeBlock(level, LEFT, 19, 11, z, bounds);
            placeBlock(level, LEFT, 18, 12, z, bounds);
            placeBlock(level, NETHER_BRICK, 19, 12, z, bounds);
            for (int x : new int[]{5, 16}) {
                placeBlock(level, LANTERN, x, 13, z, bounds);
                placeBlock(level, Blocks.AIR.defaultBlockState(), x, 12, z, bounds);
            }
        }
    }

    private void bridge(WorldGenLevel level, BoundingBox bounds) {
        fill(level, bounds, 9, 7, 7, 9, 12, 7, NETHER_BRICK);
        fill(level, bounds, 12, 7, 7, 12, 12, 7, NETHER_BRICK);
        fill(level, bounds, 10, 2, 7, 11, 6, 7, NETHER_BRICK);
        fill(level, bounds, 10, 7, 2, 11, 7, 12, NETHER_BRICK);
        fill(level, bounds, 9, 2, 2, 12, 7, 2, NETHER_BRICK);
        fill(level, bounds, 9, 2, 12, 12, 7, 12, NETHER_BRICK);

        fill(level, bounds, 9, 8, 8, 9, 8, 12, BACK);
        fill(level, bounds, 9, 12, 8, 9, 12, 12, BACK);
        fill(level, bounds, 12, 8, 8, 12, 8, 12, BACK);
        fill(level, bounds, 12, 12, 8, 12, 12, 12, BACK);

        fill(level, bounds, 9, 9, 12, 9, 11, 12, BACK);
        fill(level, bounds, 12, 9, 12, 12, 11, 12, BACK);

        fill(level, bounds, 9, 8, 2, 9, 8, 6, FRONT);
        fill(level, bounds, 9, 12, 2, 9, 12, 6, FRONT);
        fill(level, bounds, 12, 8, 2, 12, 8, 6, FRONT);
        fill(level, bounds, 12, 12, 2, 12, 12, 6, FRONT);

        fill(level, bounds, 9, 9, 2, 9, 11, 2, FRONT);
        fill(level, bounds, 12, 9, 2, 12, 11, 2, FRONT);

        fill(level, bounds, 9, 11, 3, 9, 11, 6, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 9, 11, 8, 9, 11, 11, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 12, 11, 3, 12, 11, 6, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 12, 11, 8, 12, 11, 11, NETHERBRICK_SLAB_TOP);

        fill(level, bounds, 9, 7, 3, 9, 7, 11, LEFT);
        fill(level, bounds, 12, 7, 3, 12, 7, 11, RIGHT);

        fill(level, bounds, 10, 6, 5, 11, 6, 6, BACK);
        fill(level, bounds, 10, 5, 6, 11, 5, 6, BACK);
        fill(level, bounds, 10, 6, 10, 11, 6, 11, BACK);
        fill(level, bounds, 10, 5, 11, 11, 5, 11, BACK);

        fill(level, bounds, 10, 6, 3, 11, 6, 4, FRONT);
        fill(level, bounds, 10, 5, 3, 11, 5, 3, FRONT);
        fill(level, bounds, 10, 6, 8, 11, 6, 9, FRONT);
        fill(level, bounds, 10, 5, 8, 11, 5, 8, FRONT);

        fill(level, bounds, 2, 8, 7, 8, 8, 7, RIGHT);
        fill(level, bounds, 13, 8, 7, 19, 8, 7, LEFT);
        fill(level, bounds, 2, 7, 7, 8, 7, 7, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 13, 7, 7, 19, 7, 7, NETHERBRICK_SLAB_TOP);

        fill(level, bounds, 10, 12, 3, 11, 12, 11, NETHERBRICK_SLAB_TOP);
    }
}
