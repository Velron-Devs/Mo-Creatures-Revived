package velrondevs.mocreaturesrevived.entity;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import velrondevs.mocreaturesrevived.entity.ai.PathNavigateFlyer;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;

import javax.annotation.Nullable;
import java.util.UUID;

public abstract class MoCEntityAmbient extends Animal implements IMoCEntity {

    private static final EntityDataAccessor<Boolean> ADULT = SynchedEntityData.defineId(MoCEntityAmbient.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(MoCEntityAmbient.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(MoCEntityAmbient.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME_STR = SynchedEntityData.defineId(MoCEntityAmbient.class, EntityDataSerializers.STRING);

    protected String texture = "blank.jpg";
    protected boolean riderIsDisconnecting;
    protected PathNavigation navigatorFlyer;

    protected MoCEntityAmbient(EntityType<? extends MoCEntityAmbient> type, Level level) {
        super(type, level);
        this.navigatorFlyer = new PathNavigateFlyer(this, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes();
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

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            if (isMovementCeased()) {
                this.getNavigation().stop();
            }
            this.getNavigation().tick();
        }
        super.aiStep();
    }

    public boolean swimmerEntity() {
        return false;
    }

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
        if (swimmerEntity()) {
            return false;
        }
        return super.isInWater();
    }

    public boolean canBreatheUnderwaterMoC() {
        return swimmerEntity();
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

    public void faceLocation(int i, int j, int k, float f) {
        MoCTools.faceLocation(this, i, j, k, f);
    }

    public void getMyOwnPath(Entity entity, float f) {
        Path path = this.getNavigation().createPath(entity, 0);
        if (path != null) {
            this.getNavigation().moveTo(path, 1D);
        }
    }

    public void Riding() {
        if (this.isVehicle() && this.getVehicle() instanceof Player player) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(1.0D, 0.0D, 1.0D))) {
                if (!entity.isRemoved()) {
                    entity.playerTouch(player);
                }
            }
            if (player.isShiftKeyDown() && !this.level().isClientSide()) {
                player.stopRiding();
            }
        }
    }

    protected void getPathOrWalkableBlock(Entity entity, float f) {
        MoCTools.getPathOrWalkableBlock(this, entity, f);
    }

    // ------------------------------------------------------------------ aparición

    /** Césped debajo y luz (antes getCanSpawnHereAnimal). */
    public boolean getCanSpawnHereAnimal(LevelAccessor level) {
        BlockPos pos = this.blockPosition();
        return level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) && level.getMaxLocalRawBrightness(pos) > 8;
    }

    public boolean getCanSpawnHereCreature(LevelAccessor level) {
        return this.getWalkTargetValue(this.blockPosition(), level) >= 0.0F;
    }

    public boolean getCanSpawnHereLiving(LevelAccessor level) {
        return level.isUnobstructed(this) && level.noCollision(this) && !level.containsAnyLiquid(this.getBoundingBox());
    }

    public boolean getCanSpawnHereAquatic(LevelAccessor level) {
        return level.isUnobstructed(this);
    }

    public boolean getCanSpawnHereJungle(LevelAccessor level) {
        if (getCanSpawnHereLiving(level)) {
            BlockPos pos = this.blockPosition();
            if (pos.getY() < 63) {
                return false;
            }
            BlockState state = level.getBlockState(pos.below());
            return state.is(Blocks.GRASS_BLOCK) || state.is(BlockTags.LEAVES);
        }
        return false;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        if (MoCTools.biomeName(level, this.blockPosition()).equals("jungle")) {
            return getCanSpawnHereJungle(level);
        }
        return getCanSpawnHereAnimal(level) && getCanSpawnHereCreature(level);
    }

    // ------------------------------------------------------------------ NBT

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        writeMoCData(tag);
        // copia en los datos persistentes: MoCPetData la usa para el registro de mascotas
        writeMoCData(MoCTools.getEntityData(this));
    }

    private void writeMoCData(ValueOutput tag) {
        tag.putBoolean("Adult", getIsAdult());
        tag.putInt("Edad", getEdad());
        tag.putString("Name", getPetName());
        tag.putInt("TypeInt", getTypeMoC());
    }

    private void writeMoCData(CompoundTag tag) {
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

    // ------------------------------------------------------------------ varios

    protected double myFallSpeed() {
        return 0.6D;
    }

    protected double flyerThrust() {
        return 0.3D;
    }

    protected float flyerFriction() {
        return 0.91F;
    }

    protected boolean selfPropelledFlyer() {
        return false;
    }

    public int getMaxTemper() {
        return 100;
    }

    public double getCustomSpeed() {
        return 0.8D;
    }

    public double getCustomJump() {
        return 0.4D;
    }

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

    public float getMoveSpeed() {
        return 0.7F;
    }

    public boolean isMyFavoriteFood(ItemStack stack) {
        return false;
    }

    public boolean isOnAir() {
        return this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ()))
                && this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 1.2D, this.getZ()));
    }

    public boolean getIsRideable() {
        return false;
    }

    public void setRideable(boolean flag) {
    }

    public boolean entitiesToIgnore(Entity entity) {
        return !(entity instanceof Mob) && !(entity instanceof Player) || entity instanceof Monster
                || (entity instanceof Player && this.getIsTamed())
                || entity instanceof MoCEntityKittyBed || entity instanceof MoCEntityLitterBox
                || (this.getIsTamed() && entity instanceof MoCEntityAnimal animal && animal.getIsTamed())
                || (entity instanceof Wolf && !MoCConfig.attackWolves)
                || (entity instanceof MoCEntityHorse && !MoCConfig.attackHorses)
                || (entity.getBbWidth() > this.getBbWidth() && entity.getBbHeight() > this.getBbHeight())
                || entity instanceof MoCEntityEgg;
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
        return entity instanceof LivingEntity && (entity.getBbWidth() >= 0.5D || entity.getBbHeight() >= 0.5D);
    }

    public boolean canBeTrappedInNet() {
        return this instanceof IMoCTameable && getIsTamed();
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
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
    public boolean isNotScared() {
        return false;
    }

    @Override
    public boolean isMovementCeased() {
        return getIsSitting();
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public double getDivingDepth() {
        return 0.5D;
    }

    @Override
    public void forceEntityJump() {
        this.jumpFromGround();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public int minFlyingHeight() {
        return 2;
    }

    @Override
    public int maxFlyingHeight() {
        return 4;
    }

    @Override
    public void travel(Vec3 input) {
        if (!getIsFlying()) {
            super.travel(input);
            return;
        }
        this.moveEntityWithHeadingFlying(input);
    }

    public void moveEntityWithHeadingFlying(Vec3 input) {
        if (this.isEffectiveAi()) {
            this.moveRelative(0.1F, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8999999761581421D));
            this.calculateEntityAnimation(false);
        } else {
            super.travel(input);
        }
    }

    public double getMountedYOffset() {
        return this.getBbHeight() * 0.75D;
    }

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
        boolean flag = super.startRiding(vehicle, force, sendEventAndTriggers);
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
}
