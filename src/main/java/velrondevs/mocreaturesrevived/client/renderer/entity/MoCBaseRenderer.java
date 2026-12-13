package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

/**
 * Base de los renderers de criaturas: rellena el {@link MoCRenderState}, mantiene las firmas con la entidad
 * ({@code scale}, {@code getTextureLocation}) y dibuja el cuerpo pieza a pieza desde una capa.
 */
public class MoCBaseRenderer<T extends Mob, M extends MoCModel<T>> extends MobRenderer<T, MoCRenderState, M> {

    public MoCBaseRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
        addLayer(new BodyLayer(this));
    }

    @Override
    public MoCRenderState createRenderState() {
        return new MoCRenderState();
    }

    @Override
    public void extractRenderState(T entity, MoCRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entity = entity;
        state.attackTime = entity.getAttackAnim(partialTicks);
        state.riding = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        state.bob = getBob(entity, partialTicks);
    }

    /** Tercer parámetro de animación del modelo. */
    protected float getBob(T entity, float partialTicks) {
        return entity.tickCount + partialTicks;
    }

    @SuppressWarnings("unchecked")
    protected T entityOf(MoCRenderState state) {
        return (T) state.entity;
    }

    @Override
    public Identifier getTextureLocation(MoCRenderState state) {
        return getTextureLocation(entityOf(state));
    }

    public Identifier getTextureLocation(T entity) {
        return ((IMoCEntity) entity).getTexture();
    }

    @Override
    protected void scale(MoCRenderState state, PoseStack poseStack) {
        scale(entityOf(state), poseStack, state.partialTick);
    }

    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
    }

    /** El modelo de vanilla está vacío: el cuerpo lo dibuja {@link BodyLayer}. */
    @Override
    protected RenderType getRenderType(MoCRenderState state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
        return null;
    }

    private void submitBody(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        boolean visible = isBodyVisible(state);
        boolean transparent = !visible && !state.isInvisibleToPlayer;
        Identifier texture = getTextureLocation(state);
        RenderType renderType;
        if (transparent) {
            renderType = RenderTypes.entityTranslucentCullItemTarget(texture);
        } else if (visible) {
            renderType = getModel().renderType(texture);
        } else if (state.appearsGlowing()) {
            renderType = RenderTypes.outline(texture);
        } else {
            return;
        }
        int overlay = LivingEntityRenderer.getOverlayCoords(state, getWhiteOverlayProgress(state));
        getModel().submit(state, poseStack, collector, renderType, lightCoords, overlay,
                transparent ? 654311423 : -1, state.outlineColor);
    }

    private class BodyLayer extends RenderLayer<MoCRenderState, M> {

        BodyLayer(RenderLayerParent<MoCRenderState, M> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, MoCRenderState state,
                           float yRot, float xRot) {
            submitBody(state, poseStack, collector, lightCoords);
        }
    }
}
