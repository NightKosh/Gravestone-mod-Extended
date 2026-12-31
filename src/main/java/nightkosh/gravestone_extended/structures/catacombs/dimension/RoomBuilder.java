package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.worldgen.SingleGraveFeature;
import nightkosh.gravestone_extended.worldgen.GeneratedStatue;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsPileOfBonesSelector;
import nightkosh.gravestone_extended.core.GSELootTables;
import nightkosh.gravestone_extended.structures.catacombs.ACatacombsPiece;
import nightkosh.gravestone_extended.structures.catacombs.ACatacombsBaseComponent;

import java.util.List;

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
    private record CrawlerBlocks(Block plain, Block skull) {
    }

    private static final List<CrawlerBlocks> CRAWLERS = List.of(
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_SKELETON_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_SKELETON_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_STRAY_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_STRAY_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_BOGGED_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_BOGGED_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_PARCHED_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_PARCHED_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_WITHER_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_WITHER_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_ZOMBIE_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_ZOMBIE_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_HUSK_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_HUSK_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_FROSTBITE_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_FROSTBITE_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_DROWNED_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_DROWNED_CRAWLER.get()),
            new CrawlerBlocks(GSEBlocks.BONE_BLOCK_PIGLIN_CRAWLER.get(), GSEBlocks.BONE_BLOCK_SKULL_PIGLIN_CRAWLER.get()));

    private static final float EXTRA_SPIDER_WEBS = 0.3F;
    private static final Block[] VALUABLES = {
            Blocks.GOLD_BLOCK, Blocks.LAPIS_BLOCK, Blocks.REDSTONE_BLOCK,
            Blocks.GOLD_BLOCK, Blocks.LAPIS_BLOCK, Blocks.REDSTONE_BLOCK,
            Blocks.DIAMOND_BLOCK, Blocks.EMERALD_BLOCK
    };
    static final BlockState NIGHT_STONE = GSEBlocks.NIGHT_STONE.get()
            .defaultBlockState();
    static final BlockState BLIGHTWATER = GSEBlocks.BLIGHTWATER.get()
            .defaultBlockState();
    static final BlockState BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    static final BlockState CHISELED_STONE_BRICKS = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
    static final BlockState TRIPWIRE_HOOK = Blocks.TRIPWIRE_HOOK.defaultBlockState();
    static final BlockState TNT = Blocks.TNT.defaultBlockState();
    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private final ServerLevel level;
    private final Room room;
    private final ERoomType type;
    private final RandomSource random;
    private final Direction right;
    private final int radius;

    public RoomBuilder(ServerLevel level, Room room) {
        this.level = level;
        this.room = room;
        type = room.type();
        random = RandomSource.create(level.getSeed() + Mth.getSeed(room.entrance()));
        right = room.forward().getClockWise();
        radius = type.width / 2;
    }

    public boolean fits() {
        var box = room.bounds();
        var border = level.getWorldBorder();
        return border.isWithinBounds(box.minX(), box.minZ()) &&
                border.isWithinBounds(box.maxX(), box.maxZ()) &&
                level.isInsideBuildHeight(box.minY()) &&
                level.isInsideBuildHeight(box.maxY());
    }

    public boolean untouched(List<Room> built) {
        var box = room.bounds();
        if (!fits()) {
            return false;
        }
        var shared = built.stream()
                .filter(previous -> previous.level() == room.level())
                .map(Room::bounds)
                .filter(box::intersects)
                .toList();
        for (var pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (!level.getBlockState(pos).is(Blocks.BEDROCK) &&
                    shared.stream().noneMatch(wall -> wall.isInside(pos))) {
                return false;
            }
        }
        return true;
    }

    // Local x is measured from the passage center, y from the entrance floor.
    public void set(int x, int y, int z, BlockState state) {
        level.setBlock(position(x, y, z), state, Block.UPDATE_CLIENTS);
    }

    private BlockPos position(int x, int y, int z) {
        return room.entrance()
                .relative(room.forward(), z)
                .relative(right, x)
                .above(y);
    }

    public void build() {
        build(true);
    }

    public void build(boolean clearPreviousRow) {
        switch (type) {
            case PORTAL -> {
                return;
            }
            case CORRIDOR -> Corridor.build(this);
            case CORRIDOR_GRAVE -> CorridorGrave.build(this);
            case CORRIDOR_TRAP -> CorridorTrap.build(this);
            case CORRIDOR_SPIDERS -> CorridorSpiders.build(this);
            case CROSSING -> Crossing.build(this);
            case CREEPER_ROOM -> CreeperRoom.build(this);
            case HALL_ENDER -> HallEnder.build(this);
            case HALL_GRAVE -> HallGrave.build(this);
            case HALL_STATUES -> HallStatues.build(this);
            case BRIDGE -> Bridge.build(this);
            case TREASURY -> Treasury.build(this);
            case WITHER -> WitherHall.build(this, room);
            case STAIRS -> Stairs.build(this, room);
        }
        // Clear the approach unless this is a standalone room or a portal grille.
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= DOOR_HEIGHT; y++) {
                // The treasury is a dead end hidden behind a single breakable wall.
                if (type != ERoomType.TREASURY) {
                    set(x, y, 0, AIR);
                }
                if (clearPreviousRow) {
                    set(x, y, -1, AIR);
                }
            }
        }
    }

    // Legacy plans measure from the left edge and the lowest layer of the room.
    public RandomSource randomAt(int x, int y, int z) {
        return RandomSource.create(level.getSeed())
                .forkPositional()
                .at(position(x - radius, y - type.belowFloor, z));
    }

    public void chest(int x, int y, int z, Direction facing) {
        var pos = position(x - radius, y - type.belowFloor, z);
        CatacombsChest.place(level, pos, facing, type, randomAt(x, y, z));
    }

    public void dispenser(int x, int y, int z, Direction facing) {
        var pos = position(x - radius, y - type.belowFloor, z);
        var state = Blocks.DISPENSER.defaultBlockState()
                .setValue(DispenserBlock.FACING, facing);
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        var loot = ResourceKey.create(Registries.LOOT_TABLE, GSELootTables.CATACOMBS_TRAP_DISPENSER);
        RandomizableContainer.setBlockEntityLootTable(level, randomAt(x, y, z), pos, loot);
    }

    public void spawner(int x, int y, int z, EntityType<?> mob) {
        var pos = position(x - radius, y - type.belowFloor, z);
        var state = Blocks.SPAWNER.defaultBlockState();
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(mob, randomAt(x, y, z));
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public void statue(int x, int y, int z, Direction facing) {
        var pos = position(x - radius, y - type.belowFloor, z);
        GeneratedStatue.place(level, pos, facing, type);
    }

    public void grave(int x, int y, int z, Direction facing, EnumGraveTypeByEntity pool, GraveContentType content) {
        var pos = position(x - radius, y - type.belowFloor, z);
        var center = room.entrance().relative(room.forward(), type.length / 2);
        SingleGraveFeature.placeInStructure(level, pos, facing, pool, content, center);
    }

    public void place(BlockState state, int x, int y, int z) {
        set(x - radius, y - type.belowFloor, z, state);
    }

    public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    place(state, x, y, z);
                }
            }
        }
    }

    public void masonry(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    place(masonry(), x, y, z);
                }
            }
        }
    }

    // Decorate last so webs, graves, chests and other fixtures keep their original positions.
    public void bonePiles(int x0, int z0, int x1, int z1) {
        if (GSEConfigs.GENERATE_PILES_OF_BONES.get()) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    var pos = position(x - radius, 1, z);
                    if (level.isEmptyBlock(pos) && CatacombsPileOfBonesSelector.shouldPlace(random)) {
                        level.setBlock(pos, CatacombsPileOfBonesSelector.select(random), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    public void webs(int x0, int y0, int z0, int x1, int y1, int z1) {
        float chance = ACatacombsBaseComponent.WEB_GENERATION_CHANCE;
        if (type == ERoomType.CORRIDOR_SPIDERS) {
            chance += EXTRA_SPIDER_WEBS;
        }
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (random.nextFloat() < chance && level.isEmptyBlock(position(x - radius, y - type.belowFloor, z))) {
                        place(Blocks.COBWEB.defaultBlockState(), x, y, z);
                    }
                }
            }
        }
    }

    public Direction forward() {
        return room.forward();
    }

    public Direction right() {
        return right;
    }

    public BlockState stair(Direction facing, Half half) {
        return Blocks.NETHER_BRICK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    public void trim(int x, int y, int z, Half half) {
        for (int dx = -1; dx <= 1; dx++) {
            place(stair(forward(), half), x + dx, y, z - 1);
            place(stair(forward().getOpposite(), half), x + dx, y, z + 1);
        }
        place(stair(right, half), x - 1, y, z);
        place(stair(right.getOpposite(), half), x + 1, y, z);
    }

    public BlockState valuable() {
        return VALUABLES[random.nextInt(VALUABLES.length)].defaultBlockState();
    }

    public boolean roll(int percent) {
        return random.nextInt(100) < percent;
    }

    public BlockState masonry() {
        if (room.level() < BONE_LEVEL) {
            return ACatacombsPiece.stoneBrick(random);
        }
        boolean skull = random.nextInt(SKULL_FREQUENCY) == 0;
        int roll = random.nextInt(100);
        if (roll < CRAWLER_PERCENT) {
            // The same 60 successful rolls give each of the ten variants six outcomes.
            // Reusing the roll preserves the seeded positions of skulls, crawlers and decorations.
            var variant = CRAWLERS.get(roll % CRAWLERS.size());
            var block = skull ?
                    variant.skull() :
                    variant.plain();
            return block.defaultBlockState();
        }
        var block = skull ?
                GSEBlocks.BONE_BLOCK_SKULL :
                GSEBlocks.BONE_BLOCK;
        return block.get().defaultBlockState();
    }

}
