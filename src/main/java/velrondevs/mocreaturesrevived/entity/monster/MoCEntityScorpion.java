package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPetScorpion;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityScorpion extends MoCEntityMob {

    private boolean isPoisoning;
    private int poisontimer;
    public int mouthCounter;
    public int armCounter;

    private static final EntityDataAccessor<Boolean> IS_PICKED = SynchedEntityData.defineId(MoCEntityScorpion.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_BABIES = SynchedEntityData.defineId(MoCEntityScorpion.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityScorpion(EntityType<? extends MoCEntityScorpion> type, Level level) {
        super(type, level);
        this.poisontimer = 0;
        setAdult(true);
        setEdad(20);

        if (!level.isClientSide()) {
            setHasBabies(this.random.nextInt(4) == 0);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new RestrictSunGoal(this));
        this.goalSelector.addGoal(7, new FleeSunGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new EntityAIFleeFromPlayer(this, 1.2D, 4D));
        this.goalSelector.addGoal(6, new LeapAtTargetGoal(this, 0.4F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();

        if (getTypeMoC() == 0) {
            setTypeMoC(1);
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "scorpioncave.png";
            case 3 -> "scorpionnether.png";
            case 4 -> "scorpionfrost.png";
            default -> "scorpiondirt.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_PICKED, false);
        builder.define(HAS_BABIES, false);
    }

    public boolean getHasBabies() {
        return this.entityData.get(HAS_BABIES);
    }

    public boolean getIsPicked() {
        return this.entityData.get(IS_PICKED);
    }

    public boolean getIsPoisoning() {
        return this.isPoisoning;
    }

    public void setHasBabies(boolean flag) {
        this.entityData.set(HAS_BABIES, flag);
    }

    public void setPicked(boolean flag) {
        this.entityData.set(IS_PICKED, flag);
    }

    public void setPoisoning(boolean flag) {
        if (flag && !this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
        }
        this.isPoisoning = flag;
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 0) { // cola
            setPoisoning(true);
        } else if (animationType == 1) { // pinzas
            this.armCounter = 1;
        } else if (animationType == 3) { // boca
            this.mouthCounter = 1;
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
    public void aiStep() {
        if (!this.onGround() && this.getVehicle() != null) {
            this.setYRot(this.getVehicle().getYRot());
        }

        if (this.mouthCounter != 0 && this.mouthCounter++ > 50) {
            this.mouthCounter = 0;
        }

        if (!this.level().isClientSide() && (this.armCounter == 10 || this.armCounter == 40)) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_SCORPION_CLAW.get());
        }

        if (this.armCounter != 0 && this.armCounter++ > 24) {
            this.armCounter = 0;
        }

        if (!this.level().isClientSide() && !this.isVehicle() && this.getIsAdult() && !this.getHasBabies()
                && this.random.nextInt(100) == 0) {
            MoCTools.findMobRider(this);
        }

        if (getIsPoisoning()) {
            this.poisontimer++;
            if (this.poisontimer == 1) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_SCORPION_STING.get());
            }
            if (this.poisontimer > 50) {
                this.poisontimer = 0;
                setPoisoning(false);
            }
        }
        super.aiStep();
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != this && entity instanceof LivingEntity living && this.shouldAttackPlayers() && getIsAdult()) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean entitiesToIgnore(Entity entity) {
        return super.entitiesToIgnore(entity)
                || (this.getIsTamed() && entity instanceof MoCEntityScorpion scorpion && scorpion.getIsTamed());
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag) {
            applyStingMoC(target);
        }
        return flag;
    }

    private void applyStingMoC(Entity target) {
        if (!getIsPoisoning() && this.random.nextInt(5) == 0 && target instanceof LivingEntity living) {
            setPoisoning(true);
            if (getTypeMoC() <= 2) { // escorpiones normales
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0), this);
            } else if (getTypeMoC() == 4) { // azules
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 0), this);
            } else if (getTypeMoC() == 3) { // rojos
                if (!this.level().isClientSide() && target instanceof Player && !this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
                    living.igniteForSeconds(15);
                }
            }
        } else {
            swingArm();
        }
    }

    public void swingArm() {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
        }
    }

    public boolean swingingTail() {
        return getIsPoisoning() && this.poisontimer < 15;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide() && getIsAdult() && getHasBabies()) {
            int k = this.random.nextInt(5);
            for (int i = 0; i < k; i++) {
                MoCEntityPetScorpion baby = MoCEntityTypes.PET_SCORPION.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
                if (baby == null) {
                    continue;
                }
                baby.setPos(this.getX(), this.getY(), this.getZ());
                baby.setAdult(false);
                baby.setEdad(20);
                baby.setTypeMoC(getTypeMoC());
                this.level().addFreshEntity(baby);
                MoCTools.playCustomSound(baby, SoundEvents.CHICKEN_EGG);
            }
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_SCORPION_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_SCORPION_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
        }
        return MoCSounds.ENTITY_SCORPION_AMBIENT.get();
    }

    // Solo suelta si lo mató un jugador: 1 de cada 3 veces, una unidad.
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (recentlyHit) {
            Item item = getDropItemMoC();
            if (this.random.nextInt(3) == 0) {
                MoCTools.spawnAtLocation(this, item);
            }
        }
    }

    private Item getDropItemMoC() {
        if (!getIsAdult()) {
            return Items.STRING;
        }

        boolean flag = this.random.nextInt(100) < MoCConfig.rareItemDropChance;

        return switch (getTypeMoC()) {
            case 1 -> flag ? MoCItems.scorpStingDirt.get() : MoCItems.chitin.get();
            case 2 -> flag ? MoCItems.scorpStingCave.get() : MoCItems.chitinCave.get();
            case 3 -> flag ? MoCItems.scorpStingNether.get() : MoCItems.chitinNether.get();
            case 4 -> flag ? MoCItems.scorpStingFrost.get() : MoCItems.chitinFrost.get();
            default -> Items.STRING;
        };
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return level.getDifficulty() != Difficulty.PEACEFUL && getCanSpawnHereMob(level) && getCanSpawnHereLiving(level)
                && getCanSpawnHereCreature(level);
    }

    @Override
    public boolean checkSpawningBiome() {
        if (this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
            setTypeMoC(3);
            return true;
        }

        if (MoCTools.Biomekind(this.level(), this.blockPosition()).is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(4);
        } else if (!this.level().canSeeSky(this.blockPosition()) && this.getY() < 50D) {
            setTypeMoC(2);
        }
        return true;
    }

    @Override
    public boolean fireImmune() {
        return getTypeMoC() == 3 || super.fireImmune();
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setHasBabies(tag.getBooleanOr("Babies", false));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Babies", getHasBabies());
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    public float getAdjustedYOffset() {
        return 30F;
    }

    @Override
    protected int getMaxEdad() {
        return 120;
    }

    @Override
    public boolean isNotScared() {
        return getIsAdult() || this.getEdad() > 70;
    }

    public double getMountedYOffset() {
        return (this.getBbHeight() * 0.75D) - 0.15D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), 0.2D, callback);
        passenger.setYRot(this.getYRot());
    }
}
