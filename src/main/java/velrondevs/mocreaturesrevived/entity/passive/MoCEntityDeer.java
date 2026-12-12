package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityDeer extends MoCEntityTameableAnimal {

    private static final double AI_SPEED = 1.1D;
    private int readyToJumpTimer;

    public MoCEntityDeer(EntityType<? extends MoCEntityDeer> type, Level level) {
        super(type, level);
        setEdad(75);
        setAdult(true);
        setTamed(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EntityAIFleeFromEntityMoC(this,
                entity -> !(entity instanceof MoCEntityDeer) && (entity.getBbHeight() > 0.8F || entity.getBbWidth() > 0.8F),
                6.0F, AI_SPEED, AI_SPEED * 1.2D));
        this.goalSelector.addGoal(2, new PanicGoal(this, AI_SPEED * 1.2D));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, AI_SPEED));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, AI_SPEED));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int i = this.random.nextInt(100);
            if (i <= 20) {
                setTypeMoC(1);
            } else if (i <= 70) {
                setTypeMoC(2);
            } else {
                setAdult(false);
                setTypeMoC(3);
            }
        }
    }

    @Override
    public ResourceLocation getTexture() {
        String name;
        switch (getTypeMoC()) {
            case 2 -> name = "deerf.png";
            case 3 -> {
                setAdult(false);
                name = "deerb.png";
            }
            default -> name = "deer.png";
        }
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean entitiesToInclude(Entity entity) {
        return !(entity instanceof MoCEntityDeer) && super.entitiesToInclude(entity);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_DEER_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_DEER_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getIsAdult() ? MoCSounds.ENTITY_DEER_AMBIENT.get() : MoCSounds.ENTITY_DEER_AMBIENT_BABY.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public int getMaxEdad() {
        return 130;
    }

    @Override
    public void setAdult(boolean flag) {
        if (!this.level().isClientSide) {
            setTypeMoC(this.random.nextInt(1));
        }
        super.setAdult(flag);
    }

    @Override
    public boolean getIsAdult() {
        return this.getTypeMoC() != 3 && super.getIsAdult();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.onGround() && --this.readyToJumpTimer <= 0
                && MoCTools.getMyMovementSpeed(this) > 0.17F) {
            float velX = (float) (0.5F * Math.cos((MoCTools.realAngle(this.getYRot() - 90F)) / 57.29578F));
            float velZ = (float) (0.5F * Math.sin((MoCTools.realAngle(this.getYRot() - 90F)) / 57.29578F));
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x - velX, 0.5D, motion.z - velZ);
            this.readyToJumpTimer = this.random.nextInt(10) + 20;
        }
    }

    @Override
    public float pitchRotationOffset() {
        if (!this.onGround() && MoCTools.getMyMovementSpeed(this) > 0.08F) {
            double motionY = this.getDeltaMovement().y;
            if (motionY > 0.5D) {
                return 25F;
            }
            if (motionY < -0.5D) {
                return -25F;
            }
            return (float) (motionY * 70D);
        }
        return 0F;
    }

    @Override
    public float getSizeFactor() {
        if (getTypeMoC() == 1) {
            return 1.6F;
        }
        if (getTypeMoC() == 2) {
            return 1.3F;
        }
        return getEdad() * 0.01F;
    }
}
