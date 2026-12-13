package nightkosh.gravestone_extended.renderer.block;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import nightkosh.gravestone_extended.block_entity.HauntedChestBlockEntity;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class HauntedChestRenderer extends ChestRenderer<HauntedChestBlockEntity> {

    public HauntedChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

}
