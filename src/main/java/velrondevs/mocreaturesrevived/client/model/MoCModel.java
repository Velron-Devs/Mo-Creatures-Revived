package velrondevs.mocreaturesrevived.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;

import java.util.function.Function;

/**
 * Base de los modelos portados de 1.12.2. Conserva la firma antigua de render(entidad, f, f1, f2, f3, f4, f5)
 * y ofrece los equivalentes de las llamadas GL que usaban los modelos.
 */
public abstract class MoCModel<T extends Entity> extends EntityModel<T> {

    private static final float PIXEL_SCALE = 0.0625F;

    public int textureWidth = 64;
    public int textureHeight = 32;
    /** Progreso del golpe (antiguo swingProgress de ModelBase). */
    public float swingProgress;
    public boolean isRiding;
    public boolean isChild;

    private T entity;
    private float limbSwing;
    private float limbSwingAmount;
    private float ageInTicks;
    private float netHeadYaw;
    private float headPitch;

    private PoseStack poseStack;
    private VertexConsumer buffer;
    private int packedLight;
    private int packedOverlay;
    private int baseColor = -1;
    private int currentColor = -1;

    protected MoCModel() {
        super();
    }

    protected MoCModel(Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.entity = entity;
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        this.ageInTicks = ageInTicks;
        this.netHeadYaw = netHeadYaw;
        this.headPitch = headPitch;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (this.entity == null) {
            return;
        }
        this.poseStack = poseStack;
        this.buffer = buffer;
        this.packedLight = packedLight;
        this.packedOverlay = packedOverlay;
        this.baseColor = color;
        this.currentColor = -1;
        this.swingProgress = this.attackTime;
        this.isRiding = this.riding;
        this.isChild = this.young;

        poseStack.pushPose();
        render(this.entity, this.limbSwing, this.limbSwingAmount, this.ageInTicks, this.netHeadYaw, this.headPitch, PIXEL_SCALE);
        poseStack.popPose();
        this.poseStack = null;
        this.buffer = null;
    }

    /** Antiguo ModelBase.render; cada modelo dibuja aquí sus piezas. */
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
    }

    void renderPart(MoCModelPart part, float scale) {
        if (this.poseStack == null) {
            return;
        }
        int color = FastColor.ARGB32.multiply(this.baseColor, this.currentColor);
        if (scale == PIXEL_SCALE) {
            part.draw(this.poseStack, this.buffer, this.packedLight, this.packedOverlay, color);
        } else {
            float factor = scale / PIXEL_SCALE;
            this.poseStack.pushPose();
            this.poseStack.scale(factor, factor, factor);
            part.draw(this.poseStack, this.buffer, this.packedLight, this.packedOverlay, color);
            this.poseStack.popPose();
        }
    }

    protected void glPushMatrix() {
        this.poseStack.pushPose();
    }

    protected void glPopMatrix() {
        this.poseStack.popPose();
    }

    protected void glTranslatef(float x, float y, float z) {
        this.poseStack.translate(x, y, z);
    }

    protected void glScalef(float x, float y, float z) {
        this.poseStack.scale(x, y, z);
    }

    protected void glRotatef(float degrees, float x, float y, float z) {
        float length = Mth.sqrt(x * x + y * y + z * z);
        if (length == 0.0F) {
            return;
        }
        this.poseStack.mulPose(new Quaternionf().rotationAxis(degrees * Mth.DEG_TO_RAD, x / length, y / length, z / length));
    }

    /** Antiguo glColor4f: tiñe las piezas que se dibujen a continuación (la transparencia requiere un RenderType translúcido). */
    protected void glColor4f(float red, float green, float blue, float alpha) {
        this.currentColor = FastColor.ARGB32.colorFromFloat(Mth.clamp(alpha, 0.0F, 1.0F), Mth.clamp(red, 0.0F, 1.0F),
                Mth.clamp(green, 0.0F, 1.0F), Mth.clamp(blue, 0.0F, 1.0F));
    }

    /** Antiguo glDisable(GL_BLEND): se recupera el color normal. */
    protected void glResetColor() {
        this.currentColor = -1;
    }
}
