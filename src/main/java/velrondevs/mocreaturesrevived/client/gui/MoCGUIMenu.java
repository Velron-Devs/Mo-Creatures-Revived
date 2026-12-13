package velrondevs.mocreaturesrevived.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Menú de la tecla del mod: sustituye a la pantalla principal de guiapi. */
public class MoCGUIMenu extends Screen {

    public MoCGUIMenu() {
        super(Component.translatable("gui.mocreaturesrevived.menu"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 100;
        int top = this.height / 4 + 24;
        addRenderableWidget(Button.builder(Component.translatable("gui.mocreaturesrevived.settings"),
                button -> ModList.get().getModContainerById(MoCreaturesRevived.MOD_ID)
                        .ifPresent(container -> this.minecraft.gui.setScreen(new ConfigurationScreen(container, this))))
                .bounds(left, top, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.mocreaturesrevived.instaspawner"),
                button -> this.minecraft.gui.setScreen(new MoCGUIInstaSpawner(this)))
                .bounds(left, top + 24, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(left, top + 72, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.centeredText(this.font, this.title, this.width / 2, this.height / 4, 0xFFFFFFFF);
    }
}
