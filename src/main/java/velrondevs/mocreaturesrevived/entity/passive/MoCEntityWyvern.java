package velrondevs.mocreaturesrevived.entity.passive;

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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/** 1-4 wyverns comunes, 5 madre, 6 no muerto, 7 luz, 8 oscuridad, 9-12 wyverns extra. */
public class MoCEntityWyvern extends MoCEntityTameableAnimal {

    public MoCAnimalChest localchest;
    public int mouthCounter;
    public int wingFlapCounter;
    public int diveCounter;
    public static final String[] wyvernNames = {"Jungle", "Swamp", "Savanna", "Sand", "Mother", "Undead", "Light", "Dark", "Arctic",
            "Cave", "Mountain", "Sea"};

    protected EntityAIWanderMoC2 wander;
    private int transformType;
    private int transformCounter;
    private int tCounter;
    private float fTransparency;
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GHOST = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARMOR_TYPE = SynchedEntityData.defineId(MoCEntityWyvern.class, EntityDataSerializers.INT);

    public MoCEntityWyvern(EntityType<? extends MoCEntityWyvern> type, Level level) {
        super(type, level);
        setAdult(false);
        setTamed(false);

        if (this.random.nextInt(6) == 0) {
            setEdad(50 + this.random.nextInt(50));
        } else {
            setEdad(80 + this.random.nextInt(20));
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(4, this.wander = new EntityAIWanderMoC2(this, 1.0D, 80));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
        this.targetSelector.addGoal(2, new EntityAIHunt(this, Animal.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RIDEABLE, false); // montura puesta
        builder.define(SITTING, false);
        builder.define(CHESTED, false);
        builder.define(FLYING, false);
        builder.define(GHOST, false);
        builder.define(ARMOR_TYPE, 0); // 0 nada, 1 hierro, 2 oro, 3 diamante, 4 cristalina
    }

    @Override
    public boolean getIsFlying() {
        return this.entityData.get(FLYING);
    }

    public void setIsFlying(boolean flag) {
        this.entityData.set(FLYING, flag);
    }

    @Override
    public int getArmorType() {
        return this.entityData.get(ARMOR_TYPE);
    }

    @Override
    public void setArmorType(int i) {
        this.entityData.set(ARMOR_TYPE, i);
    }

    @Override
    public boolean getIsRideable() {
        return this.entityData.get(RIDEABLE);
    }

    @Override
    public void setRideable(boolean flag) {
        this.entityData.set(RIDEABLE, flag);
    }

    public boolean getIsChested() {
        return this.entityData.get(CHESTED);
    }

    public void setIsChested(boolean flag) {
        this.entityData.set(CHESTED, flag);
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(SITTING);
    }

    public void setSitting(boolean flag) {
        this.entityData.set(SITTING, flag);
    }

    @Override
    public boolean getIsGhost() {
        return this.entityData.get(GHOST);
    }

    public void setIsGhost(boolean flag) {
        this.entityData.set(GHOST, flag);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            if (this.random.nextInt(5) == 0) {
                setTypeMoC(5);
            } else {
                int i = this.random.nextInt(100);
                if (i <= 12) {
                    setTypeMoC(1);
                } else if (i <= 24) {
                    setTypeMoC(2);
                } else if (i <= 36) {
                    setTypeMoC(3);
                } else if (i <= 48) {
                    setTypeMoC(4);
                } else if (i <= 60) {
                    setTypeMoC(9);
                } else if (i <= 72) {
                    setTypeMoC(10);
                } else if (i <= 84) {
                    setTypeMoC(11);
                } else if (i <= 95) {
                    setTypeMoC(12);
                } else {
                    setTypeMoC(5);
                }
            }
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
        this.setHealth(getMaxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(calculateAttackDmg());
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    public double calculateMaxHealth() {
        return switch (getTypeMoC()) {
            case 6, 7, 8 -> 60D;
            case 5 -> 80D;
            case 13 -> 100D;
            default -> 40D;
        };
    }

    public double calculateAttackDmg() {
        return switch (getTypeMoC()) {
            case 6, 7, 8, 13 -> 8D;
            case 5 -> 12D;
            default -> 5D;
        };
    }

    @Override
    public Identifier getTexture() {
        if (this.transformCounter != 0 && this.transformType > 5) {
            String newText = "wyverndark.png";
            if (this.transformType == 6) {
                newText = "wyvernundead.png";
            }
            if (this.transformType == 7) {
                newText = "wyvernlight.png";
            }

            if ((this.transformCounter % 5) == 0
                    || (this.transformCounter > 50 && (this.transformCounter % 3) == 0)
                    || (this.transformCounter > 75 && (this.transformCounter % 4) == 0)) {
                return texture(newText);
            }
        }

        return texture(switch (getTypeMoC()) {
            case 1 -> "wyvernjungle.png";
            case 2 -> "wyvernmix.png";
            case 3 -> "wyvernsand.png";
            case 4 -> "wyvernsun.png";
            case 5 -> "wyvernmother.png";
            case 6 -> "wyvernundead.png";
            case 7 -> "wyvernlight.png";
            case 8 -> "wyverndark.png";
            case 9 -> "wyvernarctic.png";
            case 10 -> "wyverncave.png";
            case 11 -> "wyvernmountain.png";
            case 12 -> "wyvernsea.png";
            default -> "wyvernsun.png";
        });
    }

    private static Identifier texture(String name) {
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public void transform(int tType) {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), tType));
        }
        this.transformType = tType;
        this.transformCounter = 1;
    }

    @Override
    public void aiStep() {
        if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
            this.wingFlapCounter = 0;
        }
        if (this.wingFlapCounter == 5 && !this.level().isClientSide()) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_WYVERN_WINGFLAP.get());
        }

        if (this.transformCounter > 0) {
            if (this.transformCounter == 40) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_TRANSFORM.get());
            }

            if (++this.transformCounter > 100) {
                this.transformCounter = 0;
                if (this.transformType != 0 && !this.level().isClientSide()) {
                    setTypeMoC(this.transformType);
                    selectType();
                }
            }
        }

        if (!this.level().isClientSide()) {
            if (!isMovementCeased() && !this.getIsTamed() && this.random.nextInt(300) == 0) {
                setIsFlying(!getIsFlying());
            }
            if (isMovementCeased() && getIsFlying()) {
                setIsFlying(false);
            }

            if (getTarget() != null && (!this.getIsTamed() || this.getVehicle() != null) && !isMovementCeased()
                    && this.random.nextInt(20) == 0) {
                setIsFlying(true);
            }
            if (!getIsTamed() && this.level().dimension().equals(MoCreaturesRevived.WYVERN_LAIR) && this.random.nextInt(50) == 0
                    && this.getY() < 10D) {
                this.discard();
            }

            if (getIsFlying() && this.getNavigation().isDone() && !isMovementCeased() && this.getTarget() == null
                    && this.random.nextInt(30) == 0) {
                this.wander.makeUpdate();
            }

            Vec3 motion = this.getDeltaMovement();
            if (motion.y > 0.5D) { // evita comprobar cajas de colisión enormes
                this.setDeltaMovement(motion.x, 0.5D, motion.z);
            }

            if (isOnAir()) {
                float myFlyingSpeed = MoCTools.getMyMovementSpeed(this);
                int wingFlapFreq = (int) (25 - (myFlyingSpeed * 10));
                if (!this.isVehicle() || wingFlapFreq < 5) {
                    wingFlapFreq = 5;
                }
                if (this.random.nextInt(wingFlapFreq) == 0) {
                    wingFlap();
                }
            }

            if (getIsGhost() && getEdad() > 0 && getEdad() < 10 && this.random.nextInt(5) == 0) {
                setEdad(getEdad() + 1);
                if (getEdad() == 9) {
                    setEdad(140);
                    setAdult(true);
                }
            }
        } else {
            if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
                this.mouthCounter = 0;
            }

            if (this.diveCounter > 0 && ++this.diveCounter > 5) {
                this.diveCounter = 0;
            }
        }
        super.aiStep();
    }

    public void wingFlap() {
        if (this.wingFlapCounter == 0) {
            this.wingFlapCounter = 1;
            if (!this.level().isClientSide()) {
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
            }
        }
    }

    @Override
    public float getSizeFactor() {
        return getEdad() * 0.01F;
    }

    @Override
    public boolean isFlyingAlone() {
        return getIsFlying() && !this.isVehicle();
    }

    @Override
    public int maxFlyingHeight() {
        if (getIsTamed()) {
            return 5;
        }
        return 18;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    private void giveBottle(Player player, InteractionHand hand, ItemStack stack) {
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        } else {
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
    }

    private void equipArmor(ItemStack stack, int armor) {
        if (getArmorType() == 0) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_ON.get());
        }
        dropArmor();
        setArmorType(armor);
        stack.shrink(1);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        final InteractionResult success = InteractionResult.SUCCESS;

        if (!stack.isEmpty() && stack.is(MoCItems.whip.get()) && getIsTamed() && !this.isVehicle()) {
            setSitting(!getIsSitting());
            return success;
        }

        if (!stack.isEmpty() && !getIsRideable() && getEdad() > 90 && this.getIsTamed()
                && (stack.is(Items.SADDLE) || stack.is(MoCItems.horsesaddle.get()))) {
            stack.shrink(1);
            setRideable(true);
            return success;
        }

        if (!stack.isEmpty() && this.getIsTamed() && getEdad() > 90) {
            if (stack.is(Items.IRON_HORSE_ARMOR)) {
                equipArmor(stack, 1);
                return success;
            }
            if (stack.is(Items.GOLDEN_HORSE_ARMOR)) {
                equipArmor(stack, 2);
                return success;
            }
            if (stack.is(Items.DIAMOND_HORSE_ARMOR)) {
                equipArmor(stack, 3);
                return success;
            }
            if (!getIsChested() && stack.is(Items.CHEST)) {
                stack.shrink(1);
                setIsChested(true);
                MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
                return success;
            }
        }

        if (getIsChested() && player.isShiftKeyDown()) {
            if (this.localchest == null) {
                this.localchest = new MoCAnimalChest("WyvernChest", 9);
            }
            if (!client) {
                player.openMenu(this.localchest);
            }
            return success;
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
            return success;
        }

        // esencia de luz sobre un wyvern común: deja un huevo
        if (!stack.isEmpty() && !this.getIsGhost() && stack.is(MoCItems.essencelight.get()) && getIsTamed() && getEdad() > 90
                && getTypeMoC() < 5) {
            giveBottle(player, hand, stack);
            if (!client) {
                layEgg(player, getTypeMoC() + 49);
            }
            return success;
        }

        // las esencias transforman a la madre
        if (!stack.isEmpty() && this.transformCounter == 0 && !this.getIsGhost() && getTypeMoC() == 5 && getIsTamed()) {
            int newType = 0;
            if (stack.is(MoCItems.essenceundead.get())) {
                newType = 6;
            } else if (stack.is(MoCItems.essencelight.get())) {
                newType = 7;
            } else if (stack.is(MoCItems.essencedarkness.get())) {
                newType = 8;
            }
            if (newType != 0) {
                giveBottle(player, hand, stack);
                if (!client) {
                    transform(newType);
                }
                return success;
            }
        }

        if (this.getIsRideable() && getEdad() > 90 && (!this.getIsChested() || !player.isShiftKeyDown()) && !this.isVehicle()) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                setSitting(false);
            }
            return success;
        }

        return super.mobInteract(player, hand);
    }

    private void layEgg(Player player, int eggType) {
        MoCEntityEgg egg = MoCEntityTypes.EGG.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
        if (egg == null) {
            return;
        }
        egg.setEggType(eggType);
        egg.setPos(player.getX(), player.getY(), player.getZ());
        this.level().addFreshEntity(egg);
        egg.setDeltaMovement(egg.getDeltaMovement().add(
                (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                this.random.nextFloat() * 0.05F,
                (this.random.nextFloat() - this.random.nextFloat()) * 0.3F));
    }

    /** Suelta la armadura puesta. */
    @Override
    public void dropArmor() {
        if (this.level().isClientSide()) {
            return;
        }
        int i = getArmorType();
        if (i != 0) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
        }

        ItemStack armor = switch (i) {
            case 1 -> new ItemStack(Items.IRON_HORSE_ARMOR);
            case 2 -> new ItemStack(Items.GOLDEN_HORSE_ARMOR);
            case 3 -> new ItemStack(Items.DIAMOND_HORSE_ARMOR);
            default -> ItemStack.EMPTY;
        };
        if (!armor.isEmpty()) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), armor);
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
        }
        setArmorType(0);
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_WYVERN_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return MoCSounds.ENTITY_WYVERN_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return MoCSounds.ENTITY_WYVERN_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public boolean isMovementCeased() {
        return this.isVehicle() || getIsSitting();
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return this.getBbHeight() * 0.85D * getSizeFactor();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = getSizeFactor() * 0.3D;
        double angle = MoCTools.realAngle(this.yBodyRot - 90F) / 57.29578F;
        double x = this.getX() - (dist * Math.cos(angle));
        double z = this.getZ() - (dist * Math.sin(angle));
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (target instanceof Player && !shouldAttackPlayers()) {
            return false;
        }
        openMouth();
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag && target instanceof Player player && this.random.nextInt(3) == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        }
        return flag;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (entity != null && (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this))) {
            return false;
        }
        if (super.hurtServer(serverLevel, source, amount)) {
            if (getIsTamed() && entity instanceof Player) {
                return false;
            }

            if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers()) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", getIsRideable());
        tag.putBoolean("Chested", getIsChested());
        tag.putInt("ArmorType", getArmorType());
        tag.putBoolean("isSitting", getIsSitting());
        tag.putBoolean("isGhost", getIsGhost());
        if (getIsChested() && this.localchest != null) {
            this.localchest.saveInventoryToNBT(tag, "Items");
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setRideable(tag.getBooleanOr("Saddle", false));
        setIsChested(tag.getBooleanOr("Chested", false));
        setArmorType(tag.getIntOr("ArmorType", 0));
        setSitting(tag.getBooleanOr("isSitting", false));
        setIsGhost(tag.getBooleanOr("isGhost", false));
        if (getIsChested()) {
            this.localchest = new MoCAnimalChest("WyvernChest", 14);
            this.localchest.loadInventoryFromNBT(tag, "Items");
        }
    }

    @Override
    public int nameYOffset() {
        int yOff = getEdad() * -1;
        if (yOff < -120) {
            yOff = -120;
        }
        if (getIsSitting()) {
            yOff += 25;
        }
        return yOff;
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(MoCItems.ratRaw.get()) || stack.is(MoCItems.rawTurkey.get()));
    }

    private void openMouth() {
        if (!this.level().isClientSide()) {
            this.mouthCounter = 1;
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
        }
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 1) { // abrir la boca
            this.mouthCounter = 1;
        }
        if (animationType == 2) { // picado montado
            this.diveCounter = 1;
        }
        if (animationType == 3) {
            this.wingFlapCounter = 1;
        }
        if (animationType > 5 && animationType < 9) { // transformación 6 - 8
            this.transformType = animationType;
            this.transformCounter = 1;
        }
    }

    @Override
    public void makeEntityDive() {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 2));
        }
        super.makeEntityDive();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int chance = MoCConfig.wyvernEggDropChance;
        if (getTypeMoC() == 5) { // las madres sueltan huevos más a menudo
            chance = MoCConfig.motherWyvernEggDropChance;
        }
        if (this.random.nextInt(100) < chance) {
            MoCTools.spawnAtLocation(this, MoCItemEgg.stackOf(getTypeMoC() + 49));
        }
    }

    @Override
    public boolean isPickable() {
        return !this.isVehicle() && super.isPickable();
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
    public float getAdjustedYOffset() {
        if (getIsSitting()) {
            return 0.4F;
        }
        return 0F;
    }

    @Override
    public double getCustomSpeed() {
        if (this.isVehicle()) {
            return 1.0D;
        }
        return 0.8D;
    }

    @Override
    public int getMaxEdad() {
        return switch (getTypeMoC()) {
            case 5 -> 180;
            case 6, 7, 8 -> 160;
            default -> 120;
        };
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return getTypeMoC() == 6 || getIsGhost() || super.isInvertedHealAndHarm();
    }

    @Override
    public boolean isReadyToHunt() {
        return !this.isMovementCeased() && !this.isVehicle();
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntityWyvern) && entity.getBbHeight() <= 1D && entity.getBbWidth() <= 1D;
    }

    @Override
    protected double flyerThrust() {
        return 0.6D;
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.4F;
        }
        return super.getSpeed();
    }

    @Override
    protected float flyerFriction() {
        if (getTypeMoC() == 5 || getTypeMoC() == 6 || getTypeMoC() == 7 || getTypeMoC() == 8 || this.getIsGhost()) {
            return 0.96F;
        }
        return 0.94F;
    }

    @Override
    public void makeEntityJump() {
        wingFlap();
        super.makeEntityJump();
    }

    @Override
    public boolean shouldAttackPlayers() {
        return !getIsTamed() && super.shouldAttackPlayers();
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            if (getTypeMoC() == 6) {
                MoCTools.spawnMaggots(this.level(), this);
            }

            if (!getIsGhost() && getIsTamed() && this.random.nextInt(4) == 0) {
                spawnGhost();
            }
        }
        super.die(source);
    }

    private void spawnGhost() {
        MoCEntityWyvern ghost = MoCEntityTypes.WYVERN.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
        if (ghost == null) {
            return;
        }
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
        ghost.setTypeMoC(getTypeMoC());
        ghost.selectType();
        ghost.setIsGhost(true);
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
    public boolean canBeTrappedInNet() {
        return this.getIsTamed() && !this.getIsGhost();
    }
}
