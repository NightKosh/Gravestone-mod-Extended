package nightkosh.gravestone_extended.renderer.block;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone_extended.block.memorial.MemorialPartBlock;
import nightkosh.gravestone_extended.core.GSEBlocks;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Gravestone mod - Extended
 * Keeps the part's geometry while using the memorial material for block particles.
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class MemorialPartModel extends DelegateBlockStateModel {
    private final Material.Baked particle;

    private MemorialPartModel(BlockStateModel model, Material.Baked particle) {
        super(model);
        this.particle = particle;
    }

    public static void applyParticleMaterials(ModelBakery.BakingResult result) {
        // Share wrappers across equivalent states, but never across resource reloads.
        var cache = new EnumMap<EnumGraveMaterial, Map<BlockStateModel, MemorialPartModel>>(EnumGraveMaterial.class);
        var models = result.blockStateModels();
        var states = GSEBlocks.MEMORIAL_PART.get()
                .getStateDefinition()
                .getPossibleStates();
        for (var state : states) {
            var material = state.getValue(MemorialPartBlock.MATERIAL);
            var source = material.getBlock()
                    .defaultBlockState();
            var particle = result.getBlockStateModel(source)
                    .particleMaterial();
            var model = result.getBlockStateModel(state);
            if (!particle.equals(model.particleMaterial())) {
                var replacement = cache.computeIfAbsent(material, key -> new IdentityHashMap<>())
                        .computeIfAbsent(model, key -> new MemorialPartModel(key, particle));
                models.put(state, replacement);
            }
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return particle;
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return particle;
    }
}
