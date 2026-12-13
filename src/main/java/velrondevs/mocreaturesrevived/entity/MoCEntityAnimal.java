package velrondevs.mocreaturesrevived.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIMoverHelperMoC;
import velrondevs.mocreaturesrevived.entity.ai.PathNavigateFlyer;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class MoCEntityAnimal extends Animal implements IMoCEntity {

    protected boolean divePending;
    protected boolean jumpPending;
    protected int temper;
    protected boolean isEntityJumping;
    // lo usa MoCPlayerTracker para evitar duplicados al desconectarse un jugador montado
    protected boolean riderIsDisconnecting;
    public float moveSpeed;
    /** Nombre del archivo dentro de textures/models/. */
    protected String texture;
    private int huntingCounter;
    protected boolean isTameable;
    protected PathNavigation navigatorWater;
    protected PathNavigation navigatorFlyer;

    private double divingDepth;
    private boolean randomAttributesUpdated; // actualiza divingDepth al cargar el mundo

    private static final EntityDataAccessor<Boolean> ADULT = SynchedEntityData.defineId(MoCEntityAnimal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(MoCEntityAnimal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(MoCEntityAnimal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME_STR = SynchedEntityData.defineId(MoCEntityAnimal.class, EntityDataSerializers.STRING);

    protected MoCEntityAnimal(EntityType<? extends MoCEntityAnimal> type, Level level) {
        super(type, level);
        this.riderIsDisconnecting = false;
        this.isTameable = false;
        this.texture = "blank.jpg";
        this.navigatorWater = new WaterBoundPathNavigation(this, level);
        this.moveControl = new EntityAIMoverHelperMoC(this);
        this.navigatorFlyer = new PathNavigateFlyer(this, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // los atributos de animal incluyen TEMPT_RANGE, que exige TemptGoal
        return Animal.createAnimalAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.MAX_HEALTH, 20.0D);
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

    /** Elige textura y variante. Se llama al aparecer. */
    @Override
    public void selectType() {
        setTypeMoC(1);
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT);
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
    public boolean renderName() {
        return MoCConfig.displayPetName && !getPetName().isEmpty() && !this.isVehicle() && this.getVehicle() == null;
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

    @Override
    public boolean getIsTamed() {
        return false;
    }

    @Override
    public int getOwnerPetId() {
        return 0;
    }

    @Override
    public void setOwnerPetId(int petId) {
    }

    @Override
    @Nullable
    public UUID getOwnerId() {
        return null;
    }

    public boolean getIsJumping() {
        return this.isEntityJumping;
    }

    public void setIsJumping(boolean flag) {
        this.isEntityJumping = flag;
    }

    /** Equivalente a canDespawn() de 1.12.2. */
    protected boolean canDespawnMoC() {
        return MoCConfig.forceDespawns && !getIsTamed();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return canDespawnMoC();
    }

    protected LivingEntity getClosestEntityLiving(Entity entity, double d) {
        return MoCTools.getClosestLiving(this, entity, d, this::entitiesToIgnore);
    }

    public LivingEntity getClosestTarget(Entity entity, double d) {
        double d1 = -1D;
        LivingEntity result = null;
        for (Entity entity1 : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, d, d))) {
            if (!(entity1 instanceof LivingEntity living) || entity1 == entity || entity1 == entity.getVehicle()
                    || entity1 instanceof Player || entity1 instanceof Monster
                    || this.getBbHeight() <= entity1.getBbHeight() || this.getBbWidth() <= entity1.getBbWidth()) {
                continue;
            }
            // (coordenadas cruzadas tal como en el original)
            double d2 = entity1.distanceToSqr(entity.getY(), entity.getZ(), entity.getDeltaMovement().x);
            if ((d < 0.0D || d2 < d * d) && (d1 == -1D || d2 < d1) && living.hasLineOfSight(entity)) {
                d1 = d2;
                result = living;
            }
        }
        return result;
    }

    protected LivingEntity getClosestSpecificEntity(Entity entity, Class<? extends Mob> myClass, double d) {
        double d1 = -1D;
        LivingEntity result = null;
        for (Entity entity1 : this.level().getEntities(entity, entity.getBoundingBox().expandTowards(d, d, d))) {
            if (!myClass.isAssignableFrom(entity1.getClass())) {
                continue;
            }
            double d2 = entity1.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if ((d < 0.0D || d2 < d * d) && (d1 == -1D || d2 < d1)) {
                d1 = d2;
                result = (LivingEntity) entity1;
            }
        }
        return result;
    }

    public boolean entitiesToIgnore(Entity entity) {
        return !(entity instanceof Mob) || entity instanceof Monster
                || entity instanceof MoCEntityKittyBed || entity instanceof MoCEntityLitterBox
                || (this.getIsTamed() && entity instanceof IMoCEntity moc && moc.getIsTamed())
                || (entity instanceof Wolf && !MoCConfig.attackWolves)
                || (entity instanceof MoCEntityHorse && !MoCConfig.attackHorses)
                || entity.getBbWidth() >= this.getBbWidth() || entity.getBbHeight() >= this.getBbHeight()
                || entity instanceof MoCEntityEgg || (entity instanceof IMoCEntity && !MoCConfig.enableHunters);
    }

    /** Busca una entidad descrita por entitiesToInclude a distancia d. */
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
    public void aiStep() {
        if (!this.level().isClientSide()) {
            if (rideableEntity() && this.isVehicle()) {
                Riding();
            }

            if (isMovementCeased()) {
                this.getNavigation().stop();
            }
            if (getEdad() == 0) {
                setEdad(getMaxEdad() - 10); // corrige criaturas diminutas generadas por error
            }
            if (!getIsAdult() && this.random.nextInt(300) == 0 && getEdad() <= getMaxEdad()) {
                setEdad(getEdad() + 1);
                if (getEdad() >= getMaxEdad()) {
                    setAdult(true);
                }
            }

            if (MoCConfig.enableHunters && this.isReadyToHunt() && !this.getIsHunting() && this.random.nextInt(500) == 0) {
                setIsHunting(true);
            }

            if (getIsHunting() && ++this.huntingCounter > 50) {
                setIsHunting(false);
            }

            this.getNavigation().tick();
        }

        if (this.isInWater() && this.isAmphibian()) {
            if (this.random.nextInt(500) == 0 || !this.randomAttributesUpdated) {
                this.setNewDivingDepth();
                this.randomAttributesUpdated = true;
            }
        }

        if (this.canRidePlayer() && this.isPassenger()) {
            MoCTools.dismountSneakingPlayer(this);
        }
        this.resetLove();
        super.aiStep();
    }

    public int getMaxEdad() {
        return 100;
    }

    @Override
    public boolean isNotScared() {
        return false;
    }

    public boolean swimmerEntity() {
        return false;
    }

    /** Antes isSwimming(). */
    public boolean isSwimmingMoC() {
        return this.isEyeInFluid(FluidTags.WATER);
    }

    public boolean isMyAphrodisiac(Item item) {
        return false;
    }

    /** Suelta armadura, inventario, montura, etc. */
    public void dropMyStuff() {
    }

    public boolean isMyHealFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isInWater() {
        if (isAmphibian()) {
            return MoCTools.isWaterInBox(this.level(), this.getBoundingBox().expandTowards(0.0D, -0.2D, 0.0D));
        }
        return super.isInWater();
    }

    public boolean canBreatheUnderwaterMoC() {
        return isAmphibian();
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        if (canBreatheUnderwaterMoC() && type == NeoForgeMod.WATER_TYPE.value()) {
            return false;
        }
        return super.canDrownInFluidType(type);
    }

    public ItemEntity getClosestItem(Entity entity, double d, Item item, Item item1) {
        return MoCTools.getClosestItemEntity(this, entity, d, stack -> stack.is(item) || stack.is(item1));
    }

    public ItemEntity getClosestEntityItem(Entity entity, double d) {
        return MoCTools.getClosestItemEntity(this, entity, d, stack -> true);
    }

    public ItemEntity getClosestFood(Entity entity, double d) {
        return MoCTools.getClosestItemEntity(this, entity, d, MoCTools::isItemEdible);
    }

    public void faceLocation(int i, int j, int k, float f) {
        MoCTools.faceLocation(this, i, j, k, f);
    }

    public void getMyOwnPath(Entity entity, float f) {
        Path path = this.getNavigation().createPath(entity, 0);
        if (path != null) {
            this.getNavigation().moveTo(path, 1D);
        }
    }

    /** Pasa colisiones al jinete en entidades montadas. */
    public void Riding() {
        if (this.isVehicle() && this.getVehicle() instanceof Player player) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(1.0D, 0.0D, 1.0D))) {
                if (entity.isRemoved()) {
                    continue;
                }
                entity.playerTouch(player);
                if (!(entity instanceof Monster monster)) {
                    continue;
                }
                if (distanceTo(entity) < 2.0F && this.random.nextInt(10) == 0) {
                    hurt(this.damageSources().mobAttack(monster), (float) monster.getAttributeValue(Attributes.ATTACK_DAMAGE));
                }
            }
            if (player.isShiftKeyDown()) {
                this.makeEntityDive();
            }
        }
    }

    protected void getPathOrWalkableBlock(Entity entity, float f) {
        MoCTools.getPathOrWalkableBlock(this, entity, f);
    }

    public MoCEntityAnimal spawnBabyAnimal(AgeableMob mob) {
        return null;
    }

    // ------------------------------------------------------------------ aparición

    public boolean getCanSpawnHereCreature(LevelAccessor level) {
        return this.getWalkTargetValue(this.blockPosition(), level) >= 0.0F;
    }

    public boolean getCanSpawnHereLiving(LevelAccessor level) {
        return level.isUnobstructed(this) && level.noCollision(this) && !level.containsAnyLiquid(this.getBoundingBox());
    }

    /** Reglas vanilla de animal de 1.12.2: césped debajo y luz. */
    public boolean getCanSpawnHereAnimal(LevelAccessor level) {
        BlockPos pos = this.blockPosition();
        return level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) && level.getRawBrightness(pos, 0) > 8
                && getCanSpawnHereCreature(level);
    }

    public boolean getCanSpawnHereJungle(LevelAccessor level) {
        return level.isUnobstructed(this) && level.noCollision(this);
    }

    private boolean getCanSpawnHereMoCBiome(LevelAccessor level) {
        if (getCanSpawnHereLiving(level)) {
            BlockPos pos = this.blockPosition();
            if (pos.getY() < 50) {
                return false;
            }
            BlockState state = level.getBlockState(pos.below());
            return state.is(MoCBlocks.mocDirt.get()) || state.is(MoCBlocks.mocGrass.get()) || MoCTools.isLeaves(state);
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        String biome = MoCTools.biomeName(level, this.blockPosition());
        if (level instanceof ServerLevelAccessor server && server.getLevel().dimension() != Level.OVERWORLD
                && !biome.contains("wyvern")) {
            return getCanSpawnHereCreature(level) && getCanSpawnHereLiving(level);
        }
        if (biome.contains("jungle")) {
            return getCanSpawnHereJungle(level);
        }
        if (biome.contains("wyvern")) {
            return getCanSpawnHereMoCBiome(level);
        }
        return getCanSpawnHereAnimal(level);
    }

    // ------------------------------------------------------------------ NBT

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

    // ------------------------------------------------------------------ movimiento y monta

    @Override
    public void travel(Vec3 input) {
        if (this.isVehicle() && this.getFirstPassenger() instanceof LivingEntity passenger) {
            this.moveWithRider((float) input.x, (float) input.y, (float) input.z, passenger);
            return;
        }
        if ((this.isAmphibian() && isInWater()) || (this.isFlyer() && getIsFlying())) {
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
        if (this.isVehicle() && !getIsTamed()) {
            this.moveEntityWithRiderUntamed(strafe, forward, passenger);
            return;
        }
        boolean flySelfPropelled = selfPropelledFlyer() && isOnAir(); // como el avestruz negro
        boolean flyingMount = isFlyer() && this.isVehicle() && getIsTamed() && !this.onGround() && isOnAir();
        this.setYRot(passenger.getYRot());
        this.yRotO = this.getYRot();
        this.setXRot(passenger.getXRot() * 0.5F);
        this.setRot(this.getYRot(), this.getXRot());
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.yBodyRot;
        if (!selfPropelledFlyer() || (selfPropelledFlyer() && !isOnAir())) {
            strafe = (float) (passenger.xxa * 0.5F * this.getCustomSpeed());
            forward = (float) (passenger.zza * this.getCustomSpeed());
        }

        if (this.jumpPending && isFlyer()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0D, flyerThrust(), 0D));
            this.jumpPending = false;

            if (flySelfPropelled) {
                float velX = Mth.sin(this.getYRot() * Mth.DEG_TO_RAD);
                float velZ = Mth.cos(this.getYRot() * Mth.DEG_TO_RAD);
                this.setDeltaMovement(this.getDeltaMovement().add(-0.5F * velX, 0D, 0.5F * velZ));
            }
        } else if (this.jumpPending && !getIsJumping()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, getCustomJump() * 2, motion.z);
            setIsJumping(true);
            this.jumpPending = false;
        }

        if (this.divePending) {
            this.divePending = false;
            this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.3D, 0D));
        }
        if (flyingMount) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.moveRelative(this.flyerFriction() / 10F, new Vec3(strafe, vertical, forward));
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * this.flyerFriction(), motion.y * this.myFallSpeed() - 0.055D,
                    motion.z * this.flyerFriction());
            this.calculateEntityAnimation(false);
        } else {
            this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
            super.travel(new Vec3(strafe, vertical, forward));
        }
        if (this.onGround()) {
            setIsJumping(false);
            this.divePending = false;
            this.jumpPending = false;
        }
    }

    /** Comportamiento de la montura sin domesticar: se encabrita y puede acabar domesticada. */
    public void moveEntityWithRiderUntamed(float strafe, float forward, LivingEntity passenger) {
        if (this.isVehicle() && !getIsTamed()) {
            if (this.random.nextInt(5) == 0 && !getIsJumping() && this.jumpPending) {
                this.setDeltaMovement(this.getDeltaMovement().add(0D, getCustomJump(), 0D));
                setIsJumping(true);
                this.jumpPending = false;
            }
            if (this.random.nextInt(10) == 0) {
                this.setDeltaMovement(this.getDeltaMovement().add(this.random.nextDouble() / 30D, 0D, this.random.nextDouble() / 10D));
            }
            if (!this.level().isClientSide()) {
                move(MoverType.SELF, this.getDeltaMovement());
            }
            if (!this.level().isClientSide() && this.random.nextInt(50) == 0) {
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

    /** Solo las monturas domesticadas las controla el cliente del jinete. */
    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.getIsTamed() && this.getFirstPassenger() instanceof Player player ? player : null;
    }

    /** Altura del asiento (antes getMountedYOffset()). */
    public double getMountedYOffset() {
        return this.getBbHeight() * 0.75D;
    }

    /** Desplazamiento vertical al montar sobre un jugador (antes getYOffset()). */
    public double getYOffsetMoC() {
        return 0.14D;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0D, getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D), 0D);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (vehicle instanceof Player) {
            return MoCTools.playerRiderOffset(vehicle, getYOffsetMoC());
        }
        return super.getVehicleAttachmentPoint(vehicle);
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force, boolean sendEventAndTriggers) {
        boolean flag = vehicle instanceof Player carrier && !this.level().isClientSide()
                ? MoCTools.mountOnPlayer(this, carrier, force, sendEventAndTriggers)
                : super.startRiding(vehicle, force, sendEventAndTriggers);
        if (flag && vehicle instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetPassengersPacket(player));
        }
        return flag;
    }

    @Override
    public void removeVehicle() {
        Entity vehicle = this.getVehicle();
        super.removeVehicle();
        if (vehicle instanceof ServerPlayer player && player.connection != null) {
            player.connection.send(new ClientboundSetPassengersPacket(player));
        }
    }

    /** Altura máxima de vuelo autónomo. */
    @Override
    public int maxFlyingHeight() {
        return 5;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    /** Velocidad de caída de las monturas voladoras. */
    protected double myFallSpeed() {
        return 0.6D;
    }

    /** Empuje vertical de las monturas voladoras. */
    protected double flyerThrust() {
        return 0.3D;
    }

    /** Frenado en X y Z de las monturas voladoras. */
    protected float flyerFriction() {
        return 0.91F;
    }

    /** Vuelo alternativo: el jugador solo controla el aleteo. */
    protected boolean selfPropelledFlyer() {
        return false;
    }

    @Override
    public void makeEntityJump() {
        this.jumpPending = true;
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

    /** Velocidad de la montura. */
    public double getCustomSpeed() {
        return 0.6D;
    }

    /** Potencia de salto de la montura. */
    public double getCustomJump() {
        return 0.4D;
    }

    /** Sonido cuando una montura sin domesticar se encabrita. */
    protected SoundEvent getAngrySound() {
        return null;
    }

    public boolean rideableEntity() {
        return false;
    }

    @Override
    public int nameYOffset() {
        return -80;
    }

    public void repelMobs(Entity entity, double dist, Level level) {
        MoCTools.repelMobs(entity, dist, level);
    }

    public void faceItem(int i, int j, int k, float f) {
        MoCTools.faceItem(this, i, j, k, f);
    }

    public float adjustRotation(float current, float target, float max) {
        return MoCTools.adjustRotation(current, target, max);
    }

    public boolean isFlyingAlone() {
        return false;
    }

    /** Comida que la hace seguir al jugador. */
    public boolean isMyFavoriteFood(ItemStack stack) {
        return false;
    }

    @Override
    public void makeEntityDive() {
        this.divePending = true;
    }

    public boolean isOnAir() {
        return this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ()))
                && this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 1.2D, this.getZ()));
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            dropMyStuff();
        }
        super.die(source);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (isNotScared()) {
            LivingEntity previous = this.getTarget();
            boolean flag = super.hurtServer(serverLevel, source, amount);
            setTarget(previous);
            return flag;
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    public boolean getIsRideable() {
        return false;
    }

    public void setRideable(boolean flag) {
    }

    public int getArmorType() {
        return 0;
    }

    /** Suelta la armadura si la tiene. */
    public void dropArmor() {
    }

    public boolean canBeTrappedInNet() {
        return this instanceof IMoCTameable && getIsTamed();
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return this.getBbHeight() >= entity.getBbHeight() && this.getBbWidth() >= entity.getBbWidth();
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

    public boolean isReadyToHunt() {
        return false;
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
    public boolean isMovementCeased() {
        return getIsSitting() || this.isVehicle();
    }

    public boolean getIsHunting() {
        return this.huntingCounter != 0;
    }

    public void setIsHunting(boolean flag) {
        this.huntingCounter = flag ? this.random.nextInt(30) + 1 : 0;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return !getIsTamed() && this.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity killed, DamageSource damageSource) {
        if (!(killed instanceof Player)) {
            MoCTools.destroyDrops(this, 3D);
        }
        return super.killedEntity(level, killed, damageSource);
    }

    @Override
    public PathNavigation getNavigation() {
        if (this.navigatorWater != null && this.isInWater() && this.isAmphibian()) {
            return this.navigatorWater;
        }
        if (this.navigatorFlyer != null && this.isFlyer() && getIsFlying()) {
            return this.navigatorFlyer;
        }
        return super.getNavigation();
    }

    public boolean isAmphibian() {
        return false;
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
        return 0.2D;
    }

    protected double maxDivingDepth() {
        return 1.0D;
    }

    @Override
    public void forceEntityJump() {
        this.jumpFromGround();
    }

    /** Animales que pueden montarse sobre el jugador (ratones, serpientes, tortugas, aves). */
    public boolean canRidePlayer() {
        return false;
    }
}
