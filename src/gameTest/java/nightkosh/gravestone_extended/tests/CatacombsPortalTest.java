package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground;
import nightkosh.gravestone_extended.structures.catacombs.dimension.CatacombsPortal;

import java.util.List;

final class CatacombsPortalTest {
    static void check(GameTestHelper helper) {
        var world = helper.getLevel();
        var server = world.getServer();
        var caves = server.getLevel(GSEDimensions.CATACOMBS);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            var origin = helper.absolutePos(BlockPos.ZERO)
                    .west(512)
                    .atY(80);
            // A single creative portal needs neither a frame nor a matching portal or link.
            var standalone = origin.west(128);
            var destination = standalone.atY(GSEDimensions.CATACOMBS_EXIT_Y);
            var portalState = GSEBlocks.PORTAL_CATACOMBS.get()
                    .defaultBlockState();
            portalState = portalState.setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
            world.setBlockAndUpdate(standalone, portalState);
            travel(helper, player, standalone);
            helper.assertTrue(player.level() == caves && player.blockPosition()
                    .equals(destination), "Standalone portal did not reach the catacombs");
            helper.assertTrue(caves.getBlockState(destination)
                    .is(Blocks.BEDROCK), "Standalone travel changed the destination");
            helper.assertTrue(caves.getChunkAt(destination)
                    .getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get()) == null, "Created an unwanted link");
            caves.setBlockAndUpdate(destination, portalState);
            world.setBlockAndUpdate(standalone, Blocks.AIR.defaultBlockState());
            var manual = (NetherPortalBlock) portalState.getBlock();
            world.setBlockAndUpdate(destination.below(4), Blocks.STONE.defaultBlockState());
            world.setBlockAndUpdate(destination.above(4), Blocks.STONE.defaultBlockState());
            var fallback = manual.getPortalDestination(caves, player, destination);
            helper.assertTrue(fallback != null && BlockPos.containing(fallback.position()).equals(destination.below(3)),
                    "Missing portal should use the nearest floor");
            world.setBlockAndUpdate(destination.below(), Blocks.STONE.defaultBlockState());
            fallback = manual.getPortalDestination(caves, player, destination);
            helper.assertTrue(fallback != null && BlockPos.containing(fallback.position()).equals(destination),
                    "Missing portal should keep the original height when safe");
            world.setBlockAndUpdate(standalone, portalState);
            world.setBlockAndUpdate(standalone.below(), Blocks.STONE.defaultBlockState());
            var direct = manual.getPortalDestination(caves, player, destination);
            helper.assertTrue(direct != null && BlockPos.containing(direct.position()).equals(standalone),
                    "Manual portal with only its own floor was ignored");
            world.setBlockAndUpdate(standalone.north().below(), Blocks.STONE.defaultBlockState());
            travel(helper, player, destination);
            helper.assertTrue(player.level() == world && player.blockPosition()
                    .equals(standalone.north()), "Unlinked return missed the surface portal");

            for (var facing : Direction.Plane.HORIZONTAL) {
                var across = Direction.get(Direction.AxisDirection.POSITIVE, facing.getClockWise()
                        .getAxis());
                var corner = origin.relative(facing, 48);
                var state = GSEBlocks.PORTAL_CATACOMBS.get()
                        .defaultBlockState()
                        .setValue(NetherPortalBlock.AXIS, across.getAxis());
                for (int lane = 0; lane < 2; lane++) {
                    var base = corner.relative(across, lane);
                    world.setBlockAndUpdate(base.relative(facing.getOpposite())
                            .below(), Blocks.NETHER_BRICKS.defaultBlockState());
                    for (int y = 0; y < 4; y++) {
                        world.setBlockAndUpdate(base.above(y), state);
                        world.setBlockAndUpdate(base.above(y)
                                .relative(facing), Blocks.SEA_LANTERN.defaultBlockState());
                    }
                }
                var hallPortal = corner.atY(220);
                var bridge = hallPortal.relative(facing);
                var portal = (NetherPortalBlock) state.getBlock();
                helper.assertTrue(portal.getPortalDestination(world, player, corner) != null,
                        "Unlinked portal refused travel");
                helper.assertTrue(caves.getBlockState(hallPortal)
                        .is(Blocks.BEDROCK), "Portal contact carved a room");
                helper.assertTrue(caves.getChunkAt(hallPortal)
                        .getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get()) == null, "Portal contact wrote a link");
                // Isolate travel from the separate full-maze /place test.
                helper.assertTrue(CatacombsPortal.create(caves, hallPortal, facing), "Portal fixture");
                caves.getChunkAt(hallPortal)
                        .setData(GSEAttachments.RETURN_PORTALS.get(), List.of(corner));
                helper.assertTrue(caves.getBlockState(hallPortal)
                        .is(GSEBlocks.PORTAL_CATACOMBS.get()), "Missing hall before first visit");
                travel(helper, player, corner.relative(across)
                        .above());
                helper.assertTrue(player.level() == caves && player.blockPosition()
                        .equals(bridge), "Wrong destination " + facing);
                helper.assertTrue(caves.getBlockState(bridge.below())
                        .is(Blocks.NETHER_BRICKS), "Missing bridge");
                var marker = bridge.relative(facing, 4)
                        .below();
                caves.setBlockAndUpdate(marker, Blocks.GOLD_BLOCK.defaultBlockState());
                // A stale link can be above, below or inside the portal.
                int hint = switch (facing) {
                    case NORTH -> world.getMaxY();
                    case SOUTH -> world.getMinY();
                    case EAST -> corner.getY() + 2;
                    default -> corner.getY();
                };
                caves.getChunkAt(hallPortal).setData(GSEAttachments.RETURN_PORTALS.get(), List.of(corner.atY(hint)));
                travel(helper, player, hallPortal.relative(across, 2)
                        .above(2));
                helper.assertTrue(player.level() == world && player.blockPosition()
                        .equals(corner.relative(facing.getOpposite())), "Wrong return " + facing);
                for (int lane = 0; lane < 3; lane++) {
                    caves.setBlockAndUpdate(bridge.relative(across, lane), Blocks.STONE.defaultBlockState());
                }
                helper.assertTrue(portal.getPortalDestination(world, player, corner) == null,
                        "Blocked portal must not teleport");
                for (int lane = 0; lane < 3; lane++) {
                    caves.setBlockAndUpdate(bridge.relative(across, lane), Blocks.AIR.defaultBlockState());
                }
                travel(helper, player, corner);
                helper.assertTrue(caves.getBlockState(marker)
                        .is(Blocks.GOLD_BLOCK), "Hall was regenerated");
                travel(helper, player, hallPortal);
                caves.setBlockAndUpdate(hallPortal, Blocks.BEDROCK.defaultBlockState());
                travel(helper, player, corner);
                helper.assertTrue(player.level() == caves && player.blockPosition()
                        .equals(hallPortal), "Missing exit prevented travel");
                travel(helper, player, hallPortal.above());
                CatacombsUnderground.build(world, corner, facing);
                helper.assertTrue(caves.getBlockState(hallPortal)
                        .is(Blocks.BEDROCK), "Damaged portal was rebuilt");
            }
            // Simulate a saved link from before the exit height changed.
            var oldPortal = origin.atY(151);
            world.setBlockAndUpdate(origin, GSEBlocks.PORTAL_CATACOMBS.get()
                    .defaultBlockState()
                    .setValue(NetherPortalBlock.AXIS, Direction.Axis.X));
            world.setBlockAndUpdate(origin.north()
                    .below(), Blocks.NETHER_BRICKS.defaultBlockState());
            helper.assertTrue(CatacombsPortal.create(caves, oldPortal, Direction.SOUTH), "Legacy hall");
            caves.getChunkAt(oldPortal)
                    .setData(GSEAttachments.RETURN_PORTALS.get(), List.of(origin));
            travel(helper, player, origin);
            helper.assertTrue(player.blockPosition()
                    .equals(oldPortal.south()), "Legacy exit moved");
            travel(helper, player, oldPortal);
            helper.assertTrue(player.blockPosition()
                    .equals(origin.north()), "Legacy return failed");
        } finally {
            server.getPlayerList()
                    .remove(player);
        }
        helper.succeed();
    }

    private static void travel(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        var level = player.level();
        player.setPortalCooldown(0);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        level.getBlockState(pos)
                .entityInside(level, pos, player, InsideBlockEffectApplier.NOOP, true);
        var process = player.portalProcess;
        helper.assertTrue(process != null && process.processPortalTeleportation(level, player, true),
                "Portal contact failed at " + pos);
        var transition = process.getPortalDestination(level, player);
        helper.assertTrue(transition != null, "Missing destination at " + pos);
        player.teleportToPortalDestination(level, transition);
        helper.assertTrue(player.level() == transition.newLevel(), "Travel failed at " + pos);
    }
}
