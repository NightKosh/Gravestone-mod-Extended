package nightkosh.gravestone_extended.core.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.worldgen.GraveNames;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = GSEModInfo.ID)
public final class GSEServerReloadListeners {

    @SubscribeEvent
    public static void register(AddServerReloadListenersEvent event) throws IllegalArgumentException {
        if (GSEConfigs.DEBUG_MODE.get()) {
            LOGGER.info("AddServerReloadListenersEvent event triggered ");
        }
        event.addRetainedListener(GraveNames.LISTENER_KEY, new GraveNames());
    }

}
