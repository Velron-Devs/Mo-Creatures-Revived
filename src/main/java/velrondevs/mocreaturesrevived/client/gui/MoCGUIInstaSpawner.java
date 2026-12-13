package velrondevs.mocreaturesrevived.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import velrondevs.mocreaturesrevived.network.message.MoCMessageInstaSpawn;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import java.util.Comparator;

/** Insta-Spawner: elegir criatura y cantidad y pedir al servidor que las genere. */
public class MoCGUIInstaSpawner extends Screen {

    private final Screen parent;
    private CreatureList list;
    private ExtendedSlider numberToSpawn;

    public MoCGUIInstaSpawner(Screen parent) {
        super(Component.translatable("gui.mocreaturesrevived.instaspawner"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.list = addRenderableWidget(new CreatureList(this.height - 112));
        MoCEntityTypes.ENTITY_TYPES.getEntries().stream()
                .map(holder -> (EntityType<?>) holder.get())
                .sorted(Comparator.comparing((EntityType<?> type) -> type.getDescription().getString()))
                .forEach(type -> this.list.add(type));
        this.numberToSpawn = addRenderableWidget(new ExtendedSlider(this.width / 2 - 100, this.height - 72, 200, 20,
                Component.translatable("gui.mocreaturesrevived.number_to_spawn").append(": "), Component.empty(),
                1, 10, 3, 1, 0, true));
        addRenderableWidget(Button.builder(Component.translatable("gui.mocreaturesrevived.perform_spawn"), button -> spawn())
                .bounds(this.width / 2 - 154, this.height - 40, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> onClose())
                .bounds(this.width / 2 + 4, this.height - 40, 150, 20).build());
    }

    private void spawn() {
        CreatureList.Entry selected = this.list.getSelected();
        if (selected != null) {
            ClientPacketDistributor.sendToServer(new MoCMessageInstaSpawn(BuiltInRegistries.ENTITY_TYPE.getId(selected.type),
                    this.numberToSpawn.getValueInt()));
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
    }

    private class CreatureList extends ObjectSelectionList<CreatureList.Entry> {

        CreatureList(int height) {
            super(MoCGUIInstaSpawner.this.minecraft, MoCGUIInstaSpawner.this.width, height, 28, 14);
        }

        void add(EntityType<?> type) {
            addEntry(new Entry(type));
        }

        private class Entry extends ObjectSelectionList.Entry<Entry> {

            private final EntityType<?> type;

            Entry(EntityType<?> type) {
                this.type = type;
            }

            @Override
            public Component getNarration() {
                return this.type.getDescription();
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
                graphics.centeredText(MoCGUIInstaSpawner.this.font, this.type.getDescription(), getContentXMiddle(),
                        getContentY() + 1, 0xFFFFFFFF);
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
                CreatureList.this.setSelected(this);
                return true;
            }
        }
    }
}
