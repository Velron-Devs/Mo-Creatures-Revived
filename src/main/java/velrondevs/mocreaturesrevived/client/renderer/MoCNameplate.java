package velrondevs.mocreaturesrevived.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import velrondevs.mocreaturesrevived.config.MoCConfig;

/** Barra de vida y nombre de mascota sobre los animales. */
public final class MoCNameplate {

    private static final float SCALE = 0.01666667F * 1.6F;
    private static final float RANGE = 16.0F;

    private MoCNameplate() {
    }

    public static void submit(LivingEntity entity, String petName, int yOffset, PoseStack poseStack,
                              SubmitNodeCollector collector, float cameraYaw, int packedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() == null || entity.distanceTo(minecraft.getCameraEntity()) >= RANGE) {
            return;
        }
        boolean showName = MoCConfig.getDisplayPetName() && !petName.isEmpty();
        boolean showHealth = MoCConfig.getDisplayPetHealth();
        if (!showName && !showHealth) {
            return;
        }
        int yOff = !showName ? yOffset + 8 : yOffset;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.1F, 0.0F);
        poseStack.rotate(Axis.YP.rotationDegrees(-cameraYaw));
        poseStack.scale(-SCALE, -SCALE, SCALE);
        if (showHealth) {
            float width = 40.0F * (entity.getHealth() / entity.getMaxHealth());
            collector.submitTextBackground(poseStack, -20.0F + width, yOff - 10, 20.0F, yOff - 6, 0xFFB20000,
                    Font.DisplayMode.NORMAL, packedLight);
            collector.submitTextBackground(poseStack, -20.0F, yOff - 10, width - 20.0F, yOff - 6, 0xFF00B200,
                    Font.DisplayMode.NORMAL, packedLight);
        }
        if (showName) {
            Font font = minecraft.font;
            int half = font.width(petName) / 2;
            collector.submitTextBackground(poseStack, -half - 1, yOff - 1, half + 1, yOff + 8, 0x40000000,
                    Font.DisplayMode.SEE_THROUGH, packedLight);
            collector.submitText(poseStack, -half, yOff, Component.literal(petName).getVisualOrderText(), false,
                    Font.DisplayMode.SEE_THROUGH, packedLight, 0x20FFFFFF, 0, 0);
            collector.submitText(poseStack, -half, yOff, Component.literal(petName).getVisualOrderText(), false,
                    Font.DisplayMode.NORMAL, packedLight, -1, 0, 0);
        }
        poseStack.popPose();
    }
}
