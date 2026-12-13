package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHelper;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityBear extends MoCEntityTameableAnimal {

    public int mouthCounter;
    private int attackCounter;
    private int standingCounter;
    private static final EntityDataAccessor<Integer> BEAR_STATE = SynchedEntityData.defineId(MoCEntityBear.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(MoCEntityBear.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GHOST = SynchedEntityData.defineId(MoCEntityBear.class, EntityDataSerializers.BOOLEAN);
    public MoCAnimalChest localchest;

    public MoCEntityBear(EntityType<? extends MoCEntityBear> type, Level level) {
        super(type, level);
        setEdad(55);
        setAdult(this.random.nextInt(4) != 0);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getAttackStrength());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIPanicMoC(this, 1.0D));
        this.goalSelector.addGoal(3, new EntityAIFollowOwnerPlayer(this, 1D, 2F, 10F));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAIHunt(this, Animal.class, true));
        this.targetSelector.addGoal(2, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEAR_STATE, 0);
        builder.define(RIDEABLE, false);
        builder.define(CHESTED, false);
        builder.define(GHOST, false);
    }

    /** 0 = a cuatro patas, 1 = de pie, 2 = sentado. */
    public int getBearState() {
        return this.entityData.get(BEAR_STATE);
    }

    public void setBearState(int i) {
        this.entityData.set(BEAR_STATE, i);
    }

    @Override
    public boolean getIsRideable() {
        return this.entityData.get(RIDEABLE);
    }

    public boolean getIsChested() {
        return this.entityData.get(CHESTED);
    }

    @Override
    public boolean getIsGhost() {
        return this.entityData.get(GHOST);
    }

    public void setIsChested(boolean flag) {
        this.entityData.set(CHESTED, flag);
    }

    @Override
    public void setRideable(boolean flag) {
        this.entityData.set(RIDEABLE, flag);
    }

    public void setIsGhost(boolean flag) {
        this.entityData.set(GHOST, flag);
    }

    @Override
    public void selectType() {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
        this.setHealth(getMaxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(getAttackStrength());
        this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(getAttackRange());
        if (getIsAdult()) {
            setEdad(getMaxEdad());
        }
    }

    /** Los polares son más grandes y los panda más pequeños. */
    public float getBearSize() {
        return 1.0F;
    }

    public float calculateMaxHealth() {
        return 30;
    }

    /** Distancia a la que ataca a las presas. */
    public double getAttackRange() {
        return 8D;
    }

    public int getAttackStrength() {
        return 2;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        startAttack();
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public boolean isMovementCeased() {
        return getBearState() == 2;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != null && (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this))) {
                return true;
            }
            if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers()) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isNotScared() {
        return getIsAdult();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.mouthCounter > 0 && ++this.mouthCounter > 20) {
            this.mouthCounter = 0;
        }
        if (this.attackCounter > 0 && ++this.attackCounter > 9) {
            this.attackCounter = 0;
        }
        if (this.level().isClientSide()) {
            return;
        }
        if (!getIsAdult() && getEdad() < 80 && this.random.nextInt(300) == 0) {
            setBearState(2);
        }
        // los osos sin domesticar sentados se levantan de vez en cuando
        if (getBearState() == 2 && !getIsTamed() && this.random.nextInt(800) == 0) {
            setBearState(0);
        }
        if (getBearState() == 2 && !getIsTamed() && !this.getNavigation().isDone()) {
            setBearState(0);
        }
        if (this.standingCounter > 0 && ++this.standingCounter > 100) {
            this.standingCounter = 0;
            setBearState(0);
        }
        // se pone de pie si hay un jugador vulnerable cerca (condición tal como en el original)
        if (!getIsTamed() && getIsStanding() && getBearState() != 2 && getIsAdult() && this.random.nextInt(200) == 0
                && shouldAttackPlayers()) {
            Player player = this.level().getNearestPlayer(this, 4D);
            if (player != null && this.hasLineOfSight(player) && !player.getAbilities().invulnerable) {
                this.setStand();
                setBearState(1);
            }
        }
        if (getTypeMoC() == 3 && this.deathTime == 0 && getBearState() != 2) {
            ItemEntity item = getClosestItem(this, 12D, Items.SUGAR_CANE, Items.SUGAR);
            if (item != null) {
                float f = item.distanceTo(this);
                if (f > 2.0F) {
                    getMyOwnPath(item, f);
                }
                if (f < 2.0F && this.deathTime == 0) {
                    item.discard();
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
                    this.setHealth(getMaxHealth());
                }
            }
        }
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntityBear) && entity.getBbHeight() <= 1D && entity.getBbWidth() <= 1D;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_BEAR_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return MoCSounds.ENTITY_BEAR_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return MoCSounds.ENTITY_BEAR_AMBIENT.get();
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    public float getAttackSwing() {
        if (this.attackCounter == 0) {
            return 0;
        }
        return 1.5F + ((this.attackCounter / 10F) - 10F) * 5F;
    }

    private void startAttack() {
        if (!this.level().isClientSide() && this.attackCounter == 0 && getBearState() == 1) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
            this.attackCounter = 1;
        }
    }

    @Override
    public void performAnimation(int animationType) {
        this.attackCounter = 1;
    }

    protected void eatingAnimal() {
        openMouth();
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
    }

    @Override
    public double getCustomSpeed() {
        if (getBearState() == 2) {
            return 0D;
        }
        return super.getCustomSpeed();
    }

    @Override
    public boolean isReadyToHunt() {
        return this.getIsAdult() && !this.isMovementCeased();
    }

    public boolean getIsStanding() {
        return this.standingCounter != 0;
    }

    public void setStand() {
        this.standingCounter = 1;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getIsTamed() && !getIsRideable() && getEdad() > 80
                && (stack.is(Items.SADDLE) || stack.is(MoCItems.horsesaddle.get()))) {
            stack.shrink(1);
            setRideable(true);
            return InteractionResult.SUCCESS;
        }
        if (!stack.isEmpty() && getIsTamed() && MoCTools.isItemEdibleforCarnivores(stack)) {
            stack.shrink(1);
            this.setHealth(getMaxHealth());
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            setIsHunting(false);
            setHasEaten(true);
            return InteractionResult.SUCCESS;
        }
        if (!stack.isEmpty() && getIsTamed() && getIsAdult() && !getIsChested() && stack.is(Items.CHEST)) {
            stack.shrink(1);
            setIsChested(true);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            return InteractionResult.SUCCESS;
        }
        if (getIsChested() && player.isShiftKeyDown()) {
            if (this.localchest == null) {
                this.localchest = new MoCAnimalChest("BigBearChest", 18);
            }
            if (!client) {
                player.openMenu(this.localchest);
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /** Látigo (sentar/levantar) y montar: común a las cuatro especies. Devuelve null si no aplica. */
    protected InteractionResult whipOrRide(Player player, ItemStack stack) {
        final boolean client = this.level().isClientSide();
        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.whip.get())) {
            setBearState(getBearState() == 0 ? 2 : 0);
            return InteractionResult.SUCCESS;
        }
        if (getIsRideable() && getIsAdult() && (!getIsChested() || !player.isShiftKeyDown()) && !this.isVehicle()) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                setBearState(0);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    /** Alimentar a un cachorro con carne lo domestica (negro, pardo y polar). */
    protected InteractionResult feedCub(Player player, ItemStack stack) {
        if (stack.isEmpty() || getEdad() >= 80 || !MoCTools.isItemEdibleforCarnivores(stack)) {
            return null;
        }
        final boolean client = this.level().isClientSide();
        stack.shrink(1);
        if (!client && !getIsTamed()) {
            MoCTools.tameWithName(player, this);
        }
        this.setHealth(getMaxHealth());
        eatingAnimal();
        if (!client && !getIsAdult() && getEdad() < 100) {
            setEdad(getEdad() + 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public double getMountedYOffset() {
        double factor = ((0.086D * this.getEdad()) - 2.5D) / 10D;
        return this.getBbHeight() * factor;
    }

    @Override
    public int nameYOffset() {
        return (int) (((0.445D * this.getEdad()) + 15D) * -1);
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    public float getSizeFactor() {
        return getEdad() * 0.01F;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), getSizeFactor() * 0.1D, callback);
    }

    @Override
    public void dropMyStuff() {
        if (!this.level().isClientSide()) {
            dropArmor();
            MoCTools.dropSaddle(this, this.level());

            if (getIsChested()) {
                MoCTools.dropInventory(this, this.localchest);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(Items.CHEST));
                setIsChested(false);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", getIsRideable());
        tag.putBoolean("Chested", getIsChested());
        tag.putBoolean("Ghost", getIsGhost());
        tag.putInt("BearState", getBearState());
        if (getIsChested() && this.localchest != null) {
            this.localchest.saveInventoryToNBT(tag, "Items");
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setRideable(tag.getBooleanOr("Saddle", false));
        setIsChested(tag.getBooleanOr("Chested", false));
        setIsGhost(tag.getBooleanOr("Ghost", false));
        setBearState(tag.getIntOr("BearState", 0));
        if (getIsChested()) {
            this.localchest = new MoCAnimalChest("BigBearChest", 18);
            this.localchest.loadInventoryFromNBT(tag, "Items");
        }
    }
}
