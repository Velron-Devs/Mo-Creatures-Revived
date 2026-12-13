package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class MoCEntityFlameWraith extends MoCEntityWraith {

    protected int burningTime;

    public MoCEntityFlameWraith(EntityType<? extends MoCEntityFlameWraith> type, Level level) {
        super(type, level);
        this.texture = "flamewraith.png";
        this.burningTime = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityWraith.createAttributes().add(Attributes.MAX_HEALTH, 15.0D);
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide() && this.level().isBrightOutside()) {
            float f = this.getLightLevelDependentMagicValue();
            if (f > 0.5F && this.level().canSeeSky(this.blockPosition())
                    && this.random.nextFloat() * 30F < (f - 0.4F) * 2.0F) {
                this.setHealth(getHealth() - 2);
            }
        }
        super.aiStep();
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag && !this.level().isClientSide() && !this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
            target.igniteForSeconds(this.burningTime);
        }
        return flag;
    }

    // Llamaradas visuales intermitentes.
    @Override
    public boolean isOnFire() {
        return this.random.nextInt(100) == 0;
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return false;
    }
}
