package nightkosh.gravestone_extended.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import nightkosh.gravestone.core.event.GSMessages;
import nightkosh.gravestone.packet.ChiselMessageToServer;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class MemorialChiselScreen extends Screen {


    private static final int FIELD_WIDTH = 260;
    private static final int FIELD_HEIGHT = 112;
    private final MemorialBlockEntity memorial;
    private String draft = "";

    private MemorialChiselScreen(MemorialBlockEntity memorial) {
        super(Component.translatable("gui.gravestone.chisel.title"));
        this.memorial = memorial;
    }

    public static void open(MemorialBlockEntity memorial) {
        Minecraft.getInstance()
                .setScreenAndShow(new MemorialChiselScreen(memorial));
    }

    @Override
    protected void init() {
        int left = (width - FIELD_WIDTH) / 2;
        int top = (height - FIELD_HEIGHT) / 2;
        var field = MultiLineEditBox.builder()
                .setX(left)
                .setY(top)
                .build(font, FIELD_WIDTH, FIELD_HEIGHT, title);
        field.setCharacterLimit(MemorialBlockEntity.MAX_LENGTH);
        field.setValue(draft);
        field.setValueListener(value -> draft = value);
        addRenderableWidget(field);
        // Keep Enter in the editor. Only the Done button submits the inscription.
        setInitialFocus(field);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> submit())
                .bounds(left, top + FIELD_HEIGHT + 16, 125, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(left + 135, top + FIELD_HEIGHT + 16, 125, 20)
                .build());
    }

    private void submit() {
        if (!draft.isBlank()) {
            var pos = memorial.getBlockPos();
            var message = new ChiselMessageToServer(pos.getX(), pos.getY(), pos.getZ(), draft);
            GSMessages.sendToServer(message);
            onClose();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, (height - FIELD_HEIGHT) / 2 - 18, 0xFFFFFFFF);
    }
}
