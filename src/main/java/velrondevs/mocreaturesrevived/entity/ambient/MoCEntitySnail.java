package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAmbient;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;

public class MoCEntitySnail extends MoCEntityAmbient {

    private static final EntityDataAccessor<Boolean> IS_HIDING = SynchedEntityData.defineId(MoCEntitySnail.class, EntityDataSerializers.BOOLEAN);

    public MoCEntitySnail(EntityType<? extends MoCEntitySnail> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EntityAIWanderMoC2(this, 0.8D));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_HIDING, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAmbient.createAttributes()
                .add(Attributes.MAX_HEALTH, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.10D);
    }

    @Override
    public boolean isMovementCeased() {
        return getIsHiding();
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(6) + 1);
        }
    }

    @Override
    public ResourceLocation getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "snailb.png";
            case 3 -> "snailc.png";
            case 4 -> "snaild.png";
            case 5 -> "snaile.png";
            case 6 -> "snailf.png";
            default -> "snaila.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public boolean getIsHiding() {
        return this.entityData.get(IS_HIDING);
    }

    public void setIsHiding(boolean flag) {
        this.entityData.set(IS_HIDING, flag);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide) {
            LivingEntity boogey = getBoogey(3D);
            if (boogey != null && boogey.getBbHeight() > 0.5F && boogey.getBbWidth() > 0.5F && hasLineOfSight(boogey)) {
                if (!getIsHiding()) {
                    setIsHiding(true);
                }
                this.getNavigation().stop();
            } else {
                setIsHiding(false);
            }
            // los caracoles sin concha no se esconden
            if (getIsHiding() && this.getTypeMoC() > 4) {
                setIsHiding(false);
            }
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (getIsHiding()) {
            this.setYRot(this.yRotO);
            this.yBodyRot = this.yRotO;
            this.yBodyRotO = this.yRotO;
        }
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision;
    }

    public boolean climbing() {
        return !this.onGround() && onClimbable();
    }

    @Override
    public void jumpFromGround() {
    }
}
