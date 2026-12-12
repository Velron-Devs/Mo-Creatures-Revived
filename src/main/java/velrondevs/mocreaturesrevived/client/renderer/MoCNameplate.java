package velrondevs.mocreaturesrevived.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import velrondevs.mocreaturesrevived.config.MoCConfig;

/** Barra de vida y nombre de mascota sobre los animales. */
public final class MoCNameplate {

    private static final float SCALE = 0.01666667F * 1.6F;
    private static final float RANGE = 16.0F;

    private MoCNameplate() {
    }

    public static void render(LivingEntity entity, String petName, int yOffset, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() == null || entity.distanceTo(minecraft.getCameraEntity()) >= RANGE) {
            return;
        }
        boolean showName = MoCConfig.getDisplayPetName() && !petName.isEmpty();
        boolean showHealth = MoCConfig.getDisplayPetHealth();
        if (!showName && !showHealth) {
            return;
        }
        int yOff = yOffset;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.1F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-minecraft.gameRenderer.getMainCamera().getYRot()));
        poseStack.scale(-SCALE, -SCALE, SCALE);
        Matrix4f pose = poseStack.last().pose();

        if (showHealth) {
            if (!showName) {
                yOff += 8;
            }
            float width = 40.0F * (entity.getHealth() / entity.getMaxHealth());
            VertexConsumer consumer = buffer.getBuffer(RenderType.textBackground());
            quad(consumer, pose, -20.0F + width, 20.0F, yOff - 10, yOff - 6, 0xFFB20000, packedLight);
            quad(consumer, pose, -20.0F, width - 20.0F, yOff - 10, yOff - 6, 0xFF00B200, packedLight);
        }
        if (showName) {
            Font font = minecraft.font;
            int half = font.width(petName) / 2;
            VertexConsumer consumer = buffer.getBuffer(RenderType.textBackgroundSeeThrough());
            quad(consumer, pose, -half - 1, half + 1, yOff - 1, yOff + 8, 0x40000000, packedLight);
            font.drawInBatch(petName, -half, yOff, 0x20FFFFFF, false, pose, buffer, Font.DisplayMode.SEE_THROUGH, 0, packedLight);
            font.drawInBatch(petName, -half, yOff, -1, false, pose, buffer, Font.DisplayMode.NORMAL, 0, packedLight);
        }
        poseStack.popPose();
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, float x0, float x1, float y0, float y1, int color, int light) {
        consumer.addVertex(pose, x0, y0, 0.0F).setColor(color).setLight(light);
        consumer.addVertex(pose, x0, y1, 0.0F).setColor(color).setLight(light);
        consumer.addVertex(pose, x1, y1, 0.0F).setColor(color).setLight(light);
        consumer.addVertex(pose, x1, y0, 0.0F).setColor(color).setLight(light);
    }
}
