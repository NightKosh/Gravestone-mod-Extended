package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import nightkosh.gravestone.helper.api.APIGraveGeneration;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEItems;
import nightkosh.gravestone_extended.item.CemeteryKey;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import nightkosh.gravestone.helper.GraveStoneHelper;
import nightkosh.gravestone.helper.GraveGenerationHelper;
import nightkosh.gravestone.block.BlockGraveStone;
import java.util.ArrayList;
import nightkosh.gravestone.packet.ChiselMessageToServer;
import nightkosh.gravestone_extended.block.memorial.EMemorialType;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;

/**
 * Gravestone mod - Extended
 * Checks that each model has exactly one inscription and cleans up all its parts.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class MemorialIntegrationTest {

    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(0, 2, 0));
        String text = "Первая строка\nВторая \"строка\"";
        for (var facing : Direction.Plane.HORIZONTAL) {
            for (var entry : GSEBlocks.MEMORIALS) {
                var block = entry.get();

                var state = block.defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, facing);
                level.setBlockAndUpdate(pos, state);
                block.setPlacedBy(level, pos, state, null, new ItemStack(block));
                var memorial = (MemorialBlockEntity) level.getBlockEntity(pos);
                new ChiselMessageToServer(pos.getX(), pos.getY(), pos.getZ(), text).applyTo(memorial);
                memorial.setAge(42);

                if (block.type == EMemorialType.OBELISK) {
                    var side = pos.relative(facing);
                    var shaft = pos.above();
                    var step = level.getBlockState(side)
                            .getShape(level, side);
                    helper.assertTrue(Math.abs(step.max(Direction.Axis.Y) - 2.0 / 3) < 0.00001,
                            "Incorrect obelisk step height");
                    var column = level.getBlockState(shaft)
                            .getShape(level, shaft);
                    helper.assertTrue(column.bounds().getXsize() == 1, "Obelisk shaft too narrow");
                }

                for (var part : block.type.parts) {
                    var target = pos.offset(part.offset(facing));
                    helper.assertTrue(level.getBlockState(target).is(GSEBlocks.MEMORIAL_PART.get()), "Missing " + part);
                    helper.assertTrue(level.getBlockEntity(target) == null, "Unexpected part entity");
                    if (block.type == EMemorialType.CELTIC_CROSS) {
                        var shape = level.getBlockState(target)
                                .getShape(level, target);
                        helper.assertTrue(!shape.isEmpty(), "Missing cross collision for " + part);
                    }
                }
                var last = block.type.parts.getLast();
                level.destroyBlock(pos.offset(last.offset(facing)), true);
                helper.assertTrue(level.isEmptyBlock(pos), "Base left after breaking " + last);
                for (var part : block.type.parts) {
                    helper.assertTrue(level.isEmptyBlock(pos.offset(part.offset(facing))), "Orphan " + part);
                }
                var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1),
                        item -> item.getItem().is(block.asItem()));
                helper.assertTrue(drops.size() == 1, "Expected exactly one drop from " + block);
                var drop = drops.getFirst();
                var stack = drop.getItem();
                drop.discard();
                level.setBlockAndUpdate(pos, state);
                block.setPlacedBy(level, pos, state, null, stack);
                var restored = (MemorialBlockEntity) level.getBlockEntity(pos);
                helper.assertTrue(restored.getAge() == 42, "Age lost");
                var inscription = GraveStoneHelper.readInscription(restored.getDeathMessageJson(), level.registryAccess());
                helper.assertTrue(text.equals(inscription.getString()), "Multiline inscription lost");
                level.removeBlock(pos, false);
            }
        }
        // Isolate the cemetery above terrain so only one plot has support.
        checkKey(helper, pos.above(16));
        CemeteryTransferTest.check(helper, pos);
        helper.succeed();
    }

    private static void checkKey(GameTestHelper helper, BlockPos center) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var key = (CemeteryKey) GSEItems.CEMETERY_KEY.get();
        var stack = new ItemStack(key);
        var plot = center.offset(3, 0, 1);
        var ground = plot.below();
        var previous = level.getBlockState(ground);
        var original = level.getData(GSEAttachments.PLAYER_CEMETERIES);
        var pets = level.getData(GSEAttachments.PET_CEMETERIES);
        try {
            level.setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
            for (var entry : GSEBlocks.MEMORIALS) {
                var block = entry.get();
                if (block.type == EMemorialType.DOG || block.type == EMemorialType.OBELISK) {
                    level.setBlockAndUpdate(center, block.defaultBlockState());
                    key.bind(stack, level, center, player);
                }
            }
            helper.assertTrue(center.equals(level.getData(GSEAttachments.PET_CEMETERIES)
                    .get(player.getStringUUID())), "Pet binding missing");
            var monument = GSEBlocks.MEMORIALS.stream()
                    .map(entry -> entry.get())
                    .filter(block -> block.type == EMemorialType.OBELISK)
                    .findFirst()
                    .orElseThrow();
            level.setBlockAndUpdate(center, monument.defaultBlockState());
            var source = level.damageSources()
                    .generic();
            var handler = APIGraveGeneration.GRAVE_POSITION_HANDLERS.stream()
                    .filter(candidate -> candidate.condition(level, player, center, source))
                    .findFirst()
                    .orElseThrow();
            var target = handler.gravePosition(level, player, center, source);
            helper.assertTrue(plot.equals(target), "Wrong grave plot");
            var items = new ArrayList<ItemStack>();
            items.add(new ItemStack(Blocks.STONE));
            helper.assertTrue(GraveGenerationHelper.createGrave(player, source, items,
                    GraveGenerationHelper.EnumGraveTypeByEntity.PLAYER_GRAVES, level.getGameTime()),
                    "Graves failed to place the grave");
            helper.assertTrue(level.getBlockState(plot)
                    .getBlock() instanceof BlockGraveStone, "Grave missing from the cemetery");
            helper.assertTrue(handler.gravePosition(level, player, center, source) == null, "Occupied plot reused");
            for (var dimension : java.util.List.of(Level.NETHER, Level.END)) {
                level.removeBlock(plot, false);
                var origin = level.getServer()
                        .getLevel(dimension);
                var visitor = FakePlayerFactory.get(origin, player.getGameProfile());
                helper.assertTrue(visitor.level() == origin, "Wrong death dimension");
                var before = origin.getBlockState(plot);
                var drops = new ArrayList<ItemStack>();
                drops.add(new ItemStack(Items.DIAMOND));
                helper.assertTrue(GraveGenerationHelper.createGrave(visitor, origin.damageSources()
                                .generic(), drops, GraveGenerationHelper.EnumGraveTypeByEntity.PLAYER_GRAVES,
                        origin.getGameTime()), "Failed to create grave from " + dimension);
                helper.assertTrue(level.getBlockEntity(plot) instanceof GraveStoneBlockEntity grave &&
                        grave.getInventory()
                                .countItem(Items.DIAMOND) == 1, "Missing cemetery loot from " + dimension);
                helper.assertTrue(origin.getBlockState(plot).equals(before), "Changed death dimension");
            }
            level.removeBlock(center, false);
            helper.assertTrue(!handler.condition(level, player, center, source), "Missing memorial still active");
            for (var dimension : java.util.List.of(Level.NETHER, Level.END)) {
                var destination = level.getServer()
                        .getLevel(dimension);
                var visitor = FakePlayerFactory.get(destination, player.getGameProfile());
                var saved = destination.getData(GSEAttachments.PLAYER_CEMETERIES);
                // Keep the only supported plot above the Nether roof or End islands.
                var remote = new BlockPos(center.getX(), destination.getMaxY() - 8, center.getZ());
                var remotePlot = remote.offset(3, 0, 1);
                var support = remotePlot.below();
                var before = level.getBlockState(remotePlot);
                helper.assertTrue(destination.isEmptyBlock(remote) && destination.isEmptyBlock(remotePlot) &&
                        destination.isEmptyBlock(support), "Remote cemetery site occupied");
                try {
                    destination.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
                    destination.setBlockAndUpdate(remote, monument.defaultBlockState());
                    key.bind(stack, destination, remote, visitor);
                    helper.assertTrue(handler.getLevel(level, player, center, source) == destination,
                            "Incorrect cemetery dimension " + dimension);
                    var drops = new ArrayList<ItemStack>();
                    drops.add(new ItemStack(Items.DIAMOND));
                    helper.assertTrue(GraveGenerationHelper.createGrave(player, source, drops,
                            GraveGenerationHelper.EnumGraveTypeByEntity.PLAYER_GRAVES, level.getGameTime()),
                            "Failed to create grave in " + dimension);
                    helper.assertTrue(destination.getBlockEntity(remotePlot) instanceof GraveStoneBlockEntity grave &&
                            grave.getInventory()
                                    .countItem(Items.DIAMOND) == 1, "Missing cemetery loot in " + dimension);
                    helper.assertTrue(level.getBlockState(remotePlot)
                            .equals(before), "Overworld block changed during transfer to " + dimension);
                } finally {
                    destination.removeBlock(remotePlot, false);
                    destination.removeBlock(remote, false);
                    destination.removeBlock(support, false);
                    destination.setData(GSEAttachments.PLAYER_CEMETERIES, saved);
                }
            }
        } finally {
            level.removeBlock(plot, false);
            level.removeBlock(center, false);
            level.setData(GSEAttachments.PLAYER_CEMETERIES, original);
            level.setData(GSEAttachments.PET_CEMETERIES, pets);
            level.setBlockAndUpdate(ground, previous);
        }
    }
}
