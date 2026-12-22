package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import nightkosh.gravestone_extended.block.enums.EnumMemorialType;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.helper.GraveGenerationHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class MemorialStructureProcessor implements StructureProcessor {
    public static final MapCodec<MemorialStructureProcessor> CODEC = MapCodec.unit(new MemorialStructureProcessor());
    private static final List<EnumMemorialType> PLAYER_TYPES = List.of(EnumMemorialType.CROSS,
            EnumMemorialType.OBELISK, EnumMemorialType.CELTIC_CROSS, EnumMemorialType.STEVE, EnumMemorialType.ANGEL);

    @Override
    public MapCodec<MemorialStructureProcessor> codec() {
        return CODEC;
    }

    @Override
    public boolean evaluatesEntirePieceState() {
        // Adjacent chunks need the same base marker to reconstruct the parts on their side.
        return true;
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor accessor, BlockPos origin,
            BlockPos reference, List<StructureBlockInfo> original, List<StructureBlockInfo> blocks,
            StructurePlaceSettings settings) {
        if (!(accessor instanceof WorldGenLevel level)) {
            return blocks;
        }
        var result = new ArrayList<StructureBlockInfo>(blocks.size());
        var parts = new ArrayList<StructureBlockInfo>();
        for (var block : blocks) {
            if (block.state().getBlock() instanceof Memorial marker) {
                var pos = block.pos();
                var random = RandomSource.create(level.getSeed())
                        .forkPositional()
                        .at(pos);
                var type = selectType(random);
                var memorial = GSEBlocks.MEMORIALS.stream()
                        .map(holder -> holder.get())
                        .filter(candidate -> candidate.type == type && candidate.material == marker.material)
                        .findFirst()
                        .orElse(marker);
                var facing = block.state()
                        .getValue(BlockStateProperties.HORIZONTAL_FACING);
                var state = memorial.defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
                // TODO Generate a memorial inscription. Leave the block entity blank for now.
                result.add(new StructureBlockInfo(pos, state, null));
                // Vanilla rotates states after processing, but positions are already in world space.
                var direction = settings.getRotation()
                        .rotate(facing);
                for (var part : memorial.type.parts) {
                    var target = pos.offset(part.offset(direction));
                    parts.add(new StructureBlockInfo(target, memorial.partState(part, facing), null));
                }
            } else {
                result.add(block);
            }
        }
        // The template clears the entire plot. Place the parts after those air blocks.
        result.addAll(parts);
        return result;
    }

    private static EnumMemorialType selectType(RandomSource random) {
        return switch (GraveGenerationHelper.getRandomGraveType(random)) {
            case VILLAGERS_GRAVES -> EnumMemorialType.VILLAGER;
            case DOGS_GRAVES -> EnumMemorialType.DOG;
            case CATS_GRAVES -> EnumMemorialType.CAT;
            default -> PLAYER_TYPES.get(random.nextInt(PLAYER_TYPES.size()));
        };
    }
}
