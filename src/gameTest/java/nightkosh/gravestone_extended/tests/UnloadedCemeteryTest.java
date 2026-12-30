package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.block.memorial.EMemorialType;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEItems;

import java.util.ArrayList;

/**
 * Gravestone mod - Extended
 * Wait for natural chunk unloading both before death and before reading the saved grave.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class UnloadedCemeteryTest {
    private static final int DISTANCE_FROM_TESTS = 1024;
    private static final int POLL_TICKS = 5;

    static void check(GameTestHelper helper) {
        // Start after the synchronous memorial tests have restored their bindings.
        helper.runAfterDelay(POLL_TICKS, () -> run(helper, false, false));
    }

    private static void run(GameTestHelper helper, boolean shared, boolean pet) {
        var world = helper.getLevel();
        var origin = shared
                ? world.getServer()
                        .getLevel(Level.NETHER)
                : world;
        var chunk = ChunkPos.containing(helper.absolutePos(BlockPos.ZERO)
                .east(DISTANCE_FROM_TESTS));
        var center = new BlockPos(chunk.getMiddleBlockX(), world.getMaxY() - 8, chunk.getMiddleBlockZ());
        var plot = CemeteryTransferTest.plot(center);
        var owner = helper.makeMockPlayer(GameType.SURVIVAL);
        var admin = new FakePlayer(world, helper.makeMockPlayer(GameType.CREATIVE)
                .getGameProfile()) {
            @Override
            public PermissionSet permissions() {
                return PermissionSet.ALL_PERMISSIONS;
            }
        };
        var type = pet
                ? GSEAttachments.PET_CEMETERIES
                : GSEAttachments.PLAYER_CEMETERIES;
        var saved = world.getData(type);
        var key = shared
                ? GSEItems.CEMETERY_KEY_SERVER
                : GSEItems.CEMETERY_KEY;
        var statue = pet
                ? EMemorialType.DOG
                : EMemorialType.OBELISK;
        var holder = shared
                ? admin
                : owner;
        var scenario = key.getId() + " / " + statue;
        helper.assertTrue(world.isEmptyBlock(center) && world.isEmptyBlock(plot) &&
                world.isEmptyBlock(plot.below()), "Remote test site occupied");
        world.setBlockAndUpdate(plot.below(), Blocks.STONE.defaultBlockState());
        CemeteryTransferTest.bind(helper, world, center, statue, holder, new ItemStack(key.get()));
        var initial = world.getChunkAt(center);
        afterUnload(helper, initial, () -> {
            LivingEntity entity = new FakePlayer(origin, owner.getGameProfile());
            if (pet) {
                var wolf = EntityTypes.WOLF.create(origin, EntitySpawnReason.COMMAND);
                wolf.tame(owner);
                entity = wolf;
            }
            var item = new ItemEntity(origin, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.DIAMOND));
            var drops = new ArrayList<ItemEntity>();
            drops.add(item);
            helper.assertTrue(unloaded(helper, chunk), "Chunk loaded before death: " + scenario);
            CommonHooks.onLivingDrops(entity, entity.damageSources()
                    .generic(), drops, false);
            var loaded = current(helper, chunk);
            helper.assertTrue(loaded != null && loaded != initial && item.isRemoved(),
                    "Death did not reload cemetery and collect loot: " + scenario);
            verify(helper, plot, owner.getStringUUID(), scenario);
            afterUnload(helper, loaded, () -> {
                try {
                    verify(helper, plot, owner.getStringUUID(), scenario);
                    helper.assertTrue(current(helper, chunk) != loaded, "Grave chunk was retained: " + scenario);
                } finally {
                    world.removeBlock(plot, false);
                    world.removeBlock(center, false);
                    world.removeBlock(plot.below(), false);
                    world.setData(type, saved);
                }
                if (!pet) {
                    run(helper, shared, true);
                } else if (!shared) {
                    run(helper, true, false);
                } else {
                    helper.succeed();
                }
            });
        });
    }

    private static void verify(GameTestHelper helper, BlockPos plot, String owner, String scenario) {
        helper.assertTrue(helper.getLevel()
                .getBlockEntity(plot) instanceof GraveStoneBlockEntity grave &&
                owner.equals(grave.getOwner()) &&
                grave.getInventory()
                        .countItem(Items.DIAMOND) == 1, "Missing grave, owner or loot: " + scenario);
    }

    private static LevelChunk current(GameTestHelper helper, ChunkPos chunk) {
        return helper.getLevel()
                .getChunkSource()
                .getChunkNow(chunk.x(), chunk.z());
    }

    private static boolean unloaded(GameTestHelper helper, ChunkPos chunk) {
        return current(helper, chunk) == null && !helper.getLevel()
                .getChunkSource()
                .hasChunk(chunk.x(), chunk.z());
    }

    private static void afterUnload(GameTestHelper helper, LevelChunk previous, Runnable action) {
        helper.runAfterDelay(POLL_TICKS, () -> {
            // A chunk can disappear from the visible cache while it is still pending unload.
            // Wait for ServerLevel.unload to detach the memorial and grave block entities.
            if (previous.getBlockEntities().isEmpty() && unloaded(helper, previous.getPos())) {
                action.run();
            } else {
                afterUnload(helper, previous, action);
            }
        });
    }
}
