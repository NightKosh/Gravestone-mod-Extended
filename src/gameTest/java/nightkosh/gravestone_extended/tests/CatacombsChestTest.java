package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootTable;
import nightkosh.gravestone_extended.block.pile_of_bones.PileOfBones;
import nightkosh.gravestone_extended.block_entity.HauntedChestBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static net.minecraft.world.level.storage.loot.BuiltInLootTables.*;

final class CatacombsChestTest {
    private static final int SEARCH_LIMIT = 4096;

    static void check(GameTestHelper helper, ServerLevel level, Room room) {
        var forward = room.forward();
        var right = forward.getClockWise();
        var origin = room.entrance();
        switch (room.type()) {
            case GRAVE_CORRIDOR -> checkChest(helper, level, room.type(), origin.relative(forward, 2)
                    .above(), forward.getOpposite());
            case STATUES_HALL -> {
                for (int z : new int[]{6, 12}) {
                    var center = origin.relative(forward, z);
                    checkChest(helper, level, room.type(), center.relative(right, -2), right);
                    checkChest(helper, level, room.type(), center.relative(right, 2), right.getOpposite());
                }
            }
            case TREASURY -> {
                for (int z : new int[]{3, 5}) {
                    var center = origin.relative(forward, z)
                            .above();
                    checkChest(helper, level, room.type(), center.relative(right, -2), right);
                    checkChest(helper, level, room.type(), center.relative(right, 2), right.getOpposite());
                }
                checkChest(helper, level, room.type(), origin.relative(forward, 6)
                        .above(), forward.getOpposite());
                for (int side : new int[]{-3, 3}) {
                    for (int z = 3; z <= 5; z++) {
                        checkTnt(helper, level, origin.relative(right, side)
                                .relative(forward, z));
                    }
                }
                checkTnt(helper, level, origin.relative(forward, 7));
            }
        }
    }

    private static void checkTnt(GameTestHelper helper, ServerLevel level, BlockPos pos) {
        helper.assertTrue(level.getBlockState(pos)
                .is(Blocks.TNT), "Missing TNT at " + pos);
    }

    private static void checkChest(GameTestHelper helper, ServerLevel level, RoomType room, BlockPos pos,
            Direction facing) {
        var state = level.getBlockState(pos);
        var random = RandomSource.create(level.getSeed())
                .forkPositional()
                .at(pos);
        if (room == RoomType.GRAVE_CORRIDOR && random.nextInt(100) >= 40) {
            helper.assertTrue(state.isAir() || state.is(Blocks.COBWEB) || state.getBlock() instanceof PileOfBones,
                    "Unexpected corridor chest");
            return;
        }
        helper.assertTrue(state.getValue(BlockStateProperties.HORIZONTAL_FACING) == facing, "Chest facing at " + pos);
        if (room != RoomType.TREASURY && random.nextInt(7) == 0) {
            helper.assertTrue(level.getBlockEntity(pos) instanceof HauntedChestBlockEntity, "Missing haunted chest");
            return;
        }
        if (room == RoomType.TREASURY) {
            checkTnt(helper, level, pos.below());
        }
        var expected = room == RoomType.GRAVE_CORRIDOR
                ? Blocks.CHEST
                : Blocks.TRAPPED_CHEST;
        helper.assertTrue(state.is(expected) && !ChestBlock.isChestBlockedAt(level, pos), "Blocked or wrong chest at " + pos);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            var key = chest.getLootTable();
            boolean valuable = Set.of(STRONGHOLD_CORRIDOR, SIMPLE_DUNGEON, ABANDONED_MINESHAFT,
                    DESERT_PYRAMID, STRONGHOLD_CROSSING, STRONGHOLD_LIBRARY, NETHER_BRIDGE).contains(key);
            helper.assertTrue(valuable || room != RoomType.TREASURY &&
                    (JUNGLE_TEMPLE.equals(key) || VILLAGE_WEAPONSMITH.equals(key)), "Unexpected loot table " + key);
            helper.assertTrue(level.getServer()
                    .reloadableRegistries()
                    .getLootTable(key) != LootTable.EMPTY, "Missing loot table " + key);
        } else {
            helper.fail("Missing chest at " + pos);
        }
    }

    static void checkCorridorVariants(GameTestHelper helper, ServerLevel level) {
        // Find examples by position, then build only one corridor per variant.
        List<Block> variants = List.of(GSEBlocks.CHEST_WITH_BATS.get(), GSEBlocks.CHEST_WITH_SKELETON.get(),
                GSEBlocks.CHEST_WITH_GHOST.get());
        var missing = new HashSet<>(variants);
        missing.add(Blocks.CHEST);
        var random = RandomSource.create(level.getSeed())
                .forkPositional();
        for (int i = 0; i < SEARCH_LIMIT && !missing.isEmpty(); i++) {
            var pos = new BlockPos(3072 + i % 64, 120, 3072 + i / 64);
            var roll = random.at(pos);
            if (roll.nextInt(100) < 40) {
                var block = roll.nextInt(7) == 0
                        ? variants.get(roll.nextInt(variants.size()))
                        : Blocks.CHEST;
                if (missing.remove(block)) {
                    var room = new Room(RoomType.GRAVE_CORRIDOR, 1, pos.north(2)
                            .below(), Direction.SOUTH);
                    new RoomBuilder(level, room).build();
                    check(helper, level, room);
                    helper.assertTrue(level.getBlockState(pos)
                            .is(block), "Missing corridor variant " + block);
                    if (block == Blocks.CHEST && level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                        chest.unpackLootTable(null);
                        helper.assertTrue(!chest.isEmpty(), "Empty corridor loot");
                    }
                }
            }
        }
        helper.assertTrue(missing.isEmpty(), "Untested chest variants " + missing);
    }
}
