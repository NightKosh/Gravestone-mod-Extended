package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.block.memorial.EMemorialType;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEItems;
import nightkosh.gravestone_extended.item.CemeteryKey;

import java.util.ArrayList;
import java.util.List;

/**
 * Gravestone mod - Extended
 * Checks personal and server cemetery selection across dimensions.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CemeteryTransferTest {
    // Separate the two plots beyond the server cemetery's search radius.
    private static final int SEPARATION = 32;

    static void check(GameTestHelper helper, BlockPos pos) {
        var overworld = helper.getLevel();
        var server = overworld.getServer();
        var worlds = List.of(overworld, server.getLevel(Level.NETHER), server.getLevel(Level.END));
        for (var origin : worlds) {
            for (var destination : worlds) {
                if (origin != destination) {
                    // Above terrain, within the build limits of both worlds.
                    int ceiling = Math.min(origin.getMaxY(), destination.getMaxY());
                    var center = new BlockPos(pos.getX(), ceiling - 8, pos.getZ());
                    checkRoute(helper, origin, destination, center);
                }
            }
        }
    }

    private static void checkRoute(GameTestHelper helper, ServerLevel origin, ServerLevel destination, BlockPos center) {
        var profile = helper.makeMockPlayer(GameType.SURVIVAL)
                .getGameProfile();
        var owner = new FakePlayer(origin, profile);
        var visitor = new FakePlayer(destination, profile);
        var admin = new FakePlayer(destination, helper.makeMockPlayer(GameType.CREATIVE)
                .getGameProfile()) {
            @Override
            public PermissionSet permissions() {
                return PermissionSet.ALL_PERMISSIONS;
            }
        };
        var players = destination.getData(GSEAttachments.PLAYER_CEMETERIES);
        var pets = destination.getData(GSEAttachments.PET_CEMETERIES);
        var personal = center.east(SEPARATION);
        var serverKey = new ItemStack(GSEItems.CEMETERY_KEY_SERVER.get());
        var personalKey = new ItemStack(GSEItems.CEMETERY_KEY.get());
        var sites = List.of(center, personal);
        for (var site : sites) {
            helper.assertTrue(destination.isEmptyBlock(site) && destination.isEmptyBlock(plot(site)) &&
                    destination.isEmptyBlock(plot(site).below()), "Test cemetery occupied");
        }
        try {
            for (var site : sites) {
                destination.setBlockAndUpdate(plot(site).below(), Blocks.STONE.defaultBlockState());
            }
            bind(helper, destination, center, EMemorialType.OBELISK, admin, serverKey);
            verify(helper, owner, owner, destination, plot(center));
            bind(helper, destination, personal, EMemorialType.OBELISK, visitor, personalKey);
            verify(helper, owner, owner, destination, plot(personal));
            bind(helper, destination, center, EMemorialType.DOG, admin, serverKey);
            checkPets(helper, origin, destination, owner, plot(center));
            // Leave the server plot free so that using it instead of the personal one fails the test.
            bind(helper, destination, personal, EMemorialType.CAT, visitor, personalKey);
            checkPets(helper, origin, destination, owner, plot(personal));
        } finally {
            for (var site : sites) {
                destination.removeBlock(plot(site), false);
                destination.removeBlock(plot(site).below(), false);
                destination.removeBlock(site, false);
            }
            destination.setData(GSEAttachments.PLAYER_CEMETERIES, players);
            destination.setData(GSEAttachments.PET_CEMETERIES, pets);
        }
    }

    static BlockPos plot(BlockPos center) {
        return center.offset(3, 0, 1);
    }

    static void bind(GameTestHelper helper, ServerLevel level, BlockPos center,
                             EMemorialType type, Player player, ItemStack stack) {
        var block = GSEBlocks.MEMORIALS.stream()
                .map(entry -> entry.get())
                .filter(candidate -> candidate.type == type)
                .findFirst()
                .orElseThrow();
        level.setBlockAndUpdate(center, block.defaultBlockState());
        var key = (CemeteryKey) stack.getItem();
        helper.assertTrue(key.bind(stack, level, center, player)
                .consumesAction(), "Failed to bind " + stack);
    }

    private static void checkPets(GameTestHelper helper, ServerLevel origin, ServerLevel destination,
                                  Player owner, BlockPos plot) {
        for (var type : List.of(EntityTypes.WOLF, EntityTypes.CAT, EntityTypes.HORSE)) {
            var pet = type.create(origin, EntitySpawnReason.COMMAND);
            if (pet instanceof TamableAnimal animal) {
                animal.tame(owner);
            } else if (pet instanceof AbstractHorse horse) {
                horse.tameWithName(owner);
            }
            verify(helper, pet, owner, destination, plot);
        }
    }

    private static void verify(GameTestHelper helper, LivingEntity entity, Player owner,
                               ServerLevel destination, BlockPos plot) {
        var origin = entity.level();
        var before = origin.getBlockState(plot);
        var route = entity.getType() + " from " + origin.dimension() + " to " + destination.dimension();
        var item = new ItemEntity(origin, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.DIAMOND));
        var drops = new ArrayList<ItemEntity>();
        drops.add(item);
        CommonHooks.onLivingDrops(entity, entity.damageSources()
                .generic(), drops, false);
        helper.assertTrue(destination.getBlockEntity(plot) instanceof GraveStoneBlockEntity grave &&
                owner.getStringUUID()
                        .equals(grave.getOwner()) &&
                grave.getInventory()
                        .countItem(Items.DIAMOND) == 1 && item.isRemoved(), "Failed transfer for " + route);
        helper.assertTrue(origin.getBlockState(plot)
                .equals(before), "Changed death dimension for " + route);
        destination.removeBlock(plot, false);
    }
}
