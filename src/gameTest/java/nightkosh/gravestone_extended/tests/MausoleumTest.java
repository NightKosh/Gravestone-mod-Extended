package nightkosh.gravestone_extended.tests;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground.Construction;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.structures.catacombs.surface.Mausoleum;
import nightkosh.gravestone_extended.structures.catacombs.surface.MausoleumEntrance;

final class MausoleumTest {
    private static final int SIZE = 14;

    static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var target = helper.absolutePos(BlockPos.ZERO)
                .east(256);
        var chunk = ChunkPos.containing(target);
        int y = level.getMaxY() - 12;
        // This seed produces all four staircase lengths in succession.
        var lengths = RandomSource.create(2);
        int[] drops = {18, 15, 21, 12};
        int index = 0;
        for (var direction : Direction.Plane.HORIZONTAL) {
            var origin = new BlockPos(chunk.getMinBlockX() + 1, y, chunk.getMinBlockZ() + 1);
            var entrance = origin.relative(direction.getOpposite(), SIZE);
            for (var corner : new BlockPos[]{origin, entrance}) {
                for (var pos : BlockPos.betweenClosed(corner.below(), corner.offset(13, -1, 13))) {
                    level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                }
            }
            var mausoleum = new Mausoleum(origin.getX(), y, origin.getZ(), direction);
            place(helper, mausoleum);
            place(helper, new MausoleumEntrance(entrance.getX(), y, entrance.getZ(), direction));
            var center = origin.offset(6, 0, 6);
            int distance = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE
                    ? 4
                    : 5;
            var door = center.relative(direction.getOpposite(), distance);
            helper.assertTrue(level.getBlockState(door)
                    .is(GSEBlocks.NIGHT_STONE.get()), "Threshold " + direction);
            helper.assertTrue(level.isEmptyBlock(door.above()), "Doorway " + direction);
            helper.assertTrue(level.getBlockState(center.above(8))
                    .is(Blocks.NETHER_BRICK_SLAB), "Roof " + direction);
            var path = door.relative(direction.getOpposite(), 7);
            var across = direction.getAxis() == Direction.Axis.X
                    ? Direction.SOUTH
                    : Direction.EAST;
            helper.assertTrue(level.getBlockState(door.relative(across))
                    .is(GSEBlocks.NIGHT_STONE.get()), "Second threshold block " + direction);
            for (int offset : new int[]{-2, 3}) {
                var fire = path.relative(across, offset)
                        .above();
                helper.assertTrue(level.getBlockState(fire)
                        .is(Blocks.FIRE), "Brazier " + direction);
            }
            checkDescent(helper, mausoleum, door, direction, across, lengths, drops[index++]);
            // Leave room between the deepest hall and the next roof.
            y -= 44;
        }
        CatacombsSitesTest.check(helper);
        GraveYardTest.checkFeature(helper, target.east(320));
        checkCommand(helper, target.east(128));
    }

    private static void checkCommand(GameTestHelper helper, BlockPos target) {
        var level = helper.getLevel();
        var chunk = ChunkPos.containing(target);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.getChunk(chunk.x() + dx, chunk.z() + dz);
            }
        }
        int roofBase = level.getMaxY() - 12;
        var center = new BlockPos(chunk.getMinBlockX() + 40, roofBase, chunk.getMinBlockZ() + 8);
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(level),
                "place feature gravestone_extended:catacombs/mausoleum " + center.getX() + " " + roofBase + " " + center.getZ());
        helper.assertTrue(level.getBlockState(center.offset(-1, 8, -1)).is(Blocks.NETHER_BRICK_SLAB),
                "Missing standalone mausoleum roof");
        for (int x : new int[]{-3, 2}) {
            helper.assertTrue(level.getBlockState(center.offset(x, 1, -12)).is(Blocks.FIRE),
                    "Missing standalone entrance brazier");
        }
        var yard = GraveYardTest.prepare(level, chunk);
        var structure = level.registryAccess()
                .lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.parse("gravestone_extended:catacombs")));
        var source = level.getServer()
                .createCommandSourceStack(level);
        try {
            helper.assertTrue(PlaceCommand.placeStructure(source, structure, target) == 1, "Place catacombs");
        } catch (CommandSyntaxException e) {
            helper.fail(e.getMessage());
        }
        var caves = level.getServer()
                .getLevel(GSEDimensions.CATACOMBS);
        var jobs = caves.getData(GSEAttachments.CATACOMBS_QUEUE.get());
        helper.assertTrue(jobs.size() == 1, "Expected one queued complex");
        var job = jobs.getFirst();
        GraveYardTest.check(helper, yard, null);
        CatacombsUnderground.build(level, job.entrance(), job.rooms()
                .getFirst()
                .forward());
        helper.assertTrue(caves.getData(GSEAttachments.CATACOMBS_QUEUE.get())
                .size() == 1, "Duplicate construction");
        helper.assertTrue(caves.getChunkAt(job.entrance())
                .getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get()) == null, "Portal activated before completion");
        helper.runAfterDelay(2, () -> {
            var type = GSEAttachments.CATACOMBS_QUEUE.get();
            var active = caves.getData(type);
            var codec = Construction.CODEC.listOf();
            var saved = codec.encodeStart(NbtOps.INSTANCE, active)
                    .getOrThrow();
            var restored = codec.parse(NbtOps.INSTANCE, saved)
                    .getOrThrow();
            helper.assertTrue(restored.equals(active), "Construction changed on reload");
            caves.setData(type, restored);
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(caves.getData(GSEAttachments.CATACOMBS_QUEUE.get())
                    .isEmpty(), "Waiting for construction");
            verifyCommand(helper, chunk);
            verifyMaze(helper, caves, job);
        });
    }

    private static void verifyMaze(GameTestHelper helper, ServerLevel caves, Construction job) {
        var portal = job.rooms()
                .getFirst()
                .bounds();
        for (int i = 0; i < job.rooms().size(); i++) {
            var room = job.rooms().get(i);
            CatacombsDimensionTest.checkPortalOpenings(helper, caves, room);
            CatacombsDimensionTest.checkGraves(helper, caves, room);
            CatacombsDimensionTest.checkStatues(helper, caves, room);
            CatacombsDimensionTest.checkSpawners(helper, caves, room);
            CatacombsChestTest.check(helper, caves, room, job.rooms().subList(i + 1, job.rooms().size()));
            if (room.type() == ERoomType.CORRIDOR_TRAP) {
                CatacombsDimensionTest.checkDispensers(helper, caves, room, false);
            }
            if (room.type() != ERoomType.PORTAL) {
                var axis = room.forward()
                        .getClockWise();
                for (int lane = -1; lane <= 1; lane++) {
                    var doorway = room.entrance()
                            .relative(axis, lane);
                    int firstRow = portal.isInside(room.entrance())
                            ? 0
                            : -1;
                    for (int z = firstRow; z <= 0; z++) {
                        var floor = doorway.relative(room.forward(), z);
                        for (int y = 1; y <= 3; y++) {
                            if (room.type() == ERoomType.TREASURY && z == 0) {
                                var state = caves.getBlockState(floor.above(y));
                                helper.assertTrue(state.isSolidRender() && !state.is(Blocks.BEDROCK),
                                        "Missing breakable treasury wall at " + floor);
                            } else {
                                helper.assertTrue(caves.isEmptyBlock(floor.above(y)), "Blocked passage at " + floor);
                            }
                        }
                    }
                }
                if (room.type() == ERoomType.STAIRS) {
                    for (int step = 0; step < 12; step++) {
                        var pos = room.entrance()
                                .relative(room.forward(), step)
                                .below(step);
                        var state = caves.getBlockState(pos);
                        helper.assertTrue(state.is(Blocks.NETHER_BRICK_STAIRS) &&
                                state.getValue(StairBlock.FACING) == room.forward().getOpposite() &&
                                caves.isEmptyBlock(pos.above()) && caves.isEmptyBlock(pos.above(2)),
                                "Broken descent at " + pos);
                    }
                }
            }
        }
    }

    private static void verifyCommand(GameTestHelper helper, ChunkPos chunk) {
        var level = helper.getLevel();
        var caves = level.getServer()
                .getLevel(GSEDimensions.CATACOMBS);
        int portalBlocks = 0;
        var center = new BlockPos(chunk.getMiddleBlockX(), level.getMinY(), chunk.getMiddleBlockZ());
        for (var direction : Direction.Plane.HORIZONTAL) {
            var across = direction.getAxis() == Direction.Axis.X
                    ? Direction.NORTH
                    : Direction.WEST;
            for (int distance = 26; distance <= 36; distance++) {
                var column = center.relative(direction, distance);
                for (int y = 0; y < level.getHeight(); y++) {
                    for (int lane = 0; lane < 2; lane++) {
                        var pos = column.relative(across, lane)
                                .above(y);
                        if (level.getBlockState(pos)
                                .is(GSEBlocks.PORTAL_CATACOMBS.get())) {
                            portalBlocks++;
                            helper.assertTrue(caves.getBlockState(pos.atY(220))
                                    .is(GSEBlocks.PORTAL_CATACOMBS.get()), "Missing paired portal after /place");
                            if (lane == 1 && !level.getBlockState(pos.below())
                                    .is(GSEBlocks.PORTAL_CATACOMBS.get())) {
                                var links = caves.getChunkAt(pos)
                                        .getExistingDataOrNull(GSEAttachments.RETURN_PORTALS.get());
                                helper.assertTrue(links != null && links.contains(pos), "Missing return link after /place");
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(portalBlocks == 8, "Expected a complete portal after /place, found " + portalBlocks);
    }

    private static void checkDescent(GameTestHelper helper, Mausoleum mausoleum, BlockPos door,
                                     Direction direction, Direction across, RandomSource lengths, int drop) {
        var level = helper.getLevel();
        var stairs = mausoleum.descent(lengths);
        place(helper, stairs);
        place(helper, stairs.portalHall());
        for (int lane = 0; lane < 2; lane++) {
            var first = door.relative(direction, 3)
                    .relative(across, lane);
            var wall = first.relative(across, lane == 0 ? -1 : 1);
            for (int z = -2; z <= 5; z++) {
                var pos = wall.relative(direction, z);
                helper.assertTrue(level.getBlockState(pos).is(Blocks.NETHER_BRICKS), "Broken floor strip at " + pos);
            }
            for (int z = 0; z <= 3; z++) {
                for (int y = 1; y <= 4; y++) {
                    var pos = wall.relative(direction, z).above(y);
                    helper.assertTrue(level.getBlockState(pos).isSolidRender(), "Gap in stair entrance wall at " + pos);
                }
            }
            for (int i = 0; i < drop; i++) {
                var step = first.relative(direction, i)
                        .below(i);
                var state = level.getBlockState(step);
                helper.assertTrue(state.is(Blocks.NETHER_BRICK_STAIRS) &&
                        state.getValue(StairBlock.FACING) == direction.getOpposite(), "Step " + i + direction);
                helper.assertTrue(level.isEmptyBlock(step.above()) && level.isEmptyBlock(step.above(2)),
                        "Blocked stairs " + i + direction);
            }
            var landing = first.relative(direction, drop)
                    .below(drop);
            for (int i = 0; i < 16; i++) {
                var floor = landing.relative(direction, i);
                var block = i < 3
                        ? GSEBlocks.NIGHT_STONE.get()
                        : Blocks.NETHER_BRICKS;
                helper.assertTrue(level.getBlockState(floor)
                        .is(block), "Floor " + i + direction);
                for (int y = 1; y <= 2; y++) {
                    var state = level.getBlockState(floor.above(y));
                    helper.assertTrue(state.isAir() || state.is(Blocks.COBWEB), "Blocked bridge " + i + direction);
                }
            }
            var portal = landing.relative(direction, 16);
            helper.assertTrue(level.getBlockState(landing.relative(direction, 7)
                            .relative(across, 4)
                            .below(4))
                    .is(GSEBlocks.BLIGHTWATER.get()), "Blightwater " + direction);
            level.setBlockAndUpdate(portal, Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(portal, Blocks.NETHER_BRICKS.defaultBlockState());
            for (int y = 1; y <= 4; y++) {
                var state = level.getBlockState(portal.above(y));
                helper.assertTrue(state.is(GSEBlocks.PORTAL_CATACOMBS.get()) &&
                        state.getValue(NetherPortalBlock.AXIS) == across.getAxis(), "Portal " + direction);
            }
        }
    }

    private static void place(GameTestHelper helper, StructurePiece piece) {
        var level = helper.getLevel();
        var context = StructurePieceSerializationContext.fromLevel(level);
        var restored = piece.getType()
                .load(context, piece.createTag(context));
        var bounds = restored.getBoundingBox();
        var center = bounds.getCenter();
        var generator = level.getChunkSource()
                .getGenerator();
        for (var chunk : bounds.intersectingChunks()
                .toList()) {
            var clip = new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(),
                    chunk.getMaxBlockX(), level.getMaxY(), chunk.getMaxBlockZ());
            restored.postProcess(level, level.structureManager(), generator, RandomSource.create(42), clip, chunk, center);
        }
    }
}
