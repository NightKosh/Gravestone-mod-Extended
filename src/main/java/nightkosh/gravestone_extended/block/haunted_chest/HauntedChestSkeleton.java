package nightkosh.gravestone_extended.block.haunted_chest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Monster;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class HauntedChestSkeleton extends ABlockHauntedChest {

    public HauntedChestSkeleton() {
        super(GSEBlocks.CHEST_WITH_SKELETON_RK);
    }

    @Override
    public void spawnMobs(ServerLevel level, BlockPos pos) {
        var type = BuiltInRegistries.ENTITY_TYPE.get(WitheredLandsCompatibility.SKELETON);
        if (type.isPresent() && type.get().value() != null) {
            var skeleton = (Monster) type.get().value().create(level, EntitySpawnReason.EVENT);
            skeleton.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(skeleton.blockPosition()),
                    EntitySpawnReason.TRIGGERED, null);
            level.addFreshEntity(skeleton);
        }
    }

}
