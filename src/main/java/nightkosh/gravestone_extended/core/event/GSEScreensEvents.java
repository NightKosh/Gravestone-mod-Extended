package nightkosh.gravestone_extended.core.event;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import nightkosh.gravestone_extended.core.GSEMenus;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.gui.AAltarScreen;
import nightkosh.gravestone_extended.gui.ResurrectionScreen;
import nightkosh.gravestone_extended.gui.DisenchantmentScreen;
import nightkosh.gravestone_extended.gui.EnchantmentScreen;
import nightkosh.gravestone_extended.gui.container.AAltarContainerMenu;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = GSEModInfo.ID, value = Dist.CLIENT)
public class GSEScreensEvents {

    @SubscribeEvent
    public static void clientSetup(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            helper.register(
                    GSEMenus.ALTAR_RESURRECTION.getId(),
                    (MenuScreens.ScreenConstructor<AAltarContainerMenu, AAltarScreen>) ResurrectionScreen::new
            );
            helper.register(
                    GSEMenus.ALTAR_DISENCHANTMENT.getId(),
                    (MenuScreens.ScreenConstructor<AAltarContainerMenu, AAltarScreen>) DisenchantmentScreen::new
            );
            helper.register(
                    GSEMenus.ALTAR_ENCHANTMENT.getId(),
                    (MenuScreens.ScreenConstructor<AAltarContainerMenu, AAltarScreen>) EnchantmentScreen::new
            );
        });
    }

}
