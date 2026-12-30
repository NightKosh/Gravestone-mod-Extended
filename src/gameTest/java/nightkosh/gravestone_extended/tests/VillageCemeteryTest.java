package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.api.grave.EnumGraveType;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;


import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
/** Verifies village road connections and placement across chunk boundaries. */
public final class VillageCemeteryTest {

    public static void check(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.getServer()
                .getStructureTemplateManager();
        var pools = level.registryAccess()
                .lookupOrThrow(Registries.TEMPLATE_POOL);
        var random = RandomSource.create(42);
        var origin = helper.absolutePos(new BlockPos(0, 25, 0));
        for (var village : List.of("plains", "desert", "savanna", "snowy", "taiga",
                "plains/zombie", "desert/zombie", "savanna/zombie", "snowy/zombie", "taiga/zombie")) {
            var houses = pools.getValue(Identifier.withDefaultNamespace("village/" + village + "/houses"));
            var shuffled = houses.getShuffledTemplates(random);
            var cemeteryId = Identifier.fromNamespaceAndPath("gravestone_extended",
                    "village/" + village.replace("/zombie", "") + "/houses/cemetery");
            var pieces = shuffled.stream()
                    .filter(element -> element instanceof SinglePoolElement single
                            && cemeteryId.equals(single.getTemplateLocation()))
                    .distinct()
                    .toList();
            helper.assertTrue(pieces.size() == 1, village + " must contain one cemetery entry");
            var undertaker = Identifier.fromNamespaceAndPath("gravestone_extended",
                    "village/" + village.replace("/zombie", "") + "/houses/undertaker");
            int housesFound = 0;
            for (var entry : houses.getTemplates()) {
                var building = entry.getFirst();
                boolean cemetery = building == pieces.getFirst();
                boolean house = building instanceof SinglePoolElement single
                        && undertaker.equals(single.getTemplateLocation());
                if (house) {
                    housesFound++;
                    checkUndertakerCommand(helper, village, building);
                }
                if (cemetery || house) {
                    long actual = shuffled.stream()
                            .filter(candidate -> candidate == building)
                            .count();
                    helper.assertTrue(actual == entry.getSecond(), village + " " + building
                            + " expected weight " + entry.getSecond() + ", got " + actual);
                }
            }
            helper.assertTrue(housesFound == 1, village + " unexpected undertaker count");
            var ops = level.registryAccess()
                    .createSerializationContext(NbtOps.INSTANCE);
            var saved = StructurePoolElement.CODEC.encodeStart(ops, pieces.getFirst())
                    .getOrThrow();
            var commandId = Identifier.fromNamespaceAndPath("gravestone_extended", "cemetery/" + village);
            var commandPool = pools.get(commandId)
                    .orElseThrow();
            var templates = commandPool.value()
                    .getTemplates();
            helper.assertTrue(templates.size() == 1, commandId + " expected one cemetery");
            var commandPiece = templates.getFirst()
                    .getFirst();
            var encoded = StructurePoolElement.CODEC.encodeStart(ops, commandPiece)
                    .getOrThrow();
            helper.assertTrue(saved.equals(encoded), commandId + " differs from the village cemetery");
            var entrance = origin.above(12);
            helper.assertTrue(JigsawPlacement.generateJigsaw(level, commandPool,
                    Identifier.withDefaultNamespace("building_entrance"), 1, entrance.above(), false),
                    "Could not place " + commandId);
            int placed = 0;
            // The entrance may face any direction. Cover the full 11 x 9 template in every rotation.
            for (var pos : BlockPos.betweenClosed(entrance.offset(-10, 0, -10), entrance.offset(10, 0, 10))) {
                if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity entity) {
                    helper.assertTrue(entity.isSpawner(), "Inactive cemetery grave at " + pos);
                    helper.assertTrue(!entity.hasData(nightkosh.gravestone_extended.core.GSEAttachments.GRAVE_GROUP_CENTER.get()),
                            "Village grave was grouped at " + pos);
                    helper.assertTrue(!entity.getDeathMessageJson()
                            .isBlank(), commandId + " missing message");
                    helper.assertTrue(!entity.getInventory()
                            .isEmpty(), commandId + " missing loot");
                    placed++;
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
            }
            helper.assertTrue(placed == 12, commandId + " placed " + placed + " graves");
            var piece = StructurePoolElement.CODEC.parse(ops, saved)
                    .getOrThrow();
            var roads = pools.getValue(Identifier.withDefaultNamespace("village/" + village + "/streets"));
            var entrances = roads.getShuffledTemplates(random)
                    .stream()
                    .flatMap(road -> road.getShuffledJigsawBlocks(manager, BlockPos.ZERO, Rotation.NONE, random)
                            .stream())
                    .toList();
            boolean attaches = false;
            var memorialId = Identifier.fromNamespaceAndPath("gravestone_extended",
                    "memorial/" + village.replace("/zombie", ""));
            var memorial = pools.getValue(memorialId)
                    .getTemplates()
                    .getFirst()
                    .getFirst();
            var entries = houses.getTemplates()
                    .stream()
                    .filter(entry -> entry.getFirst() == memorial)
                    .toList();
            helper.assertTrue(entries.size() == 1, village + " missing or duplicate memorial entry");
            long weight = shuffled.stream()
                    .filter(candidate -> candidate == memorial)
                    .count();
            helper.assertTrue(weight > 0 && weight == entries.getFirst().getSecond(), village + " memorial weight");
            boolean memorialAttaches = false;
            for (var rotation : Rotation.values()) {
                var connection = memorial.getShuffledJigsawBlocks(manager, BlockPos.ZERO, rotation, random)
                        .getFirst();
                memorialAttaches = memorialAttaches || entrances.stream()
                        .anyMatch(road -> JigsawBlock.canAttach(road, connection));
            }
            helper.assertTrue(memorialAttaches, village + " memorial entrance");
            var restored = StructurePoolElement.CODEC.encodeStart(ops, memorial)
                    .flatMap(data -> StructurePoolElement.CODEC.parse(ops, data))
                    .getOrThrow();
            checkMemorial(helper, restored, origin.above(20), random);
            if (!village.endsWith("/zombie")) {
                var command = pools.get(memorialId)
                        .orElseThrow();
                var start = origin.above(20);
                helper.assertTrue(JigsawPlacement.generateJigsaw(level, command,
                        Identifier.withDefaultNamespace("building_entrance"), 1, start.above(), false),
                        "Could not place " + memorialId);
                int found = 0;
                for (var pos : BlockPos.betweenClosed(start.offset(-2, 0, -2), start.offset(2, 0, 2))) {
                    if (level.getBlockEntity(pos) instanceof MemorialBlockEntity) {
                        found++;
                        level.removeBlock(pos, false);
                    }
                }
                helper.assertTrue(found == 1, memorialId + " expected one memorial");
            }
            boolean abandoned = village.endsWith("/zombie");
            int webs = 0;
            int plants = 0;
            int boundaries = 0;
            for (var rotation : Rotation.values()) {
                var connector = piece.getShuffledJigsawBlocks(manager, BlockPos.ZERO, rotation, random)
                        .getFirst();
                attaches = attaches || entrances.stream()
                        .anyMatch(road -> JigsawBlock.canAttach(road, connector));
                var box = piece.getBoundingBox(manager, origin, rotation);
                var middle = (box.minX() + box.maxX()) / 2;
                for (var part : List.of(
                        new BoundingBox(box.minX(), box.minY(), box.minZ(), middle, box.maxY(), box.maxZ()),
                        new BoundingBox(middle + 1, box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()))) {
                    piece.place(manager, level, level.structureManager(), level.getChunkSource()
                            .getGenerator(), origin, origin, rotation, part, random, LiquidSettings.IGNORE_WATERLOGGING, false);
                }
                int graves = 0;
                int gates = 0;
                int graveY = origin.getY() + connector.pos().getY();
                for (var pos : BlockPos.betweenClosed(box.minX(), graveY, box.minZ(),
                        box.maxX(), graveY, box.maxZ())) {
                    if (village.startsWith("desert")) {
                        helper.assertTrue(level.getBlockState(pos.below(2))
                                .is(Blocks.SANDSTONE), "Missing sandstone beneath desert cemetery");
                    }
                    var state = level.getBlockState(pos);
                    if (state.is(Blocks.COBWEB)) {
                        webs++;
                    } else if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.DEAD_BUSH)) {
                        plants++;
                    } else if (state.is(net.minecraft.tags.BlockTags.WALLS)
                            || state.is(net.minecraft.tags.BlockTags.FENCES)) {
                        boundaries++;
                        if (village.startsWith("snowy")) {
                            helper.assertTrue(state.is(Blocks.SNOW_BRICK_WALL), "Expected snow brick wall");
                        }
                    }
                    if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity entity) {
                        helper.assertTrue(entity.isSpawner(), "Inactive cemetery grave at " + pos);
                        helper.assertTrue(!entity.getDeathMessageJson()
                                .isBlank(), "Missing grave message");
                        helper.assertTrue(!entity.getInventory()
                                .isEmpty(), "Missing grave loot");
                        graves++;
                        helper.assertTrue(state.getBlock() instanceof BlockGraveStone grave
                                        && grave.graveType != EnumGraveType.VILLAGER_GRAVE_STONE,
                                village + " contains a villager gravestone at " + pos);
                        helper.assertTrue(state.getValue(BlockGraveStone.FACING) == rotation.rotate(Direction.NORTH),
                                "Grave faces away from entrance");
                    } else if (state.is(net.minecraft.tags.BlockTags.FENCE_GATES)) {
                        gates++;
                    }
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
                helper.assertTrue(graves == 12 && gates == 2, village + " graves=" + graves + " gates=" + gates);
            }
            helper.assertTrue(attaches, "No compatible road in " + village);
            // An 11 by 9 enclosure has 36 perimeter positions, including two gates.
            int intact = 34 * Rotation.values().length;
            if (abandoned) {
                helper.assertTrue(webs > 0 && plants > 0 && boundaries < intact,
                        village + " missing decay, webs=" + webs + " plants=" + plants + " walls=" + boundaries);
            } else {
                helper.assertTrue(webs == 0 && plants == 0 && boundaries == intact, village + " damaged enclosure");
            }
        }
        helper.succeed();
    }

    private static void checkMemorial(GameTestHelper helper, StructurePoolElement piece, BlockPos origin,
            RandomSource random) {
        var level = helper.getLevel();
        var manager = level.getServer()
                .getStructureTemplateManager();
        var generator = level.getChunkSource()
                .getGenerator();
        for (var rotation : Rotation.values()) {
            var box = piece.getBoundingBox(manager, origin, rotation);
            var entrance = piece.getShuffledJigsawBlocks(manager, origin, rotation, random)
                    .getFirst()
                    .pos();
            var base = box.getCenter()
                    .atY(entrance.getY());
            int split = base.getX();
            for (var section : List.of(
                    new BoundingBox(box.minX(), box.minY(), box.minZ(), split, box.maxY(), box.maxZ()),
                    new BoundingBox(split + 1, box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()))) {
                piece.place(manager, level, level.structureManager(), generator, origin, origin, rotation,
                        section, random, LiquidSettings.IGNORE_WATERLOGGING, false);
            }
            var state = level.getBlockState(base);
            var facing = rotation.rotate(Direction.NORTH);
            helper.assertTrue(state.getBlock() instanceof Memorial, "Missing memorial at " + base);
            var memorial = (Memorial) state.getBlock();
            helper.assertTrue(state.getValue(BlockStateProperties.HORIZONTAL_FACING) == facing, "Memorial facing");
            helper.assertTrue(level.getBlockEntity(base) instanceof MemorialBlockEntity, "Missing memorial entity");
            var entity = (MemorialBlockEntity) level.getBlockEntity(base);
            var message = entity.getDeathMessageJson();
            helper.assertTrue(message == null || message.isBlank(), "Expected an empty inscription");
            for (var part : memorial.type.parts) {
                var pos = base.offset(part.offset(facing));
                helper.assertTrue(level.getBlockState(pos) == memorial.partState(part, facing),
                        "Incorrect memorial part " + part + " at " + pos);
            }
            level.removeBlock(base, false);
        }
    }

    private static void checkUndertakerCommand(GameTestHelper helper, String village, StructurePoolElement house) {
        var level = helper.getLevel();
        var id = Identifier.fromNamespaceAndPath("gravestone_extended", "undertaker/" + village);
        var pool = level.registryAccess()
                .lookupOrThrow(Registries.TEMPLATE_POOL)
                .get(id)
                .orElseThrow();
        var templates = pool.value()
                .getTemplates();
        helper.assertTrue(templates.size() == 1, id + " expected one house");
        var ops = level.registryAccess()
                .createSerializationContext(NbtOps.INSTANCE);
        var expected = StructurePoolElement.CODEC.encodeStart(ops, house)
                .getOrThrow();
        var piece = templates.getFirst()
                .getFirst();
        var actual = StructurePoolElement.CODEC.encodeStart(ops, piece)
                .getOrThrow();
        helper.assertTrue(expected.equals(actual), id + " differs from the village house");

        // Keep the house above both cemetery test sites.
        var entrance = helper.absolutePos(new BlockPos(0, 60, 0));
        helper.assertTrue(JigsawPlacement.generateJigsaw(level, pool,
                Identifier.withDefaultNamespace("building_entrance"), 1, entrance.above(), false),
                "Could not place " + id);
        // All five house templates contain seven display graves, including the abandoned variants.
        int displayGraves = 0;
        for (var pos : BlockPos.betweenClosed(entrance.offset(-16, -2, -16), entrance.offset(16, 8, 16))) {
            if (level.getBlockEntity(pos) instanceof GraveStoneBlockEntity grave) {
                helper.assertTrue(!grave.isSpawner(), id + " has a spawning grave at " + pos);
                displayGraves++;
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
        helper.assertTrue(displayGraves == 7, id + " placed " + displayGraves + " display graves");
    }

}
