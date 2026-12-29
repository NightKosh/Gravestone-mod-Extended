package nightkosh.gravestone_extended.item.armor.phantom_diver;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.Costume;
import nightkosh.gravestone_extended.helper.TimeHelper;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class DivingChestplate extends Item {

    public DivingChestplate() {
        super(Costume.DIVING.properties(ArmorType.CHESTPLATE)
                .rarity(Rarity.EPIC));
    }

    @Override
    public void inventoryTick(@Nonnull ItemStack stack, @Nonnull ServerLevel level,
                              @Nonnull Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (slot == EquipmentSlot.CHEST && entity instanceof Player player &&
                player.tickCount % TimeHelper.SECONDS_1 == 0 && player.isUnderWater()) {
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, TimeHelper.SECONDS_5,
                    0, true, false, true));
        }
    }

    @Override
    public void appendHoverText(
            @Nonnull ItemStack stack, @Nonnull Item.TooltipContext context,
            @Nonnull TooltipDisplay tooltipDisplay, @Nonnull Consumer<Component> consumer,
            @Nonnull TooltipFlag flag) {
        consumer.accept(Component.translatable("item.gravestone_extended.diving_chestplate.tooltip"));

        super.appendHoverText(stack, context, tooltipDisplay, consumer, flag);
    }

}
