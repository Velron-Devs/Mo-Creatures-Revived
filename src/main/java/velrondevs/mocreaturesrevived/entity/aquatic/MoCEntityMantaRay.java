package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;

public class MoCEntityMantaRay extends MoCEntityRay {

    public MoCEntityMantaRay(EntityType<? extends MoCEntityMantaRay> type, Level level) {
        super(type, level);
        setEdad(80 + this.random.nextInt(100));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes().add(Attributes.MAX_HEALTH, 20D);
    }

    @Override
    public int getMaxEdad() {
        return 180;
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/mantray.png");
    }

    @Override
    public boolean isMantaRay() {
        return true;
    }
}
