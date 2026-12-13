package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityCrocodile extends MoCEntityTameableAnimal {

    public float biteProgress;
    public float spin;
    public int spinInt;
    private boolean waterbound;
    private static final EntityDataAccessor<Boolean> IS_RESTING = SynchedEntityData.defineId(MoCEntityCrocodile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EATING_PREY = SynchedEntityData.defineId(MoCEntityCrocodile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_BITING = SynchedEntityData.defineId(MoCEntityCrocodile.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityCrocodile(EntityType<? extends MoCEntityCrocodile> type, Level level) {
        super(type, level);
        this.texture = "crocodile.png";
        setEdad(50 + this.random.nextInt(50));
        setTamed(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new EntityAIFleeFromPlayer(this, 0.8D, 4D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new EntityAIWanderMoC2(this, 0.9D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAIHunt(this, Animal.class, true));
        this.targetSelector.addGoal(2, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 25.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_RESTING, false);
        builder.define(EATING_PREY, false);
        builder.define(IS_BITING, false);
    }

    public boolean getIsBiting() {
        return this.entityData.get(IS_BITING);
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(IS_RESTING);
    }

    public boolean getHasCaughtPrey() {
        return this.entityData.get(EATING_PREY);
    }

    public void setBiting(boolean flag) {
        this.entityData.set(IS_BITING, flag);
    }

    public void setIsSitting(boolean flag) {
        this.entityData.set(IS_RESTING, flag);
    }

    public void setHasCaughtPrey(boolean flag) {
        this.entityData.set(EATING_PREY, flag);
    }

    @Override
    public void jumpFromGround() {
        if (isSwimmingMoC()) {
            if (getHasCaughtPrey()) {
                return;
            }
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, 0.3D, motion.z);
            this.needsSync = true;
        } else if (this.getTarget() != null || getHasCaughtPrey()) {
            super.jumpFromGround();
        }
    }

    @Override
    public boolean isMovementCeased() {
        return getIsSitting();
    }

    private boolean isHeadUnderwater() {
        return this.isEyeInFluid(FluidTags.WATER);
    }

    @Override
    public void aiStep() {
        final boolean server = !this.level().isClientSide();
        if (getIsSitting()) {
            this.setXRot(-5F);
            if (!isSwimmingMoC() && this.biteProgress < 0.3F && this.random.nextInt(5) == 0) {
                this.biteProgress += 0.005F;
            }
            if (this.getTarget() != null) {
                setIsSitting(false);
            }
            if (server && this.getTarget() != null || isSwimmingMoC() || getHasCaughtPrey() || this.random.nextInt(500) == 0) {
                setIsSitting(false);
                this.biteProgress = 0;
            }
        } else if (server && this.random.nextInt(500) == 0 && this.getTarget() == null && !getHasCaughtPrey() && !isSwimmingMoC()) {
            setIsSitting(true);
            this.getNavigation().stop();
        }

        if (this.random.nextInt(500) == 0 && !getHasCaughtPrey() && !getIsSitting()) {
            crocBite();
        }

        if (server && this.random.nextInt(500) == 0 && !this.waterbound && !getIsSitting() && !isSwimmingMoC()) {
            MoCTools.MoveToWater(this);
        }

        if (this.waterbound) {
            if (!isHeadUnderwater()) {
                MoCTools.MoveToWater(this);
            } else {
                this.waterbound = false;
            }
        }

        if (getHasCaughtPrey()) {
            Entity prey = this.getFirstPassenger();
            if (prey != null) {
                setTarget(null);

                this.biteProgress = 0.4F;
                setIsSitting(false);

                if (!isHeadUnderwater()) {
                    this.waterbound = true;
                    if (prey instanceof Mob living && living.getHealth() > 0) {
                        living.deathTime = 0;
                    }

                    if (server && this.random.nextInt(50) == 0) {
                        prey.hurt(this.damageSources().mobAttack(this), 2);
                    }
                }
            } else {
                setHasCaughtPrey(false);
                this.biteProgress = 0F;
                this.waterbound = false;
            }

            if (isSpinning()) {
                this.spinInt += 3;
                if (this.spinInt % 20 == 0) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_CROCODILE_ROLL.get());
                }
                if (this.spinInt > 80) {
                    this.spinInt = 0;
                    this.getFirstPassenger().hurt(this.damageSources().mobAttack(this), 4);
                }
            }
        }

        super.aiStep();
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    public void crocBite() {
        if (!getIsBiting()) {
            setBiting(true);
            this.biteProgress = 0.0F;
        }
    }

    @Override
    public void tick() {
        if (getIsBiting() && !getHasCaughtPrey()) {
            this.biteProgress += 0.1F;
            if (this.biteProgress == 0.4F) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_CROCODILE_JAWSNAP.get());
            }
            if (this.biteProgress > 0.6F) {
                setBiting(false);
                this.biteProgress = 0.0F;
            }
        }

        super.tick();
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (getHasCaughtPrey()) {
            return false;
        }

        crocBite();
        setHasCaughtPrey(false);
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (this.isVehicle()) {
            Entity entity = source.getEntity();
            if (entity != null && this.getFirstPassenger() == entity) {
                if (this.random.nextInt(2) != 0) {
                    return false;
                }
                unMount();
            }
        }
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();

            if (this.isVehicle() && this.getFirstPassenger() == entity) {
                if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers()) {
                    setTarget(living);
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntityCrocodile);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = getEdad() * 0.01F + passenger.getBbWidth() - 0.4D;
        double angle = MoCTools.realAngle(this.getYRot() - 90F) / 57.29578F;
        double x = this.getX() - (dist * Math.cos(angle));
        double z = this.getZ() - (dist * Math.sin(angle));
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);

        int direction = this.spinInt > 40 ? -1 : 1;
        if (passenger instanceof LivingEntity living) {
            living.yBodyRot = this.getYRot() * direction;
            living.yBodyRotO = this.getYRot() * direction;
        }
    }

    @Override
    public double getMountedYOffset() {
        return this.getBbHeight() * 0.35D;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_CROCODILE_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_CROCODILE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (getIsSitting()) {
            return MoCSounds.ENTITY_CROCODILE_RESTING.get();
        }
        return MoCSounds.ENTITY_CROCODILE_AMBIENT.get();
    }

    public boolean isSpinning() {
        return getHasCaughtPrey() && this.isVehicle() && this.isSwimmingMoC();
    }

    @Override
    public void die(DamageSource source) {
        unMount();
        MoCTools.checkForTwistedEntities(this.level());
        super.die(source);
    }

    public void unMount() {
        Entity passenger = this.getFirstPassenger();
        if (passenger != null) {
            if (passenger instanceof Mob living && living.getHealth() > 0) {
                living.deathTime = 0;
            }
            if (!this.level().isClientSide()) {
                this.ejectPassengers();
            }
            setHasCaughtPrey(false);
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public boolean isAmphibian() {
        return true;
    }

    @Override
    public boolean isSwimmingMoC() {
        return this.isInWater();
    }

    @Override
    public boolean isReadyToHunt() {
        return this.isNotScared() && !this.isMovementCeased() && !this.isVehicle() && !this.getHasCaughtPrey();
    }
}
