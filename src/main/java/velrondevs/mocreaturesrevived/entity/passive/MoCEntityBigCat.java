package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHelper;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityBigCat extends MoCEntityTameableAnimal {

    public int mouthCounter;
    public int tailCounter;
    public int wingFlapCounter;
    public MoCAnimalChest localchest;
    protected String chestName = "BigCatChest";
    private int tCounter;
    private float fTransparency;
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityBigCat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_AMULET = SynchedEntityData.defineId(MoCEntityBigCat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(MoCEntityBigCat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GHOST = SynchedEntityData.defineId(MoCEntityBigCat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(MoCEntityBigCat.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityBigCat(EntityType<? extends MoCEntityBigCat> type, Level level) {
        super(type, level);
        setEdad(45);
        setAdult(this.random.nextInt(4) != 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(5, new EntityAIFollowOwnerPlayer(this, 1D, 2F, 10F));
        this.goalSelector.addGoal(2, new EntityAIWanderMoC2(this, 0.8D, 30));
        this.targetSelector.addGoal(3, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
        this.targetSelector.addGoal(4, new EntityAIHunt(this, Animal.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 8.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    public void selectType() {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
        this.setHealth(getMaxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(calculateAttackDmg());
        this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(getAttackRange());
        if (getIsAdult()) {
            setEdad(getMaxEdad());
        }
    }

    @Override
    public double getCustomSpeed() {
        return 2D;
    }

    public float calculateMaxHealth() {
        return 20F;
    }

    public double calculateAttackDmg() {
        return 5D;
    }

    public double getAttackRange() {
        return 6D;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RIDEABLE, false);
        builder.define(SITTING, false);
        builder.define(GHOST, false);
        builder.define(HAS_AMULET, false);
        builder.define(CHESTED, false);
    }

    public boolean getHasAmulet() {
        return this.entityData.get(HAS_AMULET);
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(SITTING);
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

    public void setHasAmulet(boolean flag) {
        this.entityData.set(HAS_AMULET, flag);
    }

    public void setSitting(boolean flag) {
        this.entityData.set(SITTING, flag);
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
    public boolean hurt(DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (this.isVehicle() && entity != null && entity == this.getVehicle()) {
            return false;
        }

        if (super.hurt(source, amount)) {
            if (getIsTamed() && entity instanceof Player) {
                return false;
            }
            if (entity != this && entity instanceof LivingEntity living
                    && this.level().getDifficulty() != Difficulty.PEACEFUL) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    protected SoundEvent getDeathSound() {
        openMouth();
        return getIsAdult() ? MoCSounds.ENTITY_LION_DEATH.get() : MoCSounds.ENTITY_LION_DEATH_BABY.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return getIsAdult() ? MoCSounds.ENTITY_LION_HURT.get() : MoCSounds.ENTITY_LION_HURT_BABY.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return getIsAdult() ? MoCSounds.ENTITY_LION_AMBIENT.get() : MoCSounds.ENTITY_LION_AMBIENT_BABY.get();
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            if (getHasAmulet()) {
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.medallion.get()));
                setHasAmulet(false);
            }

            if (getIsTamed() && !getIsGhost() && this.random.nextInt(4) == 0) {
                this.spawnGhost();
            }
        }
        super.die(source);
    }

    public void spawnGhost() {
        String name = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath();
        Mob creature = MoCTools.createMoCEntity(this.level(), name);
        if (creature instanceof MoCEntityBigCat ghost) {
            ghost.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(ghost);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());
            ghost.setOwnerId(this.getOwnerId());
            ghost.setTamed(true);
            Player player = this.level().getNearestPlayer(this, 24D);
            if (player != null) {
                MoCTools.tameWithName(player, ghost);
            }

            ghost.setAdult(false);
            ghost.setEdad(1);
            ghost.setTypeMoC(this.getTypeMoC());
            ghost.selectType();
            ghost.setIsGhost(true);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        final boolean client = this.level().isClientSide;
        if (!client) {
            setSprinting(this.getTarget() != null);
        }

        if (client) { // contadores de animación
            if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
                this.mouthCounter = 0;
            }
            if (this.random.nextInt(250) == 0) {
                moveTail();
            }
            if (this.tailCounter > 0 && ++this.tailCounter > 10 && this.random.nextInt(15) == 0) {
                this.tailCounter = 0;
            }
        } else {
            if (getIsGhost() && getEdad() > 0 && getEdad() < 10 && this.random.nextInt(5) == 0) {
                setEdad(getEdad() + 1);
                if (getEdad() == 9) {
                    setEdad(getMaxEdad());
                    setAdult(true);
                }
            }
            if (!getIsGhost() && getEdad() < 10) {
                this.setDead();
            }
        }

        if (!client && isFlyer() && isOnAir()) {
            float myFlyingSpeed = MoCTools.getMyMovementSpeed(this);
            int wingFlapFreq = (int) (25 - (myFlyingSpeed * 10));
            if (!this.isVehicle() || wingFlapFreq < 5) {
                wingFlapFreq = 5;
            }
            if (this.random.nextInt(wingFlapFreq) == 0) {
                wingFlap();
            }
        }

        if (isFlyer()) {
            if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
                this.wingFlapCounter = 0;
            }
            if (!client && this.wingFlapCounter == 5) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_WINGFLAP.get());
            }
        }

        if (this.random.nextInt(300) == 0 && this.getHealth() <= getMaxHealth() && this.deathTime == 0 && !client) {
            this.setHealth(getHealth() + 1);
        }

        if (!client && this.deathTime == 0 && !isMovementCeased()) {
            ItemEntity item = MoCTools.getClosestItemEntity(this, this, 12D,
                    stack -> stack.is(Items.PORKCHOP) || MoCTools.isRawFish(stack));
            if (item != null) {
                float f = item.distanceTo(this);
                if (f > 2.0F) {
                    getMyOwnPath(item, f);
                }
                if (f < 2.0F) {
                    item.discard();
                    this.setHealth(getMaxHealth());
                    setHasEaten(true);
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
                }
            }
        }
    }

    @Override
    public boolean readytoBreed() {
        return !this.getIsGhost() && super.readytoBreed();
    }

    public void wingFlap() {
        if (this.level().isClientSide) {
            return;
        }
        if (this.wingFlapCounter == 0) {
            this.wingFlapCounter = 1;
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
        }
    }

    @Override
    public boolean isNotScared() {
        return getIsAdult() || getEdad() > 80;
    }

    @Override
    public boolean isReadyToHunt() {
        return getIsAdult() && !this.isMovementCeased();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), getSizeFactor() * 0.1D, callback);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", getIsRideable());
        tag.putBoolean("Sitting", getIsSitting());
        tag.putBoolean("Chested", getIsChested());
        tag.putBoolean("Ghost", getIsGhost());
        tag.putBoolean("Amulet", getHasAmulet());
        if (getIsChested() && this.localchest != null) {
            tag.put("Items", this.localchest.saveInventoryToNBT(this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setRideable(tag.getBoolean("Saddle"));
        setSitting(tag.getBoolean("Sitting"));
        setIsChested(tag.getBoolean("Chested"));
        setIsGhost(tag.getBoolean("Ghost"));
        setHasAmulet(tag.getBoolean("Amulet"));
        if (getIsChested()) {
            this.localchest = new MoCAnimalChest(this.chestName, 18);
            this.localchest.loadInventoryFromNBT(tag.getList("Items", Tag.TAG_COMPOUND), this.registryAccess());
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide;
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && !getIsTamed() && getHasEaten() && !getIsAdult() && stack.is(MoCItems.medallion.get())) {
            if (!client) {
                setHasAmulet(true);
                MoCTools.tameWithName(player, this);
            }
            stack.shrink(1);
            return InteractionResult.sidedSuccess(client);
        }

        if (!stack.isEmpty() && getIsTamed() && !getHasAmulet() && stack.is(MoCItems.medallion.get())) {
            if (!client) {
                setHasAmulet(true);
            }
            stack.shrink(1);
            return InteractionResult.sidedSuccess(client);
        }

        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.whip.get())) {
            setSitting(!getIsSitting());
            return InteractionResult.sidedSuccess(client);
        }
        if (!stack.isEmpty() && getIsTamed() && MoCTools.isItemEdibleforCarnivores(stack)) {
            stack.shrink(1);
            this.setHealth(getMaxHealth());
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            setIsHunting(false);
            setHasEaten(true);
            return InteractionResult.sidedSuccess(client);
        }
        if (!stack.isEmpty() && getIsTamed() && !getIsRideable() && getEdad() > 80
                && (stack.is(Items.SADDLE) || stack.is(MoCItems.horsesaddle.get()))) {
            stack.shrink(1);
            setRideable(true);
            return InteractionResult.sidedSuccess(client);
        }

        if (!stack.isEmpty() && this.getIsGhost() && this.getIsTamed() && stack.is(MoCItems.amuletghost.get())) {
            player.setItemInHand(hand, ItemStack.EMPTY);
            if (!client) {
                MoCPetMapData mapData = MoCTools.getPetMapData();
                MoCPetData petData = mapData == null ? null : mapData.getPetData(this.getOwnerId());
                if (petData != null) {
                    petData.setInAmulet(this.getOwnerPetId(), true);
                    mapData.setDirty();
                }
                this.dropMyStuff();
                MoCTools.dropAmulet(this, 3, player);
                this.discardForcedMoC();
            }
            return InteractionResult.sidedSuccess(client);
        }

        if (!stack.isEmpty() && getIsTamed() && getIsAdult() && !getIsChested() && stack.is(Items.CHEST)) {
            stack.shrink(1);
            setIsChested(true);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            return InteractionResult.sidedSuccess(client);
        }

        if (getIsChested() && player.isShiftKeyDown()) {
            if (this.localchest == null) {
                this.localchest = new MoCAnimalChest(this.chestName, 18);
            }
            if (!client) {
                player.openMenu(this.localchest);
            }
            return InteractionResult.sidedSuccess(client);
        }

        return super.mobInteract(player, hand);
    }

    /** Monta al jugador si el felino está ensillado y es adulto. Devuelve null si no aplica. */
    protected InteractionResult rideIfPossibleMoC(Player player) {
        if (!getIsRideable() || !getIsAdult() || (getIsChested() && player.isShiftKeyDown()) || this.isVehicle()) {
            return null;
        }
        final boolean client = this.level().isClientSide;
        if (!client && player.startRiding(this)) {
            player.setYRot(this.getYRot());
            player.setXRot(this.getXRot());
            setSitting(false);
        }
        return InteractionResult.sidedSuccess(client);
    }

    /** Consume una esencia, devuelve el frasco y cambia la variante. */
    protected InteractionResult useEssenceMoC(Player player, InteractionHand hand, int newType) {
        final ItemStack stack = player.getItemInHand(hand);
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        } else {
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
        setTypeMoC(newType);
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Regla de presas común: las crías pequeñas no atacan, ni a los de su especie ni a los grandes. */
    protected boolean canHuntMoC(LivingEntity entity, Class<? extends MoCEntityBigCat> ownKind, float maxSize) {
        if (!this.getIsAdult() && this.getEdad() < this.getMaxEdad() * 0.8D) {
            return false;
        }
        if (ownKind.isInstance(entity)) {
            return false;
        }
        return entity.getBbHeight() < maxSize && entity.getBbWidth() < maxSize;
    }

    @Override
    public float getSizeFactor() {
        return getEdad() * 0.01F;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        if (isFlyer()) {
            return false;
        }
        float i = (float) (Math.ceil(distance - 3F) / 2F);
        if (!this.level().isClientSide && i > 0) {
            i /= 2;
            if (i > 1F) {
                hurt(this.damageSources().fall(), i);
            }
            if (this.isVehicle() && i > 1F) {
                for (Entity entity : this.getIndirectPassengers()) {
                    entity.hurt(this.damageSources().fall(), i);
                }
            }
            BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ());
            BlockState state = this.level().getBlockState(below);
            if (!state.isAir() && !this.isSilent()) {
                SoundType soundType = state.getSoundType(this.level(), below, this);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundType.getStepSound(),
                        this.getSoundSource(), soundType.getVolume() * 0.5F, soundType.getPitch() * 0.75F);
            }
        }
        return false;
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    public boolean hasMane() {
        return false;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    public boolean hasSaberTeeth() {
        return false;
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 3) { // aleteo
            this.wingFlapCounter = 1;
        }
    }

    @Override
    public void makeEntityJump() {
        if (this.isFlyer()) {
            wingFlap();
        }
        super.makeEntityJump();
    }

    @Override
    public void dropMyStuff() {
        if (!this.level().isClientSide) {
            dropArmor();
            MoCTools.dropSaddle(this, this.level());

            if (getIsChested()) {
                MoCTools.dropInventory(this, this.localchest);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(Items.CHEST));
                setIsChested(false);
            }
        }
    }

    public boolean getHasStinger() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        double factor = ((0.0833D * this.getEdad()) - 2.5D) / 10D;
        return this.getBbHeight() * factor;
    }

    /** Transparencia parpadeante del fantasma. */
    public float tFloat() {
        if (++this.tCounter > 30) {
            this.tCounter = 0;
            this.fTransparency = this.random.nextFloat() * (0.4F - 0.2F) + 0.15F;
        }
        if (this.getEdad() < 10) {
            return 0F;
        }
        return this.fTransparency;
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
    public float getSpeed() {
        return isSprinting() ? 0.37F : 0.18F;
    }
}
