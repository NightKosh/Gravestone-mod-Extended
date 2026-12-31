package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import nightkosh.gravestone_extended.block_entity.spawner.ASpawnerBlockEntity;
import nightkosh.gravestone_extended.block_entity.spawner.SpiderSpawnerBlockEntity;
import nightkosh.gravestone_extended.block_entity.spawner.WitherSpawnerBlockEntity;
import nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import nightkosh.gravestone_extended.core.GSELootTables;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import nightkosh.gravestone_extended.block.memorial.EMemorialType;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone.api.grave.EnumGraveType;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEDimensions;
import nightkosh.gravestone_extended.dimension.catacombs.ChunkGeneratorCatacombs;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;

final class CatacombsDimensionTest {
    static void check(GameTestHelper helper) {
        var level = helper.getLevel()
                .getServer()
                .getLevel(GSEDimensions.CATACOMBS);
        if (level == null) {
            helper.fail("Catacombs dimension was not loaded");
            return;
        }

        var type = level.dimensionType();
        helper.assertTrue(level.getMinY() == 0 && level.getMaxY() == 255, "Catacombs height");
        helper.assertTrue(level.getSeaLevel() == 150, "Catacombs sea level");
        helper.assertTrue(type.hasFixedTime() && !type.hasSkyLight() && !level.canHaveWeather(),
                "Catacombs sky and weather");
        helper.assertTrue(type.coordinateScale() == 1, "Catacombs coordinate scale");
        var attributes = level.environmentAttributes();
        var bed = attributes.getValue(EnvironmentAttributes.BED_RULE, BlockPos.ZERO);
        var strawBed = attributes.getValue(EnvironmentAttributes.STRAW_BED_RULE, BlockPos.ZERO);
        helper.assertTrue(!bed.canSetSpawn(level) && !strawBed.canSetSpawn(level) &&
                !attributes.getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, BlockPos.ZERO),
                "Respawn must be disabled in the catacombs");
        helper.assertTrue(level.getChunkSource()
                .getGenerator() instanceof ChunkGeneratorCatacombs, "Catacombs generator");

        for (int coordinate : new int[]{-1, 0, 16}) {
            var column = new BlockPos(coordinate, 0, coordinate);
            var chunk = level.getChunkAt(column);
            helper.assertTrue(chunk.getAllStarts()
                    .isEmpty(), "Unexpected structure in catacombs");
            helper.assertTrue(level.getBiome(column)
                    .is(Biomes.THE_VOID), "Expected void biome");
            for (int y = 0; y < level.getMaxY(); y++) {
                var pos = column.above(y);
                helper.assertTrue(chunk.getBlockState(pos)
                        .is(Blocks.BEDROCK), "Expected bedrock at " + pos);
            }
            helper.assertTrue(level.isEmptyBlock(column.above(level.getMaxY())), "Expected air at Y=255");
        }
        checkArchitecture(helper, level);
        CatacombsBonesTest.checkToggle(helper, level);
        CatacombsChestTest.checkCorridorVariants(helper, level);
        helper.succeed();
    }

    private static void checkArchitecture(GameTestHelper helper, ServerLevel level) {
        // Separate test rooms from the maze and space them by more than the longest hall.
        var source = level.getServer()
                .createCommandSourceStack(level);
        var commands = level.getServer()
                .getCommands();
        // Stack eight independent rooms per column to limit chunk loading.
        int index = 0;
        final int stackSize = 8;
        final int horizontalSpacing = 48;
        final int verticalSpacing = 30;
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (var type : ERoomType.values()) {
                var origin = new BlockPos(2048 + index / stackSize * horizontalSpacing,
                        16 + index % stackSize * verticalSpacing, 2048);
                index++;
                var chunk = ChunkPos.containing(origin);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        level.getChunk(chunk.x() + dx, chunk.z() + dz);
                    }
                }
                String id = type.getSerializedName();
                String feature = direction == Direction.SOUTH
                        ? "gravestone_extended:catacombs/" + id
                        : "{type:\"gravestone_extended:catacombs_room\",room:\"" + id +
                                "\",level:3,facing:\"" + direction.getSerializedName() + "\"}";
                commands.performPrefixedCommand(source, "place feature " + feature + " " + origin.getX() + " " +
                        origin.getY() + " " + origin.getZ());
                expect(helper, level, origin.relative(direction, -1)
                        .above(), Blocks.BEDROCK);
                var room = new Room(type, 1, origin, direction);
                checkPortalOpenings(helper, level, room);
                checkGraves(helper, level, room);
                if (type == ERoomType.TREASURY && direction == Direction.SOUTH) {
                    GraveSpawnGroupTest.check(helper, level, room);
                }
                checkStatues(helper, level, room);
                checkSpawners(helper, level, room);
                CatacombsChestTest.check(helper, level, room);
                CatacombsBonesTest.checkArea(helper, level, room);
                var right = direction.getClockWise();
                switch (type) {
                    case PORTAL -> expect(helper, level, origin.relative(direction)
                            .above(), GSEBlocks.PORTAL_CATACOMBS.get());
                    case STAIRS -> {
                        var wall = origin.relative(direction, type.belowFloor + 1).below(type.belowFloor);
                        helper.assertTrue(room.bounds().isInside(wall), "Stair wall outside bounds");
                        helper.assertTrue(room.exits().getFirst().start().equals(wall.relative(direction)),
                                "Corridor must start beyond the stair wall");
                        for (int z = 0; z < type.belowFloor; z++) {
                            expect(helper, level, origin.relative(direction, z).below(z), Blocks.NETHER_BRICK_STAIRS);
                        }
                        expect(helper, level, origin.relative(direction, type.belowFloor)
                                .below(type.belowFloor), Blocks.NETHER_BRICKS);
                    }
                    case CORRIDOR -> expect(helper, level, origin, GSEBlocks.NIGHT_STONE.get());
                    case CORRIDOR_GRAVE -> expect(helper, level, origin.relative(direction, 2)
                            .relative(right, 2), Blocks.NETHER_BRICKS);
                    case CORRIDOR_TRAP -> checkDispensers(helper, level, room, true);
                    case CORRIDOR_SPIDERS -> expect(helper, level, origin.relative(direction, 8),
                            GSEBlocks.NIGHT_STONE.get());
                    case CROSSING -> expect(helper, level, origin.relative(direction, 6)
                            .above(5), Blocks.CHISELED_STONE_BRICKS);
                    case CREEPER_ROOM -> expect(helper, level, origin.relative(direction, 2)
                            .below(7), GSEBlocks.BLIGHTWATER.get());
                    case HALL_ENDER -> {
                        expect(helper, level, origin.relative(direction, 18)
                                .relative(right, 2)
                                .above(2), Blocks.NETHER_BRICKS);
                        expect(helper, level, origin.relative(direction, 9)
                                .above(2), Blocks.NETHER_BRICKS);
                    }
                    case HALL_GRAVE -> expect(helper, level, origin.relative(direction, 6)
                            .relative(right, 3)
                            .above(3), Blocks.NETHER_BRICKS);
                    case HALL_STATUES -> expect(helper, level, origin.relative(direction, 12)
                            .relative(right, 5)
                            .above(3), Blocks.NETHER_BRICKS);
                    case BRIDGE -> expect(helper, level, origin.relative(direction, 3), Blocks.NETHER_BRICK_SLAB);
                    case TREASURY -> {
                        var wall = level.getBlockState(origin.above());
                        helper.assertTrue(wall.isSolidRender() && !wall.is(Blocks.BEDROCK), "Hidden door");
                    }
                    case WITHER -> {
                        expect(helper, level, origin.relative(direction, 18)
                                .above(3), Blocks.EMERALD_BLOCK);
                        expect(helper, level, origin.relative(direction, 22)
                                .above(7), Blocks.OBSIDIAN);
                        expect(helper, level, origin.relative(direction, 6)
                                .above(10), Blocks.NETHER_BRICKS);
                        if (direction == Direction.SOUTH) {
                            checkWitherSpawn(helper, level, origin.south(18)
                                    .above(4));
                        }
                    }
                }
            }
        }
    }

    private static void checkWitherSpawn(GameTestHelper helper, ServerLevel level, BlockPos pos) {
        var player = helper.makeMockServerPlayerInLevel();
        var area = new AABB(pos).inflate(8);
        try {
            player.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() - 5, java.util.Set.of(), 0, 0, true);
            helper.assertTrue(level.isSpawnerBlockEnabled(), "Spawner game rule disabled");
            helper.assertTrue(level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), 8),
                    "Mock player outside activation radius " + player.position());
            var entity = (WitherSpawnerBlockEntity) level.getBlockEntity(pos);
            var spawner = entity.getSpawner();
            // Allow time for the initial delay and retries if the chosen spawn point is obstructed.
            int maxTicks = 200;
            for (int tick = 0; tick < maxTicks && !entity.isRemoved(); tick++) {
                spawner.serverTick(level, pos);
            }
            helper.assertTrue(level.isEmptyBlock(pos), "Wither spawner did not consume itself " +
                    level.getDifficulty() + " " + entity.saveWithoutMetadata(level.registryAccess()));
            helper.assertTrue(level.getEntitiesOfClass(WitherBoss.class, area)
                    .size() == 1, "Expected exactly one Wither");
        } finally {
            for (var boss : level.getEntitiesOfClass(WitherBoss.class, area)) {
                boss.discard();
            }
            level.getServer()
                    .getPlayerList()
                    .remove(player);
        }
    }

    static void checkPortalOpenings(GameTestHelper helper, ServerLevel level, Room room) {
        if (room.type() == ERoomType.PORTAL) {
            for (var exit : room.exits()) {
                var across = exit.direction()
                        .getClockWise();
                var center = exit.start()
                        .relative(exit.direction(), -1);
                for (int x = -1; x <= 1; x++) {
                    for (int y = 1; y <= 3; y++) {
                        var pos = center.relative(across, x)
                                .above(y);
                        var state = level.getBlockState(pos);
                        helper.assertTrue(state.is(Blocks.IRON_BARS) &&
                                state.getValue(IronBarsBlock.PROPERTY_BY_DIRECTION.get(across)) &&
                                state.getValue(IronBarsBlock.PROPERTY_BY_DIRECTION.get(across.getOpposite())),
                                "Broken portal hall grille at " + pos);
                    }
                }
            }
        } else if (room.type() == ERoomType.WITHER) {
            var across = room.forward()
                    .getClockWise();
            var center = room.entrance()
                    .relative(room.forward(), 22);
            for (int x = -1; x <= 1; x++) {
                for (int y = 4; y <= 6; y++) {
                    var pos = center.relative(across, x)
                            .above(y);
                    var state = level.getBlockState(pos);
                    helper.assertTrue(state.is(Blocks.NETHER_PORTAL) &&
                            state.getValue(NetherPortalBlock.AXIS) == across.getAxis(),
                            "Invalid Nether portal at " + pos);
                }
            }
        }
    }

    static void checkDispensers(GameTestHelper helper, ServerLevel level, Room room, boolean fire) {
        var right = room.forward()
                .getClockWise();
        var center = room.entrance()
                .relative(room.forward(), 2)
                .above(2);
        for (int side : new int[]{-3, 3}) {
            var pos = center.relative(right, side);
            var facing = side < 0
                    ? right
                    : right.getOpposite();
            expect(helper, level, pos, Blocks.DISPENSER);
            var state = level.getBlockState(pos);
            helper.assertTrue(state.getValue(DispenserBlock.FACING) == facing, "Dispenser facing");
            if (level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser) {
                var key = dispenser.getLootTable();
                helper.assertTrue(key != null && GSELootTables.CATACOMBS_TRAP_DISPENSER.equals(key.identifier()),
                        "Missing trap loot table at " + pos);
                if (fire) {
                    var potions = java.util.Set.of(Potions.LONG_POISON, Potions.STRONG_HARMING,
                            Potions.LONG_WEAKNESS, Potions.LONG_SLOWNESS, Potions.LONG_INVISIBILITY);
                    int total = 0;
                    for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
                        var stack = dispenser.getItem(slot);
                        var contents = stack.get(DataComponents.POTION_CONTENTS);
                        helper.assertTrue(stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION),
                                "Expected a throwable potion at " + pos + " slot " + slot);
                        helper.assertTrue(contents != null && potions.stream()
                                .anyMatch(contents::is), "Unexpected trap potion " + stack);
                        helper.assertTrue(stack.getCount() >= 1 && stack.getCount() <= 5 &&
                                stack.getMaxStackSize() == 5, "Invalid potion stack " + stack);
                        total += stack.getCount();
                    }
                    state.tick(level, pos, level.getRandom());
                    int remaining = dispenser.countItem(Items.SPLASH_POTION) + dispenser.countItem(Items.LINGERING_POTION);
                    helper.assertTrue(remaining == total - 1, "Dispenser failed to fire at " + pos);
                }
            } else {
                helper.fail("Missing dispenser at " + pos);
            }
        }
    }

    static void checkSpawners(GameTestHelper helper, ServerLevel level, Room room) {
        var origin = room.entrance();
        var forward = room.forward();
        var right = forward.getClockWise();
        switch (room.type()) {
            case CORRIDOR_SPIDERS -> {
                var pos = origin.relative(forward, 6)
                        .above();
                helper.assertTrue(level.getBlockEntity(pos) instanceof SpiderSpawnerBlockEntity, "Spider spawner");
            }
            case CROSSING -> {
                var pos = origin.relative(forward, 6)
                        .above();
                var entity = level.getBlockEntity(pos);
                var variants = java.util.List.of(GSEBlocks.SPAWNER_SKELETON, GSEBlocks.SPAWNER_STRAY,
                        GSEBlocks.SPAWNER_BOGGED, GSEBlocks.SPAWNER_PARCHED, GSEBlocks.SPAWNER_ZOMBIE,
                        GSEBlocks.SPAWNER_HUSK, GSEBlocks.SPAWNER_FROSTBITE, GSEBlocks.SPAWNER_DROWNED,
                        GSEBlocks.SPAWNER_PIGLIN);
                var state = level.getBlockState(pos);
                helper.assertTrue(entity instanceof ASpawnerBlockEntity && variants.stream()
                        .anyMatch(variant -> state.is(variant.get())), "Crossing spawner");
            }
            case WITHER -> {
                var pos = origin.relative(forward, 18)
                        .above(4);
                helper.assertTrue(level.getBlockEntity(pos) instanceof WitherSpawnerBlockEntity, "Wither spawner");
            }
            case CREEPER_ROOM -> checkMob(helper, level, origin.relative(forward, 5),
                    BuiltInRegistries.ENTITY_TYPE.containsKey(WitheredLandsCompatibility.CREEPER_CAVE)
                            ? WitheredLandsCompatibility.CREEPER_CAVE
                            : BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.CREEPER));
            case HALL_ENDER -> {
                var enderman = BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.ENDERMAN);
                checkMob(helper, level, origin.relative(forward, 9), enderman);
                for (int z : new int[]{3, 15}) {
                    var center = origin.relative(forward, z);
                    checkMob(helper, level, center.relative(right, -3), enderman);
                    checkMob(helper, level, center.relative(right, 3), enderman);
                }
            }
            case HALL_STATUES -> {
                for (var id : java.util.List.of(WitheredLandsCompatibility.SKELETON,
                        WitheredLandsCompatibility.POSSESSED_ARMOR)) {
                    helper.assertTrue(BuiltInRegistries.ENTITY_TYPE.containsKey(id), "Missing statue mob " + id);
                }
                for (int z : new int[]{3, 9, 15}) {
                    for (int x : new int[]{-2, 2}) {
                        var pos = origin.relative(forward, z)
                                .relative(right, x);
                        checkMob(helper, level, pos, BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.ZOMBIE),
                                WitheredLandsCompatibility.SKELETON, WitheredLandsCompatibility.POSSESSED_ARMOR);
                    }
                }
            }
        }
    }

    private static void checkMob(GameTestHelper helper, ServerLevel level, BlockPos pos, Identifier... allowed) {
        if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            var id = spawner.saveWithoutMetadata(level.registryAccess())
                    .getCompoundOrEmpty("SpawnData")
                    .getCompoundOrEmpty("entity")
                    .getStringOr("id", "");
            helper.assertTrue(java.util.Arrays.stream(allowed)
                    .anyMatch(type -> type.toString().equals(id)), "Unexpected spawner mob " + id + " at " + pos);
        } else {
            helper.fail("Missing spawner at " + pos);
        }
    }

    static void checkStatues(GameTestHelper helper, ServerLevel level, Room room) {
        var forward = room.forward();
        if (room.type() == ERoomType.CREEPER_ROOM) {
            var pos = room.entrance()
                    .relative(forward, 5)
                    .above();
            checkStatue(helper, level, pos, forward.getOpposite(), true);
        } else if (room.type() == ERoomType.HALL_STATUES) {
            var right = forward.getClockWise();
            for (int z = 3; z <= 15; z += 3) {
                var center = room.entrance()
                        .relative(forward, z)
                        .above();
                checkStatue(helper, level, center.relative(right, -2), right, false);
                checkStatue(helper, level, center.relative(right, 2), right.getOpposite(), false);
            }
        }
    }

    private static void checkStatue(GameTestHelper helper, ServerLevel level, BlockPos pos, Direction facing,
            boolean creeper) {
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof Memorial statue) {
            boolean valid = creeper
                    ? statue.type == EMemorialType.CREEPER
                    : statue.type == EMemorialType.STEVE || statue.type == EMemorialType.VILLAGER ||
                            statue.type == EMemorialType.ANGEL;
            helper.assertTrue(valid && state.getValue(BlockStateProperties.HORIZONTAL_FACING) == facing,
                    "Wrong statue or facing at " + pos);
            helper.assertTrue(level.getBlockEntity(pos) instanceof MemorialBlockEntity entity &&
                    entity.getDeathMessageJson() != null && !entity.getDeathMessageJson()
                            .isBlank(), "Missing inscription at " + pos);
            for (var part : statue.type.parts) {
                var target = pos.offset(part.offset(facing));
                helper.assertTrue(level.getBlockState(target) == statue.partState(part, facing),
                        "Missing " + part + " at " + target);
            }
        } else {
            helper.fail("Missing statue at " + pos);
        }
    }

    static void checkGraves(GameTestHelper helper, ServerLevel level, Room room) {
        int expected = switch (room.type()) {
            case CORRIDOR_GRAVE, TREASURY -> 6;
            case BRIDGE -> 12;
            case HALL_GRAVE -> 32;
            default -> 0;
        };
        if (expected == 0) {
            return;
        }
        var bounds = room.bounds();
        var center = room.entrance()
                .relative(room.forward(), room.type().length / 2);
        int count = 0;
        for (var pos : BlockPos.betweenClosed(bounds.minX(), bounds.minY(), bounds.minZ(),
                bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
            var state = level.getBlockState(pos);
            if (state.getBlock() instanceof BlockGraveStone grave) {
                count++;
                var facing = state.getValue(BlockGraveStone.FACING);
                helper.assertTrue(pos.relative(facing)
                        .distManhattan(center) < pos.distManhattan(center), "Outward grave at " + pos);
                if (room.type() != ERoomType.CORRIDOR_GRAVE) {
                    helper.assertTrue(grave.graveType != EnumGraveType.DOG_GRAVE_STONE &&
                            grave.graveType != EnumGraveType.CAT_GRAVE_STONE &&
                            grave.graveType != EnumGraveType.HORSE_GRAVE_STONE, "Unexpected pet grave at " + pos);
                }
                if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity entity) {
                    helper.assertTrue(entity.isSpawner(), "Inactive catacombs grave at " + pos);
                    helper.assertTrue(center.equals(entity.getExistingDataOrNull(GSEAttachments.GRAVE_GROUP_CENTER.get())),
                            "Wrong grave group at " + pos);
                    helper.assertTrue(!entity.getDeathMessageJson()
                            .isBlank(), "Missing inscription at " + pos);
                    helper.assertTrue(GraveLootIntegrationTest.hasPendingLoot(entity), "Missing loot at " + pos);
                } else {
                    helper.fail("Missing grave entity at " + pos);
                }
            }
        }
        helper.assertTrue(count == expected, room.type() + " expected " + expected + " graves, got " + count);
    }

    private static void expect(GameTestHelper helper, ServerLevel level, BlockPos pos, Block block) {
        helper.assertTrue(level.getBlockState(pos)
                .is(block), "Expected " + block + " at " + pos);
    }
}
