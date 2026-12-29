package nightkosh.gravestone_extended.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import nightkosh.gravestone.api.GraveStoneAPI;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.api.grave_position.IGravePositionHandler;
import nightkosh.gravestone_extended.block.memorial.EMemorialType;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEItems;

import java.util.ArrayList;
import java.util.HashMap;

import static nightkosh.gravestone.helper.GraveGenerationHelper.canGenerateGraveAtCoordinates;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CemeteryHelper {

    private static final String SERVER = "server";
    private static final int SPACING = 2;
    private static final int MAX_SLOPE = 2;

    public static boolean isPet(Memorial memorial) {
        return memorial.type == EMemorialType.DOG ||
                memorial.type == EMemorialType.CAT;
    }

    public static void bind(ServerLevel level, BlockPos pos, boolean pets, String owner) {
        var type = pets ?
                GSEAttachments.PET_CEMETERIES :
                GSEAttachments.PLAYER_CEMETERIES;
        var key = owner == null ?
                SERVER :
                owner;
        // Keep the existing per-level save format, with one active binding per owner and category.
        for (var world : level.getServer().getAllLevels()) {
            var current = world.getData(type);
            if (world == level || current.containsKey(key)) {
                var bindings = new HashMap<>(current);
                if (world == level) {
                    bindings.put(key, pos.immutable());
                } else {
                    bindings.remove(key);
                }
                world.setData(type, bindings);
            }
        }
    }

    private record Cemetery(ServerLevel level, BlockPos center, Direction facing) {
    }

    public static void addGravePositionHandlers() {
        var api = GraveStoneAPI.graveGenerationAtDeath;
        // Number of rows on each side of the memorial, personal plots first.
        api.addGravePositionHandler(new Handler(false, false, 4));
        api.addGravePositionHandler(new Handler(true, false, 3));
        api.addGravePositionHandler(new Handler(false, true, 10));
        api.addGravePositionHandler(new Handler(true, true, 5));
    }

    private record Handler(boolean pets, boolean shared, int rows) implements IGravePositionHandler {

        private String owner(Entity entity) {
            if (!pets && entity instanceof Player player) {
                return shared ?
                        SERVER :
                        player.getStringUUID();
            }
            if (pets && entity instanceof TamableAnimal animal && animal.isTame() && animal.getOwnerReference() != null) {
                return shared ?
                        SERVER :
                        animal.getOwnerReference().getUUID().toString();
            }
            if (pets && entity instanceof AbstractHorse horse && horse.isTamed() && horse.getOwnerReference() != null) {
                return shared ?
                        SERVER :
                        horse.getOwnerReference().getUUID().toString();
            }
            return null;
        }

        private Cemetery memorial(Level origin, Entity entity) {
            var key = owner(entity);
            if (key != null && origin instanceof ServerLevel serverLevel) {
                var type = pets ?
                        GSEAttachments.PET_CEMETERIES :
                        GSEAttachments.PLAYER_CEMETERIES;
                for (var world : serverLevel.getServer().getAllLevels()) {
                    var center = world.getData(type).get(key);
                    if (center != null) {
                        var state = world.getBlockState(center);
                        if (state.getBlock() instanceof Memorial block && isPet(block) == pets) {
                            return new Cemetery(world, center, state.getValue(HorizontalDirectionalBlock.FACING));
                        }
                    }
                }
            }
            return null;
        }

        @Override
        public boolean condition(Level level, Entity entity, BlockPos pos, DamageSource source) {
            return memorial(level, entity) != null;
        }

        @Override
        public Level getLevel(Level level, Entity entity, BlockPos pos, DamageSource source) {
            var cemetery = memorial(level, entity);
            return cemetery == null ?
                    null :
                    cemetery.level();
        }

        @Override
        public Direction graveFacing(Level level, Entity entity, BlockPos pos, DamageSource source) {
            var cemetery = memorial(level, entity);
            return cemetery == null ?
                    null :
                    cemetery.facing();
        }

        @Override
        public BlockPos gravePosition(Level origin, Entity entity, BlockPos pos, DamageSource source) {
            var cemetery = memorial(origin, entity);
            if (cemetery == null) {
                return null;
            }
            var level = cemetery.level();
            var center = cemetery.center();
            var places = new ArrayList<BlockPos>();
            int radius = rows * SPACING - 1;
            for (int x = -radius; x <= radius; x += SPACING) {
                for (int z = -radius; z <= radius; z += SPACING) {
                    if (Math.abs(x) == 1 && Math.abs(z) == 1) {
                        continue;
                    }
                    var plot = center.offset(x, 0, z);
                    for (int y = MAX_SLOPE; y >= -MAX_SLOPE; y--) {
                        var target = plot.above(y);
                        if (level.getBlockState(target).getBlock() instanceof BlockGraveStone) {
                            break;
                        }
                        if (level.getWorldBorder().isWithinBounds(target) &&
                                level.isInWorldBounds(target) &&
                                level.getFluidState(target).isEmpty() &&
                                level.isEmptyBlock(target.above()) &&
                                level.getBlockEntity(target.below()) == null &&
                                canGenerateGraveAtCoordinates(level, target)) {
                            places.add(target);
                            break;
                        }
                    }
                }
            }
            return places.isEmpty() ?
                    null :
                    places.get(level.getRandom().nextInt(places.size()));
        }
    }

}
