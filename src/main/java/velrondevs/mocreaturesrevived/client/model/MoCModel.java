package velrondevs.mocreaturesrevived.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Base de los modelos portados de 1.12.2. Conserva la firma antigua de render(entidad, f, f1, f2, f3, f4, f5)
 * y ofrece los equivalentes de las llamadas GL que usaban los modelos.
 * <p>
 * La raíz de vanilla está vacía: cada pieza se envía por separado al {@link SubmitNodeCollector} desde
 * {@link #submit}, con la pose que tenga la pila en ese momento.
 */
public abstract class MoCModel<T extends Entity> extends EntityModel<MoCRenderState> {

    private static final float PIXEL_SCALE = 0.0625F;

    public int textureWidth = 64;
    public int textureHeight = 32;
    /** Progreso del golpe (antiguo swingProgress de ModelBase). */
    public float swingProgress;
    public boolean isRiding;
    public boolean isChild;

    private PoseStack poseStack;
    private SubmitNodeCollector collector;
    private RenderType submitRenderType;
    private int packedLight;
    private int packedOverlay;
    private int outlineColor;
    private int baseColor = -1;
    private int currentColor = -1;

    protected MoCModel() {
        this(RenderTypes::entityCutout);
    }

    protected MoCModel(Function<Identifier, RenderType> renderType) {
        super(new ModelPart(List.of(), Map.of()), renderType);
    }

    /** Dibuja el modelo completo para la criatura del estado, teñido con {@code color}. */
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType,
                       int packedLight, int packedOverlay, int color, int outlineColor) {
        this.poseStack = poseStack;
        this.collector = collector;
        this.submitRenderType = renderType;
        this.packedLight = packedLight;
        this.packedOverlay = packedOverlay;
        this.outlineColor = outlineColor;
        this.baseColor = color;
        this.currentColor = -1;
        this.swingProgress = state.attackTime;
        this.isRiding = state.riding;
        this.isChild = state.isBaby;

        poseStack.pushPose();
        render(state.entity, state.walkAnimationPos, state.walkAnimationSpeed, state.bob, state.yRot, state.xRot, PIXEL_SCALE);
        poseStack.popPose();
        this.poseStack = null;
        this.collector = null;
        this.submitRenderType = null;
    }

    /** Antiguo ModelBase.render; cada modelo dibuja aquí sus piezas. */
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
    }

    void renderPart(MoCModelPart part, float scale) {
        if (this.poseStack == null) {
            return;
        }
        int color = ARGB.multiply(this.baseColor, this.currentColor);
        if (scale == PIXEL_SCALE) {
            part.draw(this.poseStack, this, color);
        } else {
            float factor = scale / PIXEL_SCALE;
            this.poseStack.pushPose();
            this.poseStack.scale(factor, factor, factor);
            part.draw(this.poseStack, this, color);
            this.poseStack.popPose();
        }
    }

    /** Envía una pieza ya posada; la pose actual de la pila se copia en el envío. */
    void submitPart(ModelPart part, int color) {
        this.collector.submitModelPart(part, this.poseStack, this.submitRenderType, this.packedLight, this.packedOverlay,
                null, false, false, color, null, this.outlineColor);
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
        this.currentColor = ARGB.colorFromFloat(Mth.clamp(alpha, 0.0F, 1.0F), Mth.clamp(red, 0.0F, 1.0F),
                Mth.clamp(green, 0.0F, 1.0F), Mth.clamp(blue, 0.0F, 1.0F));
    }

    /** Antiguo glDisable(GL_BLEND): se recupera el color normal. */
    protected void glResetColor() {
        this.currentColor = -1;
    }
}
