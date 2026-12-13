package velrondevs.mocreaturesrevived.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIMoverHelperMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.ai.PathNavigateFlyer;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHealth;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class MoCEntityMob extends Monster implements IMoCEntity {

    protected boolean divePending;
    protected String texture;
    protected PathNavigation navigatorWater;
    protected PathNavigation navigatorFlyer;
    protected EntityAIWanderMoC2 wander;

    private static final EntityDataAccessor<Boolean> ADULT = SynchedEntityData.defineId(MoCEntityMob.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(MoCEntityMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(MoCEntityMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME_STR = SynchedEntityData.defineId(MoCEntityMob.class, EntityDataSerializers.STRING);

    protected MoCEntityMob(EntityType<? extends MoCEntityMob> type, Level level) {
        super(type, level);
        this.texture = "blank.jpg";
        this.moveControl = new EntityAIMoverHelperMoC(this);
        this.navigatorWater = new WaterBoundPathNavigation(this, level);
        this.navigatorFlyer = new PathNavigateFlyer(this, level);
        this.goalSelector.addGoal(4, this.wander = new EntityAIWanderMoC2(this, 1.0D, 80));
    }

    /** Las subclases sobrescriben con .add(...) sus valores (antes getMoveSpeed/getAttackStrenght). */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MAX_HEALTH, 20.0D);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
            @Nullable SpawnGroupData data) {
        selectType();
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/" + this.texture);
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
    public boolean getIsAdult() {
        return this.entityData.get(ADULT);
    }

    @Override
    public void setAdult(boolean flag) {
        this.entityData.set(ADULT, flag);
    }

    @Override
    public boolean getIsTamed() {
        return false;
    }

    @Override
    public String getPetName() {
        return this.entityData.get(NAME_STR);
    }

    @Override
    public void setPetName(String name) {
        this.entityData.set(NAME_STR, String.valueOf(name));
    }

    @Override
    public int getEdad() {
        return this.entityData.get(AGE);
    }

    @Override
    public void setEdad(int i) {
        this.entityData.set(AGE, i);
    }

    @Override
    @Nullable
    public UUID getOwnerId() {
        return null;
    }

    public void setOwnerUniqueId(@Nullable UUID uuid) {
    }

    @Override
    public int getOwnerPetId() {
        return 0;
    }

    @Override
    public void setOwnerPetId(int petId) {
    }

    // ------------------------------------------------------------------ aparición

    public boolean getCanSpawnHereLiving(LevelAccessor level) {
        return level.isUnobstructed(this) && level.noCollision(this) && !level.containsAnyLiquid(this.getBoundingBox());
    }

    public boolean getCanSpawnHereCreature(LevelAccessor level) {
        return this.getWalkTargetValue(this.blockPosition(), level) >= 0.0F;
    }

    /** Oscuridad suficiente para un monstruo. */
    public boolean getCanSpawnHereMob(LevelAccessor level) {
        return level instanceof ServerLevelAccessor server
                && Monster.isDarkEnoughToSpawn(server, this.blockPosition(), this.random);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return level.getDifficulty() != Difficulty.PEACEFUL && getCanSpawnHereMob(level) && getCanSpawnHereCreature(level);
    }

    protected LivingEntity getClosestEntityLiving(Entity entity, double d) {
        return MoCTools.getClosestLiving(this, entity, d, this::entitiesToIgnore);
    }

    public boolean entitiesToIgnore(Entity entity) {
        return !(entity instanceof Mob) && !(entity instanceof Player) || entity instanceof Monster
                || entity instanceof MoCEntityEgg
                || (entity instanceof Player && this.getIsTamed()) || entity instanceof MoCEntityKittyBed
                || entity instanceof MoCEntityLitterBox
                || (this.getIsTamed() && entity instanceof MoCEntityAnimal animal && animal.getIsTamed())
                || (entity instanceof Wolf && !MoCConfig.attackWolves)
                || (entity instanceof MoCEntityHorse && !MoCConfig.attackHorses);
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            if (getIsTamed() && this.random.nextInt(200) == 0) {
                MoCTools.sendToAllAround(this, new MoCMessageHealth(this.getId(), this.getHealth()));
            }

            if (this.isHarmedByDaylight() && this.level().isBrightOutside()) {
                float brightness = this.getLightLevelDependentMagicValue();
                if (brightness > 0.5F && this.level().canSeeSky(BlockPos.containing(this.getX(), this.getY(), this.getZ()))
                        && this.random.nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F) {
                    this.igniteForSeconds(8);
                }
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

            if (getIsFlying() && this.getNavigation().isDone() && !isMovementCeased() && this.getTarget() == null
                    && this.random.nextInt(20) == 0) {
                this.wander.makeUpdate();
            }
        }

        this.getNavigation().tick();
        super.aiStep();
    }

    protected int getMaxEdad() {
        return 100;
    }

    protected boolean isHarmedByDaylight() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!this.level().isClientSide() && getIsTamed()) {
            MoCTools.sendToAllAround(this, new MoCMessageHealth(this.getId(), this.getHealth()));
        }
        return super.hurtServer(serverLevel, source, amount);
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

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return !isFlyer() && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    public boolean onClimbable() {
        return !isFlyer() && super.onClimbable();
    }

    @Override
    public void travel(Vec3 input) {
        if (!isFlyer()) {
            super.travel(input);
            return;
        }
        this.moveEntityWithHeadingFlyer(input);
    }

    public void moveEntityWithHeadingFlyer(Vec3 input) {
        if (this.isEffectiveAi()) {
            this.moveRelative(0.1F, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8999999761581421D));
            this.calculateEntityAnimation(false);
        } else {
            super.travel(input);
        }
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

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !getIsTamed();
    }

    /** Un monstruo domesticado y vivo no se puede descartar. */
    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy() && getIsTamed() && getHealth() > 0) {
            return;
        }
        super.remove(reason);
    }

    public int getArmorType() {
        return 0;
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return false;
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    @Override
    public boolean isMovementCeased() {
        return false;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        DamageSource source = this.damageSources().mobAttack(this);
        boolean flag = target.hurtServer(serverLevel, source, (int) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (flag && this.level() instanceof ServerLevel server) {
            EnchantmentHelper.doPostAttackEffects(server, target, source);
        }
        return flag;
    }

    @Override
    public int maxFlyingHeight() {
        return 5;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    @Override
    public PathNavigation getNavigation() {
        if (this.navigatorWater != null && this.isInWater() && this.isAmphibian()) {
            return this.navigatorWater;
        }
        if (this.navigatorFlyer != null && this.isFlyer()) {
            return this.navigatorFlyer;
        }
        return super.getNavigation();
    }

    public boolean isAmphibian() {
        return false;
    }

    @Override
    public boolean getIsFlying() {
        return isFlyer();
    }

    public boolean canBreatheUnderwaterMoC() {
        return false;
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        if (canBreatheUnderwaterMoC() && type == NeoForgeMod.WATER_TYPE.value()) {
            return false;
        }
        return super.canDrownInFluidType(type);
    }
}
