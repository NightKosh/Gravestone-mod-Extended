package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsPiece;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsBaseComponent;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class RoomBuilder {
    static final int DOOR_HEIGHT = 3;
    static final int BONE_LEVEL = 3;
    private static final int SKULL_FREQUENCY = 5;
    private static final int CRAWLER_PERCENT = 60;
    static final BlockState BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private final ServerLevel level;
    private final Room room;
    private final RoomType type;
    private final RandomSource random;
    private final Direction right;
    private final int radius;
    private final int ceiling;

    public RoomBuilder(ServerLevel level, Room room) {
        this.level = level;
        this.room = room;
        type = room.type();
        random = RandomSource.create(level.getSeed() + Mth.getSeed(room.entrance()));
        right = room.forward()
                .getClockWise();
        radius = type.width / 2;
        ceiling = type.height - type.belowFloor - 1;
    }

    public boolean untouched() {
        var box = room.bounds();
        var border = level.getWorldBorder();
        if (!border.isWithinBounds(box.minX(), box.minZ()) || !border.isWithinBounds(box.maxX(), box.maxZ()) ||
                !level.isInsideBuildHeight(box.minY()) || !level.isInsideBuildHeight(box.maxY())) {
            return false;
        }
        for (var pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(),
                box.maxX(), box.maxY(), box.maxZ())) {
            if (!level.getBlockState(pos)
                    .is(Blocks.BEDROCK)) {
                return false;
            }
        }
        return true;
    }

    // Local x is measured from the passage center, y from the entrance floor.
    void set(int x, int y, int z, BlockState state) {
        var pos = room.entrance()
                .relative(room.forward(), z)
                .relative(right, x)
                .above(y);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    public void build() {
        if (type == RoomType.STAIRS) {
            Stairs.build(this, room);
        } else {
            chamber();
        }
        // Open only the selected doorway, including the two-block-thick portal hall wall.
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= DOOR_HEIGHT; y++) {
                set(x, y, -1, AIR);
                set(x, y, 0, AIR);
                var inner = room.entrance()
                        .relative(room.forward(), -2)
                        .relative(right, x)
                        .above(y);
                if (level.getBlockState(inner)
                        .is(Blocks.IRON_BARS)) {
                    level.setBlock(inner, AIR, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    // TODO Restore the individual halls' decorations, traps, graves and spawners.
    private void chamber() {
        for (int z = 0; z < type.length; z++) {
            for (int x = -radius; x <= radius; x++) {
                boolean wall = Math.abs(x) == radius || z == 0 || z == type.length - 1;
                if (type.belowFloor > 0) {
                    pit(x, z, wall);
                } else {
                    set(x, 0, z, floor(x, z));
                }
                for (int y = 1; y < ceiling; y++) {
                    if (wall) {
                        set(x, y, z, z == 0 || type == RoomType.CROSSING
                                ? BRICK
                                : masonry());
                    } else {
                        set(x, y, z, AIR);
                    }
                }
                set(x, ceiling, z, BRICK);
            }
        }
        if (type == RoomType.CROSSING) {
            Crossing.decorate(this, room.forward());
        }
        if (type == RoomType.WITHER_HALL) {
            // Mark the final chamber with the original treasure platform.
            for (int x = -1; x <= 1; x++) {
                for (int z = 17; z <= 19; z++) {
                    set(x, 0, z, x == 0 && z == 18
                            ? Blocks.EMERALD_BLOCK.defaultBlockState()
                            : Blocks.DIAMOND_BLOCK.defaultBlockState());
                }
            }
        }
        for (int z = 1; z < type.length - 1; z++) {
            for (int x = 1 - radius; x < radius; x++) {
                for (int y = 1; y <= DOOR_HEIGHT; y++) {
                    float chance = CatacombsBaseComponent.WEB_GENERATION_CHANCE;
                    if (type == RoomType.SPIDERS_CORRIDOR) {
                        chance += 0.3F;
                    }
                    if (random.nextFloat() < chance) {
                        var pos = room.entrance()
                                .relative(room.forward(), z)
                                .relative(right, x)
                                .above(y);
                        if (level.isEmptyBlock(pos)) {
                            set(x, y, z, Blocks.COBWEB.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    private BlockState floor(int x, int z) {
        if (z == 0 || (type == RoomType.CROSSING && ((x + radius) % 4 == 0 || z % 4 == 0))) {
            return GSEBlocks.NIGHT_STONE.get()
                    .defaultBlockState();
        }
        return masonry();
    }

    private void pit(int x, int z, boolean wall) {
        set(x, -type.belowFloor, z, BRICK);
        for (int y = 1 - type.belowFloor; y < 0; y++) {
            if (wall) {
                set(x, y, z, BRICK);
            } else if (y <= 2 - type.belowFloor) {
                set(x, y, z, GSEBlocks.BLIGHTWATER.get()
                        .defaultBlockState());
            } else {
                set(x, y, z, AIR);
            }
        }
        boolean walkway = Math.abs(x) <= 1 || (type == RoomType.CREEPER_ROOM && Math.abs(z - type.length / 2) <= 1);
        set(x, 0, z, wall || walkway
                ? BRICK
                : AIR);
    }

    BlockState masonry() {
        if (room.level() < BONE_LEVEL) {
            return CatacombsPiece.stoneBrick(random);
        }
        boolean skull = random.nextInt(SKULL_FREQUENCY) == 0;
        boolean crawler = random.nextInt(100) < CRAWLER_PERCENT;
        if (skull) {
            return crawler
                    ? GSEBlocks.BONE_BLOCK_SKULL_SKELETON_CRAWLER.get()
                            .defaultBlockState()
                    : GSEBlocks.BONE_BLOCK_SKULL.get()
                            .defaultBlockState();
        }
        return crawler
                ? GSEBlocks.BONE_BLOCK_SKELETON_CRAWLER.get()
                        .defaultBlockState()
                : GSEBlocks.BONE_BLOCK.get()
                        .defaultBlockState();
    }
}
