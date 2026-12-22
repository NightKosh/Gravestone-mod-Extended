package nightkosh.gravestone_extended.renderer.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import nightkosh.gravestone_extended.core.GSEItems;
import org.jspecify.annotations.Nullable;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record SlimeChunkPulse() implements RangeSelectItemModelProperty {

    public static final MapCodec<SlimeChunkPulse> MAP_CODEC = MapCodec.unit(new SlimeChunkPulse());
    private static final int TICKS_PER_FRAME = 2;
    private static final int PEAK_FRAME = 4;

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        if (owner instanceof Player player && player.getData(GSEItems.IN_SLIME_CHUNK)) {
            long frame = player.level()
                    .getGameTime() / TICKS_PER_FRAME % (2 * PEAK_FRAME);
            return PEAK_FRAME - Math.abs(PEAK_FRAME - frame);
        }
        return 0;
    }

    @Override
    public MapCodec<SlimeChunkPulse> type() {
        return MAP_CODEC;
    }
}
