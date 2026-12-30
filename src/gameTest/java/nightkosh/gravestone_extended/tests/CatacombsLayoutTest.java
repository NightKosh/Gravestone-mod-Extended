package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsLevel;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;

import java.util.ArrayList;
import java.util.HashSet;

final class CatacombsLayoutTest {
    static void check(GameTestHelper helper) {
        var exit = new BlockPos(-17, 220, 32);
        var seeds = RandomSource.create(0);
        var totals = new int[4];
        var corridors = new int[4];
        record Placed(int level, BoundingBox bounds) {
        }
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (int sample = 0; sample < 32; sample++) {
                long seed = seeds.nextLong();
                var rooms = CatacombsLevel.plan(exit, direction, seed);
                helper.assertTrue(!rooms.isEmpty(), "Layout failed " + direction + seed);
                helper.assertTrue(rooms.equals(CatacombsLevel.plan(exit, direction, seed)), "Unstable layout");
                var occupied = new ArrayList<Placed>();
                int sharedWalls = 0;
                var connections = new HashSet<BlockPos>();
                var dispensers = new HashSet<BlockPos>();
                var landings = new HashSet<BlockPos>();
                int[] counts = new int[4];
                int halls = 0;
                for (var room : rooms) {
                    var box = room.bounds();
                    for (var other : occupied) {
                        var previous = other.bounds();
                        if (previous.intersects(box)) {
                            boolean wall = previous.maxX() == box.minX() || previous.minX() == box.maxX()
                                    || previous.maxZ() == box.minZ() || previous.minZ() == box.maxZ();
                            if (!wall || other.level() != room.level()) {
                                helper.fail("Overlap at " + room + " with " + other);
                            }
                            sharedWalls++;
                        }
                    }
                    for (var dispenser : dispensers) {
                        if (box.isInside(dispenser)) {
                            helper.fail("Dispenser overwritten by " + room);
                        }
                    }
                    if (room.type() == ERoomType.TRAP_CORRIDOR) {
                        var center = room.entrance()
                                .relative(room.forward(), 2)
                                .above(2);
                        var across = room.forward()
                                .getClockWise();
                        int radius = ERoomType.TRAP_CORRIDOR.width / 2;
                        dispensers.add(center.relative(across, radius));
                        dispensers.add(center.relative(across, -radius));
                    }
                    occupied.add(new Placed(room.level(), box));
                    helper.assertTrue(room.entrance().getY() == 219 - (room.level() - 1) * 12, "Wrong elevation");
                    if (room.type() != ERoomType.PORTAL) {
                        helper.assertTrue(connections.contains(room.entrance()), "Disconnected room " + room);
                    }
                    landings.remove(room.entrance());
                    for (var passage : room.exits()) {
                        connections.add(passage.start());
                        if (room.type() == ERoomType.STAIRS) {
                            landings.add(passage.start());
                        }
                    }
                    if (room.type() == ERoomType.WITHER_HALL) {
                        halls++;
                        helper.assertTrue(room.level() == 4, "Wrong final level");
                    } else if (room.type() != ERoomType.PORTAL && room.type() != ERoomType.STAIRS) {
                        counts[room.level() - 1]++;
                        totals[room.level() - 1]++;
                        if (room.type() == ERoomType.CORRIDOR) {
                            corridors[room.level() - 1]++;
                        }
                    }
                }
                helper.assertTrue(sharedWalls > 0, "Missing shared walls");
                helper.assertTrue(halls == 1 && landings.isEmpty(), "Missing end or blocked stair");
                helper.assertTrue(counts[0] >= 30 && counts[1] >= 60 && counts[2] >= 90 && counts[3] >= 160,
                        "Incomplete floor");
            }
        }
        // Compare the aggregate over all directions with the legacy layout sample.
        double[] legacyShares = {0.72, 0.75, 0.77, 0.77};
        double tolerance = 0.04;
        for (int i = 0; i < totals.length; i++) {
            double ratio = (double) corridors[i] / totals[i];
            helper.assertTrue(Math.abs(ratio - legacyShares[i]) < tolerance,
                    "Unexpected ordinary corridor share on level " + (i + 1) + " = " + ratio);
        }
        helper.succeed();
    }
}
