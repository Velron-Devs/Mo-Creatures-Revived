package velrondevs.mocreaturesrevived.client.gui.helpers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import velrondevs.mocreaturesrevived.client.renderer.texture.MoCTextures;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.network.message.MoCMessageUpdatePetName;

/** Pantalla para poner nombre a una mascota. */
public class MoCGUIEntityNamer extends Screen {

    private static final ResourceLocation TEXTURE_MOCNAME = MoCTextures.gui("mocname.png");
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
            minecraft.setScreen(new MoCGUIEntityNamer(entity, entity.getPetName()));
        }
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (!this.nameToSet.isEmpty()) {
                updateName();
            }
        }).bounds((this.width / 2) - 100, (this.height / 4) + 120, 200, 20).build());
    }

    private void updateName() {
        this.namedEntity.setPetName(this.nameToSet);
        PacketDistributor.sendToServer(new MoCMessageUpdatePetName(((Entity) this.namedEntity).getId(), this.nameToSet));
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(TEXTURE_MOCNAME, (this.width - X_SIZE) / 2, (this.height - (Y_SIZE + 16)) / 2, 0, 0, X_SIZE, Y_SIZE);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 100, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, this.nameToSet, this.width / 2, 120, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            updateName();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (!this.nameToSet.isEmpty()) {
                this.nameToSet = this.nameToSet.substring(0, this.nameToSet.length() - 1);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (StringUtil.isAllowedChatCharacter(codePoint) && this.nameToSet.length() < MAX_NAME_LENGTH) {
            this.nameToSet = this.nameToSet + codePoint;
            return true;
        }
        return false;
    }

    @Override
    public void removed() {
        if (this.namedEntity instanceof IMoCTameable tameable) {
            tameable.playTameEffect(true);
        }
    }
}
