package nightkosh.gravestone_extended.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.helper.CemeteryHelper;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class CemeteryKey extends Item {

    private static final String OWNER = "CemeteryOwner";
    private static final String MESSAGE = "message.gravestone_extended.cemetery_key.";
    private final boolean shared;

    public CemeteryKey(ResourceKey<Item> id, boolean shared) {
        super(new Properties()
                .setId(id)
                .stacksTo(1)
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
        this.shared = shared;
    }

    public InteractionResult bind(ItemStack stack, ServerLevel level, BlockPos pos, Player player) {
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof Memorial memorial)) {
            return InteractionResult.FAIL;
        }
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        var owner = player.getStringUUID();
        if (shared && !player.permissions().hasPermission(Permissions.COMMANDS_ADMIN)) {
            player.sendSystemMessage(Component.translatable(MESSAGE + "admin"));
            return InteractionResult.FAIL;
        }
        if (!shared) {
            if (!owner.equals(tag.getStringOr(OWNER, owner))) {
                player.sendSystemMessage(Component.translatable(MESSAGE + "denied"));
                return InteractionResult.FAIL;
            }
            tag.putString(OWNER, owner);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(MESSAGE + "owner", player.getName()))));
        }
        boolean pets = CemeteryHelper.isPet(memorial);
        CemeteryHelper.bind(level, pos, pets, shared ? null : owner);
        String scope = shared ? "server" : "player";
        String suffix = pets ? ".pet" : "";
        player.sendSystemMessage(Component.translatable(MESSAGE + scope + suffix));
        return InteractionResult.SUCCESS;
    }
}
