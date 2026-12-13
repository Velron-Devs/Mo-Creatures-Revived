package velrondevs.mocreaturesrevived.client.renderer.state;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

/**
 * Estado de render de las criaturas: guarda la propia entidad (los modelos portados leen de ella) y los
 * valores de animación que vanilla no trae.
 */
public class MoCRenderState extends LivingEntityRenderState {

    public LivingEntity entity;
    /** Tercer parámetro de animación de los modelos (ticks de vida, o el aleteo en las aves). */
    public float bob;
    public float attackTime;
    public boolean riding;
    /** Solo lo rellena el hombre lobo, para su forma humana. */
    public HumanoidRenderState humanoid;
}
