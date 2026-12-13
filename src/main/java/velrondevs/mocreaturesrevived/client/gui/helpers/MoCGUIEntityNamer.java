package velrondevs.mocreaturesrevived.client.gui.helpers;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import velrondevs.mocreaturesrevived.client.renderer.texture.MoCTextures;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.network.message.MoCMessageUpdatePetName;

/** Pantalla para poner nombre a una mascota. */
public class MoCGUIEntityNamer extends Screen {

    private static final Identifier TEXTURE_MOCNAME = MoCTextures.gui("mocname.png");
    private static final int MAX_NAME_LENGTH = 15;
    private static final int X_SIZE = 256;
    private static final int Y_SIZE = 181;

    private final IMoCEntity namedEntity;
    private String nameToSet;

    public MoCGUIEntityNamer(IMoCEntity entity, String name) {
        super(Component.translatable("gui.mocreaturesrevived.name_pet"));
        this.namedEntity = entity;
        this.nameToSet = name == null ? "" : name;
    }

    /** Abre la pantalla para la entidad indicada (usado al recibir MoCMessageNameGUI). */
    public static void open(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.level.getEntity(entityId) instanceof IMoCEntity entity) {
            minecraft.gui.setScreen(new MoCGUIEntityNamer(entity, entity.getPetName()));
        }
    }

    @Override
    protected void init() {
        // SDL solo entrega charTyped mientras la entrada de texto está activada
        this.minecraft.textInputManager().startTextInput(this);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (!this.nameToSet.isEmpty()) {
                updateName();
            }
        }).bounds((this.width / 2) - 100, (this.height / 4) + 120, 200, 20).build());
    }

    private void updateName() {
        this.namedEntity.setPetName(this.nameToSet);
        ClientPacketDistributor.sendToServer(new MoCMessageUpdatePetName(((Entity) this.namedEntity).getId(), this.nameToSet));
        onClose();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_MOCNAME, (this.width - X_SIZE) / 2, (this.height - (Y_SIZE + 16)) / 2,
                0.0F, 0.0F, X_SIZE, Y_SIZE, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 100, 0xFFFFFFFF);
        graphics.centeredText(this.font, this.nameToSet, this.width / 2, 120, 0xFFFFFFFF);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            updateName();
            return true;
        }
        if (event.key() == InputConstants.KEY_BACKSPACE) {
            if (!this.nameToSet.isEmpty()) {
                this.nameToSet = this.nameToSet.substring(0, this.nameToSet.length() - 1);
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (event.isAllowedChatCharacter() && this.nameToSet.length() < MAX_NAME_LENGTH) {
            this.nameToSet = this.nameToSet + event.codepointAsString();
            return true;
        }
        return false;
    }

    @Override
    public void removed() {
        this.minecraft.textInputManager().stopTextInput(this);
        if (this.namedEntity instanceof IMoCTameable tameable) {
            tameable.playTameEffect(true);
        }
    }
}
