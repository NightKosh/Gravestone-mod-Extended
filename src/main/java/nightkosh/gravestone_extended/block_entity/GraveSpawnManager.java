package nightkosh.gravestone_extended.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.helper.TimeHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * Gravestone mod - Extended
 *
 * One clock per active catacombs room or graveyard plot in a server level.
 * No references to graves or chunks survive unloading.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveSpawnManager {
    private final Map<BlockPos, Group> groups = new HashMap<>();

    static final class Group {
        private boolean visited;
        private boolean ready;
        private int remaining;

        boolean ready() {
            return ready;
        }

        int remaining() {
            return remaining;
        }
    }

    Group tick(ServerLevel level, BlockPos center, int savedDelay) {
        var group = groups.get(center);
        if (group == null) {
            group = new Group();
            group.remaining = savedDelay;
            groups.put(center, group);
        }
        if (!group.visited) {
            group.visited = true;
            group.ready = false;
            if (active(level, center)) {
                if (group.remaining > 0) {
                    group.remaining--;
                } else {
                    group.ready = true;
                    group.remaining = level.getRandom()
                            .nextInt(GraveStoneSpawn.MIN_DELAY, GSEConfigs.GRAVE_MAX_SPAWN_DELAY.get());
                }
            }
        }
        return group;
    }

    private static boolean active(ServerLevel level, BlockPos center) {
        return GSEConfigs.SPAWN_MOBS_BY_GRAVES.get() && level.isSpawnerBlockEnabled()
                && level.getDifficulty() != Difficulty.PEACEFUL
                && (level.dimension() == GSEDimensions.CATACOMBS || TimeHelper.isGraveSpawnTime(level))
                && level.hasNearbyAlivePlayer(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5,
                        GraveStoneSpawn.PLAYER_RANGE);
    }

    public void endTick() {
        var iterator = groups.values()
                .iterator();
        while (iterator.hasNext()) {
            var group = iterator.next();
            if (group.visited) {
                group.visited = false;
            } else {
                iterator.remove();
            }
        }
    }
}
