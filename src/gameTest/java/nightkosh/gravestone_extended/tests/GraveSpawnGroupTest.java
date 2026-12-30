package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;

import java.util.Set;

final class GraveSpawnGroupTest {
    static void check(GameTestHelper helper, ServerLevel level, Room room) {
        var center = room.entrance()
                .relative(room.forward(), room.type().length / 2);
        var across = room.forward()
                .getClockWise();
        var firstPos = center.relative(across, 2)
                .above();
        var secondPos = center.relative(across, -2)
                .above();
        var first = reload(level, firstPos, 2);
        var second = reload(level, secondPos, 20);
        var area = new AABB(center).inflate(4);
        int chance = GSEConfigs.GROUPED_GRAVE_SPAWN_CHANCE.get();
        var groups = level.getData(GSEAttachments.GRAVE_SPAWN_MANAGER.get());
        var player = helper.makeMockServerPlayerInLevel();
        try {
            helper.assertTrue(tick(level, first) == 2, "Clock advanced without a nearby player");
            groups.endTick();
            GSEConfigs.GROUPED_GRAVE_SPAWN_CHANCE.set(100);
            player.teleportTo(level, center.getX() + 0.5, center.getY() + 1, center.getZ() - 0.5,
                    Set.of(), 0, 0, true);
            helper.assertTrue(center.equals(first.getExistingDataOrNull(GSEAttachments.GRAVE_GROUP_CENTER.get())),
                    "Group lost on reload");
            helper.assertTrue(tick(level, first) == 1 && tick(level, second) == 1,
                    "Expected one countdown per room");
            groups.endTick();
            helper.assertTrue(tick(level, second) == 0, "Clock stopped after first grave unloaded");
            groups.endTick();
            int reset = tick(level, first);
            helper.assertTrue(reset >= 500 && tick(level, second) == reset, "Wave did not reset together");
            helper.assertTrue(level.getEntitiesOfClass(Mob.class, area)
                    .size() == 2, "Both graves should spawn in one wave");
            groups.endTick();
            groups.endTick();
            var fresh = reload(level, first.getBlockPos(), 10);
            helper.assertTrue(tick(level, fresh) == 9, "Inactive group retained stale timer");
            groups.endTick();
            groups.endTick();
            GSEConfigs.GROUPED_GRAVE_SPAWN_CHANCE.set(0);
            for (var mob : level.getEntitiesOfClass(Mob.class, area)) {
                mob.discard();
            }
            var disabled = reload(level, firstPos, 0);
            helper.assertTrue(tick(level, disabled) >= 500 && level.getEntitiesOfClass(Mob.class, area)
                    .isEmpty(), "Zero chance should skip spawning and still reset the clock");
        } finally {
            GSEConfigs.GROUPED_GRAVE_SPAWN_CHANCE.set(chance);
            for (var mob : level.getEntitiesOfClass(Mob.class, area)) {
                mob.discard();
            }
            level.getServer()
                    .getPlayerList()
                    .remove(player);
        }
    }

    private static GraveStoneBlockEntity reload(ServerLevel level, BlockPos pos, int delay) {
        var tag = level.getBlockEntity(pos)
                .saveWithFullMetadata(level.registryAccess());
        tag.putShort("Delay", (short) delay);
        return (GraveStoneBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess());
    }

    private static int tick(ServerLevel level, GraveStoneBlockEntity grave) {
        grave.getSpawner()
                .serverTick(level, grave.getBlockPos());
        return grave.saveWithoutMetadata(level.registryAccess())
                .getIntOr("Delay", -1);
    }
}
