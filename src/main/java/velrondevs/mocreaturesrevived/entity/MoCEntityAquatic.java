package velrondevs.mocreaturesrevived.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIMoverHelperMoC;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class MoCEntityAquatic extends PathfinderMob implements IMoCEntity {

    protected boolean divePending;
    protected boolean jumpPending;
    protected boolean isEntityJumping;
    protected int outOfWater;
    private boolean diving;
    private int divingCount;
    private int mountCount;
    public boolean fishHooked;
    protected boolean riderIsDisconnecting;
    protected float moveSpeed;
    protected String texture;
    protected PathNavigation navigatorWater;
    private boolean updateDivingDepth = false;
    private double divingDepth;
    protected int temper;

    private static final EntityDataAccessor<Boolean> ADULT = SynchedEntityData.defineId(MoCEntityAquatic.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(MoCEntityAquatic.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(MoCEntityAquatic.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME_STR = SynchedEntityData.defineId(MoCEntityAquatic.class, EntityDataSerializers.STRING);

    protected MoCEntityAquatic(EntityType<? extends MoCEntityAquatic> type, Level level) {
        super(type, level);
        this.outOfWater = 0;
        setTemper(50);
        this.setNewDivingDepth();
        this.riderIsDisconnecting = false;
        this.texture = "blank.jpg";
        this.navigatorWater = new WaterBoundPathNavigation(this, level);
        this.moveControl = new EntityAIMoverHelperMoC(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.MAX_HEALTH, 6.0D);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/" + this.texture);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
            @Nullable SpawnGroupData data) {
        selectType();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public void selectType() {
        setTypeMoC(1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ADULT, false);
        builder.define(TYPE, 0);
        builder.define(AGE, 45);
        builder.define(NAME_STR, "");
    }

    @Override
    public void setTypeMoC(int i) {
        this.entityData.set(TYPE, i);
    }

    @Override
    public int getTypeMoC() {
        return this.entityData.get(TYPE);
    }

    @Override
    public int getOwnerPetId() {
        return -1;
    }

    @Override
    public void setOwnerPetId(int i) {
    }

    @Override
    @Nullable
    public UUID getOwnerId() {
        return null;
    }

    @Override
    public boolean getIsTamed() {
        return false;
    }

    @Override
    public boolean getIsAdult() {
        return this.entityData.get(ADULT);
    }

    @Override
    public void setAdult(boolean flag) {
        this.entityData.set(ADULT, flag);
    }

    @Override
    public String getPetName() {
        return this.entityData.get(NAME_STR);
    }

    @Override
    public void setPetName(String name) {
        this.entityData.set(NAME_STR, name);
    }

    @Override
    public int getEdad() {
        return this.entityData.get(AGE);
    }

    @Override
    public void setEdad(int i) {
        this.entityData.set(AGE, i);
    }

    public int getTemper() {
        return this.temper;
    }

    public void setTemper(int i) {
        this.temper = i;
    }

    /** Dificultad de domesticación. */
    public int getMaxTemper() {
        return 100;
    }

    public void faceItem(int i, int j, int k, float f) {
        MoCTools.faceItem(this, i, j, k, f);
    }

    protected boolean canDespawnMoC() {
        return MoCConfig.forceDespawns && !getIsTamed();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return canDespawnMoC();
    }

    /** Desaparición: igual que vanilla pero la espera de inactividad es de 1800 ticks. */
    @Override
    public void checkDespawn() {
        Player player = this.level().getNearestPlayer(this, -1.0D);
        if (player != null) {
            double dist = player.distanceToSqr(this);
            if (this.canDespawnMoC() && dist > 16384.0D) {
                this.discard();
            }
            if (this.noActionTime > 1800 && this.random.nextInt(800) == 0 && dist > 1024.0D && this.canDespawnMoC()) {
                this.discard();
            } else if (dist < 1024.0D) {
                this.noActionTime = 0;
            }
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    public ItemEntity getClosestFish(Entity entity, double d) {
        return MoCTools.getClosestItemEntity(this, entity, d, MoCTools::isRawFish, ItemEntity::isInWater);
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    public boolean gettingOutOfWater() {
        return this.level().isEmptyBlock(new BlockPos((int) this.getX(), (int) this.getY() + 1, (int) this.getZ()));
    }

    /** Potencia de salto de la montura. */
    public double getCustomJump() {
        return 0.4D;
    }

    public void setIsJumping(boolean flag) {
        this.isEntityJumping = flag;
    }

    public boolean getIsJumping() {
        return this.isEntityJumping;
    }

    @Override
    public void makeEntityJump() {
        this.jumpPending = true;
    }

    protected boolean MoveToNextEntity(Entity entity) {
        if (entity == null) {
            return false;
        }
        int i = Mth.floor(entity.getX());
        int j = Mth.floor(entity.getY());
        int k = Mth.floor(entity.getZ());
        faceItem(i, j, k, 30F);
        double dx = 0D;
        double dz = 0D;
        if (this.getX() < i) {
            if (entity.getX() - this.getX() > 0.5D) {
                dx = 0.05D;
            }
        } else if (this.getX() - entity.getX() > 0.5D) {
            dx = -0.05D;
        }
        if (this.getZ() < k) {
            if (entity.getZ() - this.getZ() > 0.5D) {
                dz = 0.05D;
            }
        } else if (this.getZ() - entity.getZ() > 0.5D) {
            dz = -0.05D;
        }
        this.setDeltaMovement(this.getDeltaMovement().add(dx, 0D, dz));
        return true;
    }

    /** Velocidad usada para mover a la criatura. */
    public double getCustomSpeed() {
        return 1.5D;
    }

    @Override
    public boolean isInWater() {
        return MoCTools.isWaterInBox(this.level(), this.getBoundingBox().expandTowards(0.0D, -0.2D, 0.0D));
    }

    public boolean canBreatheUnderwaterMoC() {
        return true;
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        if (canBreatheUnderwaterMoC() && type == NeoForgeMod.WATER_TYPE.value()) {
            return false;
        }
        return super.canDrownInFluidType(type);
    }

    @Override
    public boolean isDiving() {
        return this.diving;
    }

    @Override
    public void jumpFromGround() {
    }

    /** Recoge objetos mientras se monta. */
    public void Riding() {
        if (this.isVehicle() && this.getVehicle() instanceof Player player) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(1.0D, 0.0D, 1.0D))) {
                if (entity.isRemoved()) {
                    continue;
                }
                entity.playerTouch(player);
                if (entity instanceof Monster monster && distanceTo(entity) < 2.0F && this.random.nextInt(10) == 0) {
                    hurt(this.damageSources().mobAttack(monster), (float) monster.getAttributeValue(Attributes.ATTACK_DAMAGE));
                }
            }
        }
    }

    @Override
    public boolean isMovementCeased() {
        return (!isSwimmingMoC() && !this.isVehicle()) || this.isVehicle() || this.getIsSitting();
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            if (this.isVehicle()) {
                Riding();
                this.mountCount = 1;
            }

            if (this.mountCount > 0 && ++this.mountCount > 50) {
                this.mountCount = 0;
            }
            if (getEdad() == 0) {
                setEdad(getMaxEdad() - 10); // corrige criaturas diminutas generadas por error
            }
            if (!getIsAdult() && this.random.nextInt(300) == 0) {
                setEdad(getEdad() + 1);
                if (getEdad() >= getMaxEdad()) {
                    setAdult(true);
                }
            }

            this.getNavigation().tick();

            // actualiza la profundidad de buceo al terminar el movimiento
            if (!this.getNavigation().isDone()) {
                if (!this.updateDivingDepth) {
                    float targetDepth = MoCTools.distanceToSurface(this.moveControl.getWantedX(), this.moveControl.getWantedY(),
                            this.moveControl.getWantedZ(), this.level());
                    setNewDivingDepth(targetDepth);
                    this.updateDivingDepth = true;
                }
            } else {
                this.updateDivingDepth = false;
            }

            if (isMovementCeased() || this.random.nextInt(200) == 0) {
                this.getNavigation().stop();
            }

            if (isFisheable() && !this.fishHooked && this.random.nextInt(30) == 0) {
                getFished();
            }

            if (this.fishHooked && this.random.nextInt(200) == 0) {
                this.fishHooked = false;
                for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(2, 2, 2))) {
                    if (entity instanceof FishingHook hook && hook.getHookedIn() == this) {
                        MoCTools.setHookedEntity(hook, null);
                    }
                }
            }
        }

        this.moveSpeed = getMoveSpeed();

        if (isSwimmingMoC()) {
            this.outOfWater = 0;
            this.setAirSupply(800);
        } else {
            this.outOfWater++;
            this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.1D, 0D));
            if (this.outOfWater > 20) {
                this.getNavigation().stop();
            }
            if (this.outOfWater > 300 && (this.outOfWater % 40) == 0) {
                this.setDeltaMovement((float) (Math.random() * 0.2D - 0.1D), this.getDeltaMovement().y + 0.3D,
                        (float) (Math.random() * 0.2D - 0.1D));
                hurt(this.damageSources().drown(), 1);
            }
        }
        if (!this.diving) {
            if (!this.isVehicle() && getTarget() == null && !this.navigation.isDone() && this.random.nextInt(500) == 0) {
                this.diving = true;
            }
        } else {
            this.divingCount++;
            if (this.divingCount > 100 || this.isVehicle()) {
                this.diving = false;
                this.divingCount = 0;
            }
        }
        super.aiStep();
    }

    /** Antes isSwimming(): ojos bajo el agua. */
    public boolean isSwimmingMoC() {
        return this.isEyeInFluid(FluidTags.WATER);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Adult", getIsAdult());
        tag.putInt("Edad", getEdad());
        tag.putString("Name", getPetName());
        tag.putInt("TypeInt", getTypeMoC());
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setAdult(tag.getBooleanOr("Adult", false));
        setEdad(tag.getIntOr("Edad", 0));
        setPetName(tag.getStringOr("Name", ""));
        setTypeMoC(tag.getIntOr("TypeInt", 0));
    }

    public void setTypeInt(int i) {
        setTypeMoC(i);
        selectType();
    }

    public float getMoveSpeed() {
        return 0.7F;
    }

    @Override
    public int nameYOffset() {
        return 0;
    }

    @Override
    public boolean renderName() {
        return MoCConfig.displayPetName && !getPetName().isEmpty() && !this.isVehicle() && this.getVehicle() == null;
    }

    @Override
    public void makeEntityDive() {
        this.divePending = true;
    }

    /** Sin comprobación de líquidos al aparecer. */
    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return true;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (usesNewAI()) {
            return super.hurtServer(serverLevel, source, amount);
        }
        if (isNotScared()) {
            LivingEntity previous = this.getTarget();
            setTarget(previous);
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    public boolean canBeTrappedInNet() {
        return this instanceof IMoCTameable && getIsTamed();
    }

    public void dropMyStuff() {
    }

    public boolean isMyHealFood(ItemStack stack) {
        return false;
    }

    /** Intento de picar en un anzuelo de pesca. */
    private void getFished() {
        Player player = this.level().getNearestPlayer(this, 18D);
        if (player != null) {
            FishingHook hook = player.fishing;
            if (hook != null && hook.getHookedIn() == null) {
                float f = hook.distanceTo(this);
                if (f > 1) {
                    MoCTools.getPathToEntity(this, hook, f);
                } else {
                    MoCTools.setHookedEntity(hook, this);
                    this.fishHooked = true;
                }
            }
        }
    }

    /** ¿Puede pescarse con caña? */
    protected boolean isFisheable() {
        return false;
    }

    protected LivingEntity getBoogey(double d) {
        LivingEntity result = null;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, 4D, d))) {
            if (entitiesToInclude(entity)) {
                result = (LivingEntity) entity;
            }
        }
        return result;
    }

    public boolean entitiesToInclude(Entity entity) {
        return entity.getClass() != this.getClass() && entity instanceof LivingEntity
                && (entity.getBbWidth() >= 0.5D || entity.getBbHeight() >= 0.5D);
    }

    @Override
    public boolean isNotScared() {
        return false;
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return false;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return !getIsTamed() && this.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public void setLeashedTo(Entity holder, boolean broadcast) {
        if (this.getIsTamed() && holder instanceof Player player && MoCConfig.enableOwnership && this.getOwnerId() != null
                && !player.getUUID().equals(this.getOwnerId()) && !MoCTools.isThisPlayerAnOP(player)) {
            return;
        }
        super.setLeashedTo(holder, broadcast);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isInWater()) {
            if (this.isVehicle()) {
                if (this.getFirstPassenger() instanceof LivingEntity passenger) {
                    this.moveWithRider((float) input.x, (float) input.y, (float) input.z, passenger);
                }
                return;
            }
            if (this.isLocalInstanceAuthoritative()) {
                this.moveRelative(0.1F, input);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8999999761581421D));
                if (this.getTarget() == null) {
                    this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.005D, 0D));
                }
            }
            this.calculateEntityAnimation(false);
        } else {
            super.travel(input);
        }
    }

    /** Código de monta. */
    public void moveWithRider(float strafe, float vertical, float forward, LivingEntity passenger) {
        if (passenger == null) {
            return;
        }
        // tira al jinete si está fuera del agua
        if (this.isVehicle() && !getIsTamed() && !isSwimmingMoC()) {
            if (!this.level().isClientSide()) {
                this.ejectPassengers();
            }
            return;
        }

        if (this.isVehicle() && !getIsTamed()) {
            this.moveWithRiderUntamed(strafe, vertical, forward, passenger);
            return;
        }

        if (this.isVehicle() && getIsTamed()) {
            this.setYRot(passenger.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(passenger.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            strafe = passenger.xxa * 0.35F;
            forward = passenger.zza * (float) (this.getCustomSpeed() / 5D);
            if (this.jumpPending) {
                if (this.isSwimmingMoC()) {
                    this.setDeltaMovement(this.getDeltaMovement().add(0D, getCustomJump(), 0D));
                }
                this.jumpPending = false;
            }
            // para que no se hunda solo
            if (this.getDeltaMovement().y < 0D && isSwimmingMoC()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(1D, 0D, 1D));
            }
            if (this.divePending) {
                this.divePending = false;
                this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.3D, 0D));
            }
            this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
            Vec3 input = new Vec3(strafe, vertical, forward);
            super.travel(input);
            this.moveRelative(0.1F, input);
        }
    }

    public void moveWithRiderUntamed(float strafe, float vertical, float forward, LivingEntity passenger) {
        if (this.isVehicle() && !getIsTamed()) {
            if (this.random.nextInt(5) == 0 && !getIsJumping() && this.jumpPending) {
                this.setDeltaMovement(this.getDeltaMovement().add(0D, getCustomJump(), 0D));
                setIsJumping(true);
                this.jumpPending = false;
            }
            if (this.random.nextInt(10) == 0) {
                this.setDeltaMovement(this.getDeltaMovement().add(this.random.nextDouble() / 30D, 0D, this.random.nextDouble() / 10D));
            }
            move(MoverType.SELF, this.getDeltaMovement());
            if (!this.level().isClientSide() && this.random.nextInt(100) == 0) {
                passenger.stopRiding();
                passenger.setDeltaMovement(passenger.getDeltaMovement().add(0D, 0.9D, -0.3D));
                passenger.syncVelocity = true;
            }
            if (this.onGround()) {
                setIsJumping(false);
            }
            if (!this.level().isClientSide() && this instanceof IMoCTameable tameable && passenger instanceof Player player) {
                int chance = getMaxTemper() - getTemper();
                if (chance <= 0) {
                    chance = 1;
                }
                if (this.random.nextInt(chance * 8) == 0) {
                    MoCTools.tameWithName(player, tameable);
                }
            }
        }
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.getIsTamed() && this.getFirstPassenger() instanceof Player player ? player : null;
    }

    public double getMountedYOffset() {
        return this.getBbHeight() * 0.75D;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0D, getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D), 0D);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel serverLevel) {
        return 1 + this.random.nextInt(3);
    }

    @Override
    public void baseTick() {
        int air = this.getAirSupply();
        super.baseTick();

        if (this.isAlive() && !this.isInWater()) {
            --air;
            this.setAirSupply(air);

            if (this.getAirSupply() == -30) {
                this.setAirSupply(0);
                this.hurt(this.damageSources().drown(), 1.0F);
                this.setDeltaMovement(this.getDeltaMovement().add(this.random.nextDouble() / 10D, 0D, this.random.nextDouble() / 10D));
            }
        } else {
            this.setAirSupply(300);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    protected boolean usesNewAI() {
        return false;
    }

    @Override
    public PathNavigation getNavigation() {
        if (this.navigatorWater != null && this.isInWater()) {
            return this.navigatorWater;
        }
        return super.getNavigation();
    }

    /** Distancia bajo la superficie a la que flota: 0 = superficie, 1 = un bloque. */
    @Override
    public double getDivingDepth() {
        return (float) this.divingDepth;
    }

    /** Con 0.0 elige un valor aleatorio dentro del rango. */
    protected void setNewDivingDepth(double depth) {
        if (depth != 0.0D) {
            this.divingDepth = Math.max(minDivingDepth(), Math.min(maxDivingDepth(), depth));
        } else {
            this.divingDepth = (float) (this.random.nextDouble() * (maxDivingDepth() - minDivingDepth()) + minDivingDepth());
        }
    }

    protected void setNewDivingDepth() {
        setNewDivingDepth(0.0D);
    }

    protected double minDivingDepth() {
        return 0.20D;
    }

    protected double maxDivingDepth() {
        return 3.0D;
    }

    @Override
    public void forceEntityJump() {
        this.jumpFromGround();
    }

    @Override
    public float yawRotationOffset() {
        Vec3 motion = this.getDeltaMovement();
        if (motion.x != 0D || motion.z != 0D) {
            return (float) (Math.sin(this.tickCount * 0.5D) * 8D);
        }
        return 0F;
    }

    public int getMaxEdad() {
        return 100;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (!target.isInWater()) {
            return false;
        }
        DamageSource source = this.damageSources().mobAttack(this);
        boolean flag = target.hurtServer(serverLevel, source, (int) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (flag && this.level() instanceof ServerLevel server) {
            EnchantmentHelper.doPostAttackEffects(server, target, source);
        }
        return flag;
    }

    @Override
    public int maxFlyingHeight() {
        return 1;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    protected SoundEvent getUpsetSound() {
        return SoundEvents.GENERIC_HURT;
    }
}
