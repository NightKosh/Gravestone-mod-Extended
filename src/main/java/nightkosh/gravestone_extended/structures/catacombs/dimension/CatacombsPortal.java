package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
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
import nightkosh.gravestone_extended.structures.catacombs.ACatacombsPiece;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsPortal extends ACatacombsPiece {
    private static final int SIZE = 23;
    private static final int HEIGHT = 14;
    private static final int BRIDGE_Y = 7;
    private static final int PORTAL_X = 10;
    private static final BlockState GLASS = Blocks.STAINED_GLASS.lime()
            .defaultBlockState();
    private static final BlockState LANTERN = Blocks.SEA_LANTERN.defaultBlockState();
    // The hall is placed directly in loaded chunks, after structure post-processing.
    private static final BlockState FRONT_BARS = Blocks.IRON_BARS.defaultBlockState()
            .setValue(IronBarsBlock.EAST, true)
            .setValue(IronBarsBlock.WEST, true);
    private static final BlockState SIDE_BARS = Blocks.IRON_BARS.defaultBlockState()
            .setValue(IronBarsBlock.NORTH, true)
            .setValue(IronBarsBlock.SOUTH, true);
    private static final BlockState ARCH = Blocks.NETHER_BRICK_STAIRS.defaultBlockState()
            .setValue(StairBlock.HALF, Half.TOP);
    private static final BlockState FRONT = ARCH.setValue(StairBlock.FACING, Direction.SOUTH);
    private static final BlockState BACK = ARCH.setValue(StairBlock.FACING, Direction.NORTH);
    private static final BlockState LEFT = ARCH.setValue(StairBlock.FACING, Direction.EAST);
    private static final BlockState RIGHT = ARCH.setValue(StairBlock.FACING, Direction.WEST);

    private CatacombsPortal(BoundingBox box, Direction direction) {
        super(GSEFeatures.CATACOMBS_PORTAL.get(), box, SIZE, SIZE, direction);
    }

    public CatacombsPortal(CompoundTag tag) {
        super(GSEFeatures.CATACOMBS_PORTAL.get(), tag);
    }

    public static boolean create(ServerLevel level, BlockPos portal, Direction direction) {
        var back = portal.relative(direction.getOpposite());
        var box = BoundingBox.orientBox(back.getX(), back.getY(), back.getZ(),
                -PORTAL_X, -BRIDGE_Y - 1, 0, SIZE, HEIGHT, SIZE, direction);
        var border = level.getWorldBorder();
        if (!border.isWithinBounds(box.minX(), box.minZ()) || !border.isWithinBounds(box.maxX(), box.maxZ()) ||
                !level.isInsideBuildHeight(box.minY()) || !level.isInsideBuildHeight(box.maxY())) {
            return false;
        }
        // Never carve through an existing hall or player edits.
        for (var pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(),
                box.maxX(), box.maxY(), box.maxZ())) {
            if (!level.getBlockState(pos)
                    .is(Blocks.BEDROCK)) {
                return false;
            }
        }
        place(level, portal, direction, box);
        return true;
    }

    public static void place(ServerLevel level, BlockPos portal, Direction direction, BoundingBox box) {
        var hall = new CatacombsPortal(box, direction);
        var random = RandomSource.create(level.getSeed() + Mth.getSeed(portal));
        hall.postProcess(level, level.structureManager(), level.getChunkSource()
                .getGenerator(), random, box, ChunkPos.containing(portal), portal);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                            RandomSource random, BoundingBox bounds, ChunkPos chunk, BlockPos reference) {
        var stoneBricks = new StoneBricks();
        var water = GSEBlocks.BLIGHTWATER.get()
                .defaultBlockState();
        shell(level, bounds, random, stoneBricks, water);
        lightsAndFalls(level, bounds, water);
        openings(level, bounds);
        arches(level, bounds);
        bridge(level, bounds);
        // Keep the landing clear even if a web was selected here.
        generateAirBox(level, bounds, 10, 8, 2, 12, 9, 2);
    }

    private void shell(WorldGenLevel level, BoundingBox bounds, RandomSource random,
                       StoneBricks stoneBricks, BlockState water) {
        fill(level, bounds, 0, 0, 0, 22, 13, 22, NETHER_BRICK);
        generateAirBox(level, bounds, 2, 2, 2, 20, 12, 20);

        // web
        webs(level, bounds, random, 2, 4, 2, 20, 12, 20);

        // floor
        generateBox(level, bounds, 2, 1, 2, 20, 1, 20, false, random, stoneBricks);

        fill(level, bounds, 1, 1, 1, 21, 1, 1, NETHER_BRICK);
        fill(level, bounds, 1, 1, 5, 21, 1, 5, NETHER_BRICK);
        fill(level, bounds, 1, 1, 9, 21, 1, 9, NETHER_BRICK);
        fill(level, bounds, 1, 1, 13, 21, 1, 13, NETHER_BRICK);
        fill(level, bounds, 1, 1, 17, 21, 1, 17, NETHER_BRICK);
        fill(level, bounds, 1, 1, 21, 21, 1, 21, NETHER_BRICK);

        fill(level, bounds, 1, 1, 2, 1, 1, 21, NETHER_BRICK);
        fill(level, bounds, 5, 1, 2, 5, 1, 21, NETHER_BRICK);
        fill(level, bounds, 9, 1, 2, 9, 1, 21, NETHER_BRICK);
        fill(level, bounds, 13, 1, 2, 13, 1, 21, NETHER_BRICK);
        fill(level, bounds, 17, 1, 2, 17, 1, 21, NETHER_BRICK);
        fill(level, bounds, 21, 1, 2, 21, 1, 21, NETHER_BRICK);

        placeBlock(level, LANTERN, 5, 0, 5, bounds);
        placeBlock(level, LANTERN, 9, 0, 5, bounds);
        placeBlock(level, LANTERN, 13, 0, 5, bounds);
        placeBlock(level, LANTERN, 17, 0, 5, bounds);
        placeBlock(level, LANTERN, 5, 0, 9, bounds);
        placeBlock(level, LANTERN, 17, 0, 9, bounds);
        placeBlock(level, LANTERN, 5, 0, 13, bounds);
        placeBlock(level, LANTERN, 17, 0, 13, bounds);
        placeBlock(level, LANTERN, 5, 0, 17, bounds);
        placeBlock(level, LANTERN, 9, 0, 17, bounds);
        placeBlock(level, LANTERN, 13, 0, 17, bounds);
        placeBlock(level, LANTERN, 17, 0, 17, bounds);

        placeBlock(level, GLASS, 5, 1, 5, bounds);
        placeBlock(level, GLASS, 9, 1, 5, bounds);
        placeBlock(level, GLASS, 13, 1, 5, bounds);
        placeBlock(level, GLASS, 17, 1, 5, bounds);
        placeBlock(level, GLASS, 5, 1, 9, bounds);
        placeBlock(level, GLASS, 17, 1, 9, bounds);
        placeBlock(level, GLASS, 5, 1, 13, bounds);
        placeBlock(level, GLASS, 17, 1, 13, bounds);
        placeBlock(level, GLASS, 5, 1, 17, bounds);
        placeBlock(level, GLASS, 9, 1, 17, bounds);
        placeBlock(level, GLASS, 13, 1, 17, bounds);
        placeBlock(level, GLASS, 17, 1, 17, bounds);

        fill(level, bounds, 2, 2, 2, 20, 3, 20, water);

        // ceiling
        generateBox(level, bounds, 2, 13, 2, 20, 13, 20, false, random, stoneBricks);

        fill(level, bounds, 1, 13, 1, 21, 13, 1, NETHER_BRICK);
        fill(level, bounds, 1, 13, 5, 21, 13, 5, NETHER_BRICK);
        fill(level, bounds, 1, 13, 9, 21, 13, 9, NETHER_BRICK);
        fill(level, bounds, 1, 13, 13, 21, 13, 13, NETHER_BRICK);
        fill(level, bounds, 1, 13, 17, 21, 13, 17, NETHER_BRICK);
        fill(level, bounds, 1, 13, 21, 21, 13, 21, NETHER_BRICK);

        fill(level, bounds, 1, 13, 2, 1, 13, 20, NETHER_BRICK);
        fill(level, bounds, 5, 13, 2, 5, 13, 20, NETHER_BRICK);
        fill(level, bounds, 9, 13, 2, 9, 13, 20, NETHER_BRICK);
        fill(level, bounds, 13, 13, 2, 13, 13, 20, NETHER_BRICK);
        fill(level, bounds, 17, 13, 2, 17, 13, 20, NETHER_BRICK);
        fill(level, bounds, 21, 13, 2, 21, 13, 20, NETHER_BRICK);

        placeBlock(level, LANTERN, 5, 13, 5, bounds);
        placeBlock(level, LANTERN, 17, 13, 5, bounds);
        placeBlock(level, LANTERN, 17, 13, 17, bounds);
        placeBlock(level, LANTERN, 5, 13, 17, bounds);

        // walls
        generateBox(level, bounds, 1, 2, 2, 1, 12, 20, false, random, stoneBricks);
        generateBox(level, bounds, 21, 2, 2, 21, 12, 20, false, random, stoneBricks);
        generateBox(level, bounds, 2, 2, 1, 20, 12, 1, false, random, stoneBricks);
        generateBox(level, bounds, 2, 2, 21, 20, 12, 21, false, random, stoneBricks);

        fill(level, bounds, 1, 7, 2, 1, 7, 20, NETHER_BRICK);
        fill(level, bounds, 21, 7, 2, 21, 7, 20, NETHER_BRICK);
        fill(level, bounds, 2, 7, 1, 20, 7, 1, NETHER_BRICK);
        fill(level, bounds, 2, 7, 21, 20, 7, 21, NETHER_BRICK);

        fill(level, bounds, 1, 2, 1, 1, 12, 1, NETHER_BRICK);
        fill(level, bounds, 5, 2, 1, 5, 12, 1, NETHER_BRICK);
        fill(level, bounds, 9, 2, 1, 9, 12, 1, NETHER_BRICK);
        fill(level, bounds, 13, 2, 1, 13, 12, 1, NETHER_BRICK);
        fill(level, bounds, 17, 2, 1, 17, 12, 1, NETHER_BRICK);
        fill(level, bounds, 21, 2, 1, 21, 12, 1, NETHER_BRICK);
        fill(level, bounds, 1, 2, 21, 1, 12, 21, NETHER_BRICK);
        fill(level, bounds, 5, 2, 21, 5, 12, 21, NETHER_BRICK);
        fill(level, bounds, 9, 2, 21, 9, 12, 21, NETHER_BRICK);
        fill(level, bounds, 13, 2, 21, 13, 12, 21, NETHER_BRICK);
        fill(level, bounds, 17, 2, 21, 17, 12, 21, NETHER_BRICK);
        fill(level, bounds, 21, 2, 21, 21, 12, 21, NETHER_BRICK);

        fill(level, bounds, 1, 2, 5, 1, 12, 5, NETHER_BRICK);
        fill(level, bounds, 1, 2, 9, 1, 12, 9, NETHER_BRICK);
        fill(level, bounds, 1, 2, 13, 1, 12, 13, NETHER_BRICK);
        fill(level, bounds, 1, 2, 17, 1, 12, 17, NETHER_BRICK);
        fill(level, bounds, 21, 2, 5, 21, 12, 5, NETHER_BRICK);
        fill(level, bounds, 21, 2, 9, 21, 12, 9, NETHER_BRICK);
        fill(level, bounds, 21, 2, 13, 21, 12, 13, NETHER_BRICK);
        fill(level, bounds, 21, 2, 17, 21, 12, 17, NETHER_BRICK);

        fill(level, bounds, 9, 7, 9, 9, 12, 9, NETHER_BRICK);
        fill(level, bounds, 13, 7, 9, 13, 12, 9, NETHER_BRICK);
        fill(level, bounds, 9, 7, 13, 9, 12, 13, NETHER_BRICK);
        fill(level, bounds, 13, 7, 13, 13, 12, 13, NETHER_BRICK);
        fill(level, bounds, 10, 2, 9, 12, 6, 13, NETHER_BRICK);
        fill(level, bounds, 9, 2, 10, 13, 6, 12, NETHER_BRICK);

        fill(level, bounds, 2, 2, 2, 2, 12, 2, NETHER_BRICK);
        fill(level, bounds, 20, 2, 2, 20, 12, 2, NETHER_BRICK);
        fill(level, bounds, 2, 2, 20, 2, 12, 20, NETHER_BRICK);
        fill(level, bounds, 20, 2, 20, 20, 12, 20, NETHER_BRICK);
    }

    private void lightsAndFalls(WorldGenLevel level, BoundingBox bounds, BlockState water) {
        placeBlock(level, LANTERN, 0, 7, 5, bounds);
        placeBlock(level, LANTERN, 0, 7, 17, bounds);
        placeBlock(level, GLASS, 1, 7, 5, bounds);
        placeBlock(level, GLASS, 1, 7, 17, bounds);
        placeBlock(level, LANTERN, 22, 7, 5, bounds);
        placeBlock(level, LANTERN, 22, 7, 17, bounds);
        placeBlock(level, GLASS, 21, 7, 5, bounds);
        placeBlock(level, GLASS, 21, 7, 17, bounds);

        placeBlock(level, LANTERN, 5, 7, 0, bounds);
        placeBlock(level, LANTERN, 17, 7, 0, bounds);
        placeBlock(level, GLASS, 5, 7, 1, bounds);
        placeBlock(level, GLASS, 17, 7, 1, bounds);
        placeBlock(level, LANTERN, 5, 7, 22, bounds);
        placeBlock(level, LANTERN, 17, 7, 22, bounds);
        placeBlock(level, GLASS, 5, 7, 21, bounds);
        placeBlock(level, GLASS, 17, 7, 21, bounds);

        // wall water
        placeBlock(level, water, 1, 10, 5, bounds);
        placeBlock(level, water, 1, 10, 17, bounds);
        placeBlock(level, water, 21, 10, 5, bounds);
        placeBlock(level, water, 21, 10, 17, bounds);

        placeBlock(level, water, 5, 10, 1, bounds);
        placeBlock(level, water, 17, 10, 1, bounds);
        placeBlock(level, water, 5, 10, 21, bounds);
        placeBlock(level, water, 17, 10, 21, bounds);
    }

    private void openings(WorldGenLevel level, BoundingBox bounds) {
        var portal = GSEBlocks.PORTAL_CATACOMBS.get()
                .defaultBlockState()
                .setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
        fill(level, bounds, 9, 7, 0, 13, 12, 1, NETHER_BRICK);
        fill(level, bounds, 10, 8, 1, 12, 11, 1, portal);
        fill(level, bounds, 10, 8, 0, 12, 11, 0, LANTERN);

        // exits
        fill(level, bounds, 9, 7, 21, 13, 12, 22, NETHER_BRICK);
        fill(level, bounds, 10, 8, 21, 12, 10, 21, FRONT_BARS);

        fill(level, bounds, 0, 7, 9, 1, 12, 13, NETHER_BRICK);
        fill(level, bounds, 1, 8, 10, 1, 10, 12, SIDE_BARS);

        fill(level, bounds, 21, 7, 9, 22, 12, 13, NETHER_BRICK);
        fill(level, bounds, 21, 8, 10, 21, 10, 12, SIDE_BARS);
    }

    private void arches(WorldGenLevel level, BoundingBox bounds) {
        fill(level, bounds, 5, 12, 4, 5, 12, 18, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 17, 12, 4, 17, 12, 18, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 4, 12, 5, 18, 12, 5, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 4, 12, 17, 18, 12, 17, NETHERBRICK_SLAB_TOP);

        placeBlock(level, Blocks.AIR.defaultBlockState(), 5, 12, 5, bounds);
        placeBlock(level, Blocks.AIR.defaultBlockState(), 5, 12, 17, bounds);
        placeBlock(level, Blocks.AIR.defaultBlockState(), 17, 12, 5, bounds);
        placeBlock(level, Blocks.AIR.defaultBlockState(), 17, 12, 17, bounds);


        fill(level, bounds, 3, 12, 20, 19, 12, 20, BACK);
        fill(level, bounds, 3, 12, 2, 19, 12, 2, FRONT);
        fill(level, bounds, 2, 12, 3, 2, 12, 19, RIGHT);
        fill(level, bounds, 20, 12, 3, 20, 12, 19, LEFT);

        placeBlock(level, RIGHT, 2, 11, 5, bounds);
        placeBlock(level, RIGHT, 3, 12, 5, bounds);
        placeBlock(level, NETHER_BRICK, 2, 12, 5, bounds);

        placeBlock(level, RIGHT, 2, 11, 17, bounds);
        placeBlock(level, RIGHT, 3, 12, 17, bounds);
        placeBlock(level, NETHER_BRICK, 2, 12, 17, bounds);

        placeBlock(level, LEFT, 20, 11, 5, bounds);
        placeBlock(level, LEFT, 19, 12, 5, bounds);
        placeBlock(level, NETHER_BRICK, 20, 12, 5, bounds);

        placeBlock(level, LEFT, 20, 11, 17, bounds);
        placeBlock(level, LEFT, 19, 12, 17, bounds);
        placeBlock(level, NETHER_BRICK, 20, 12, 17, bounds);

        placeBlock(level, FRONT, 5, 11, 2, bounds);
        placeBlock(level, FRONT, 5, 12, 3, bounds);
        placeBlock(level, NETHER_BRICK, 5, 12, 2, bounds);

        placeBlock(level, FRONT, 17, 11, 2, bounds);
        placeBlock(level, FRONT, 17, 12, 3, bounds);
        placeBlock(level, NETHER_BRICK, 17, 12, 2, bounds);

        placeBlock(level, BACK, 5, 11, 20, bounds);
        placeBlock(level, BACK, 5, 12, 19, bounds);
        placeBlock(level, NETHER_BRICK, 5, 12, 20, bounds);

        placeBlock(level, BACK, 17, 11, 20, bounds);
        placeBlock(level, BACK, 17, 12, 19, bounds);
        placeBlock(level, NETHER_BRICK, 17, 12, 20, bounds);
    }

    private void bridge(WorldGenLevel level, BoundingBox bounds) {
        fill(level, bounds, 10, 7, 2, 12, 7, 20, NETHER_BRICK);
        fill(level, bounds, 9, 2, 2, 13, 7, 2, NETHER_BRICK);
        fill(level, bounds, 9, 2, 20, 13, 7, 20, NETHER_BRICK);

        fill(level, bounds, 9, 8, 14, 9, 8, 20, BACK);
        fill(level, bounds, 9, 12, 14, 9, 12, 20, BACK);
        fill(level, bounds, 13, 8, 14, 13, 8, 20, BACK);
        fill(level, bounds, 13, 12, 14, 13, 12, 20, BACK);

        fill(level, bounds, 9, 9, 20, 9, 11, 20, BACK);
        fill(level, bounds, 13, 9, 20, 13, 11, 20, BACK);

        fill(level, bounds, 9, 8, 2, 9, 8, 8, FRONT);
        fill(level, bounds, 9, 12, 2, 9, 12, 8, FRONT);
        fill(level, bounds, 13, 8, 2, 13, 8, 8, FRONT);
        fill(level, bounds, 13, 12, 2, 13, 12, 8, FRONT);

        fill(level, bounds, 9, 9, 2, 9, 11, 2, FRONT);
        fill(level, bounds, 13, 9, 2, 13, 11, 2, FRONT);

        fill(level, bounds, 9, 11, 3, 9, 11, 8, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 9, 11, 14, 9, 11, 19, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 13, 11, 3, 13, 11, 8, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 13, 11, 14, 13, 11, 19, NETHERBRICK_SLAB_TOP);

        fill(level, bounds, 9, 7, 3, 9, 7, 19, LEFT);
        fill(level, bounds, 13, 7, 3, 13, 7, 19, RIGHT);

        fill(level, bounds, 10, 6, 7, 12, 6, 7, BACK);
        fill(level, bounds, 10, 5, 8, 12, 5, 8, BACK);
        fill(level, bounds, 10, 6, 18, 12, 6, 19, BACK);
        fill(level, bounds, 10, 5, 19, 12, 5, 20, BACK);

        fill(level, bounds, 10, 6, 3, 12, 6, 4, FRONT);
        fill(level, bounds, 10, 5, 3, 12, 5, 3, FRONT);
        fill(level, bounds, 10, 6, 14, 12, 6, 15, FRONT);
        fill(level, bounds, 10, 5, 14, 12, 5, 14, FRONT);

        fill(level, bounds, 7, 6, 10, 7, 6, 12, LEFT);
        fill(level, bounds, 8, 5, 10, 8, 5, 12, LEFT);
        fill(level, bounds, 18, 6, 10, 19, 6, 12, LEFT);
        fill(level, bounds, 19, 5, 10, 19, 5, 12, LEFT);

        fill(level, bounds, 3, 6, 10, 4, 6, 12, RIGHT);
        fill(level, bounds, 3, 5, 10, 3, 5, 12, RIGHT);
        fill(level, bounds, 14, 6, 10, 15, 6, 12, RIGHT);
        fill(level, bounds, 14, 5, 10, 14, 5, 12, RIGHT);

        fill(level, bounds, 3, 8, 9, 8, 8, 9, RIGHT);
        fill(level, bounds, 14, 8, 9, 19, 8, 9, LEFT);
        fill(level, bounds, 3, 7, 9, 8, 7, 9, BACK);
        fill(level, bounds, 14, 7, 9, 19, 7, 9, BACK);
        fill(level, bounds, 3, 8, 13, 8, 8, 13, RIGHT);
        fill(level, bounds, 14, 8, 13, 19, 8, 13, LEFT);
        fill(level, bounds, 3, 7, 13, 8, 7, 13, FRONT);
        fill(level, bounds, 14, 7, 13, 19, 7, 13, FRONT);

        fill(level, bounds, 3, 7, 10, 19, 7, 12, NETHER_BRICK);

        fill(level, bounds, 2, 2, 9, 2, 7, 13, NETHER_BRICK);
        fill(level, bounds, 20, 2, 9, 20, 7, 13, NETHER_BRICK);

        fill(level, bounds, 2, 8, 9, 2, 11, 9, RIGHT);
        fill(level, bounds, 2, 8, 13, 2, 11, 13, RIGHT);
        fill(level, bounds, 20, 8, 9, 20, 11, 9, LEFT);
        fill(level, bounds, 20, 8, 13, 20, 11, 13, LEFT);

        fill(level, bounds, 3, 12, 9, 8, 12, 9, RIGHT);
        fill(level, bounds, 14, 12, 9, 19, 12, 9, LEFT);
        fill(level, bounds, 3, 11, 9, 8, 11, 9, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 14, 11, 9, 19, 11, 9, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 3, 12, 13, 8, 12, 13, RIGHT);
        fill(level, bounds, 14, 12, 13, 19, 12, 13, LEFT);
        fill(level, bounds, 3, 11, 13, 8, 11, 13, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 14, 11, 13, 19, 11, 13, NETHERBRICK_SLAB_TOP);

        fill(level, bounds, 10, 12, 3, 12, 12, 19, NETHERBRICK_SLAB_TOP);
        fill(level, bounds, 3, 12, 10, 19, 12, 12, NETHERBRICK_SLAB_TOP);
    }

}
