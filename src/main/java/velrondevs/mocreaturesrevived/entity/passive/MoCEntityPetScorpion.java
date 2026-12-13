package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityPetScorpion extends MoCEntityTameableAnimal {

    public static final String[] scorpionNames = {"Dirt", "Cave", "Nether", "Frost", "Undead"};
    private boolean isPoisoning;
    private int poisontimer;
    public int mouthCounter;
    public int armCounter;
    private int transformCounter;
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityPetScorpion.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_BABIES = SynchedEntityData.defineId(MoCEntityPetScorpion.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_SITTING = SynchedEntityData.defineId(MoCEntityPetScorpion.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityPetScorpion(EntityType<? extends MoCEntityPetScorpion> type, Level level) {
        super(type, level);
        this.poisontimer = 0;
        setAdult(false);
        setEdad(20);
        setHasBabies(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(4, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(5, new EntityAIFleeFromPlayer(this, 1.2D, 4D));
        this.goalSelector.addGoal(6, new EntityAIFollowOwnerPlayer(this, 1.0D, 2F, 10F));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAIHunt(this, Animal.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        // el original pedía 20 de altura de paso; 10 es el máximo del atributo
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.STEP_HEIGHT, 10.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(1);
        }
    }

    @Override
    public Identifier getTexture() {
        boolean saddle = getIsRideable();

        if (this.transformCounter != 0
                && (this.transformCounter % 5 == 0
                || (this.transformCounter > 50 && this.transformCounter % 3 == 0)
                || (this.transformCounter > 75 && this.transformCounter % 4 == 0))) {
            return texture("scorpionundead", saddle);
        }

        return switch (getTypeMoC()) {
            case 1 -> texture("scorpiondirt", saddle);
            case 2 -> texture("scorpioncave", saddle);
            case 3 -> texture("scorpionnether", saddle);
            case 4 -> texture("scorpionfrost", saddle);
            case 5 -> texture("scorpionundead", saddle);
            default -> texture("scorpiondirt", false);
        };
    }

    private static Identifier texture(String name, boolean saddle) {
        return MoCreaturesRevived.id("textures/models/" + name + (saddle ? "saddle.png" : ".png"));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_BABIES, false);
        builder.define(IS_SITTING, false);
        builder.define(RIDEABLE, false);
    }

    @Override
    public void setRideable(boolean flag) {
        this.entityData.set(RIDEABLE, flag);
    }

    @Override
    public boolean getIsRideable() {
        return this.entityData.get(RIDEABLE);
    }

    public boolean getHasBabies() {
        return getIsAdult() && this.entityData.get(HAS_BABIES);
    }

    public boolean getIsPoisoning() {
        return this.isPoisoning;
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(IS_SITTING);
    }

    public void setSitting(boolean flag) {
        this.entityData.set(IS_SITTING, flag);
    }

    public void setHasBabies(boolean flag) {
        this.entityData.set(HAS_BABIES, flag);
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
        } else if (animationType == 1) { // balanceo de pinzas
            this.armCounter = 1;
        } else if (animationType == 3) { // boca
            this.mouthCounter = 1;
        } else if (animationType == 5) { // transformación en no muerto
            this.transformCounter = 1;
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

        if (this.transformCounter > 0) {
            if (this.transformCounter == 40) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_TRANSFORM.get());
            }

            if (++this.transformCounter > 100) {
                this.transformCounter = 0;
                setTypeMoC(5);
                selectType();
            }
        }
        super.aiStep();
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!super.hurtServer(serverLevel, source, amount)) {
            return false;
        }
        Entity entity = source.getEntity();
        if (!(entity instanceof LivingEntity living) || (entity instanceof Player && getIsTamed())) {
            return false;
        }

        if (entity != this && super.shouldAttackPlayers() && getIsAdult()) {
            setTarget(living);
        }
        return true;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (!flag) {
            return false;
        }
        if (!getIsPoisoning() && this.random.nextInt(5) == 0 && target instanceof LivingEntity living) {
            setPoisoning(true);
            int type = getTypeMoC();
            if (type <= 2) { // escorpiones normales
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0), this);
            } else if (type == 4) { // azules
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 0), this);
            } else if (type == 3) { // rojos
                if (living instanceof Player && !this.level().isClientSide() && !this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
                    living.igniteForSeconds(15);
                }
            }
        } else {
            swingArm();
        }
        return true;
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

    private Item dropItemByState() {
        if (!getIsAdult()) {
            return Items.STRING;
        }

        boolean rare = this.random.nextInt(100) < MoCConfig.rareItemDropChance;

        return switch (getTypeMoC()) {
            case 1 -> rare ? MoCItems.scorpStingDirt.get() : MoCItems.chitin.get();
            case 2 -> rare ? MoCItems.scorpStingCave.get() : MoCItems.chitinCave.get();
            case 3 -> rare ? MoCItems.scorpStingNether.get() : MoCItems.chitinNether.get();
            case 4 -> rare ? MoCItems.scorpStingFrost.get() : MoCItems.chitinFrost.get();
            case 5 -> Items.ROTTEN_FLESH;
            default -> Items.STRING;
        };
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        MoCPassiveDrops.dropFewItems(this, level, source, dropItemByState());
    }

    private void takeEssence(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        } else {
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getIsAdult() && !getIsRideable()
                && (stack.is(Items.SADDLE) || stack.is(MoCItems.horsesaddle.get()))) {
            stack.shrink(1);
            setRideable(true);
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && stack.is(MoCItems.whip.get()) && getIsTamed() && !this.isVehicle()) {
            setSitting(!getIsSitting());
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essenceundead.get())) {
            takeEssence(player, hand);
            transform(5);
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essencedarkness.get())) {
            takeEssence(player, hand);
            this.setHealth(getMaxHealth());
            if (!client) {
                MoCEntityEgg egg = MoCEntityTypes.EGG.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
                if (egg != null) {
                    egg.setEggType(getTypeMoC() + 40);
                    egg.setPos(player.getX(), player.getY(), player.getZ());
                    this.level().addFreshEntity(egg);
                    egg.setDeltaMovement(egg.getDeltaMovement().add(
                            (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                            this.random.nextFloat() * 0.05F,
                            (this.random.nextFloat() - this.random.nextFloat()) * 0.3F));
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (this.getVehicle() == null && this.getEdad() < 60 && !getIsAdult()) {
            if (!client && this.startRiding(player)) {
                this.setYRot(player.getYRot());
                if (!getIsTamed()) {
                    MoCTools.tameWithName(player, this);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (this.getVehicle() != null) {
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            if (!client) {
                this.stopRiding();
                Vec3 motion = player.getDeltaMovement();
                this.setDeltaMovement(motion.x * 5D, (motion.y / 2D) + 0.5D, motion.z * 5D);
                this.syncVelocity = true;
            }
            return InteractionResult.SUCCESS;
        }

        if (getIsRideable() && getIsTamed() && getIsAdult() && !this.isVehicle()) {
            player.setYRot(this.getYRot());
            player.setXRot(this.getXRot());
            if (!client) {
                player.startRiding(this);
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setHasBabies(tag.getBooleanOr("Babies", false));
        setRideable(tag.getBooleanOr("Saddled", false));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Babies", getHasBabies());
        tag.putBoolean("Saddled", getIsRideable());
    }

    @Override
    public int nameYOffset() {
        int n = (int) (1 - (getEdad() * 0.8));
        if (n < -60) {
            n = -60;
        }
        if (getIsAdult()) {
            n = -60;
        }
        if (getIsSitting()) {
            n = (int) (n * 0.8);
        }
        return n;
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return stack.is(MoCItems.ratRaw.get()) || stack.is(MoCItems.ratCooked.get());
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isVehicle() && super.isPickable();
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    public boolean isMovementCeased() {
        return this.isVehicle() || getIsSitting();
    }

    @Override
    public void dropMyStuff() {
        MoCTools.dropSaddle(this, this.level());
    }

    @Override
    public float getAdjustedYOffset() {
        return 0.2F;
    }

    @Override
    public int getMaxEdad() {
        return 120;
    }

    @Override
    public double getMountedYOffset() {
        return (this.getBbHeight() * 0.75D) - 0.15D;
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player player && this.level().isClientSide()) {
            return player.isLocalPlayer() ? 0.1D : super.getYOffsetMoC() + 0.1D;
        }
        return super.getYOffsetMoC();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = 0.2D;
        double x = this.getX() + dist * Math.sin(this.yBodyRot / 57.29578F);
        double z = this.getZ() - dist * Math.cos(this.yBodyRot / 57.29578F);
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);
    }

    @Override
    public boolean isNotScared() {
        return getIsTamed();
    }

    public void transform(int tType) {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), tType));
        }
        this.transformCounter = 1;
    }

    @Override
    public boolean isReadyToHunt() {
        return this.getIsAdult() && !this.isMovementCeased();
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntityFox) && entity.getBbHeight() <= 1D && entity.getBbWidth() <= 1D;
    }
}
