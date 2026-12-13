package velrondevs.mocreaturesrevived.entity.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.block.MoCBlockKittyBedMarker;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;

public class MoCEntityKittyBed extends Mob {

    public float milklevel;
    /** Posición del bloque marcador (puesto de trabajo del cuidador de mascotas), o null si no tiene. */
    @Nullable
    private BlockPos markerPos;
    private static final EntityDataAccessor<Boolean> HAS_MILK = SynchedEntityData.defineId(MoCEntityKittyBed.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_FOOD = SynchedEntityData.defineId(MoCEntityKittyBed.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PICKED_UP = SynchedEntityData.defineId(MoCEntityKittyBed.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SHEET_COLOR = SynchedEntityData.defineId(MoCEntityKittyBed.class, EntityDataSerializers.INT);

    public MoCEntityKittyBed(EntityType<? extends MoCEntityKittyBed> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D);
    }

    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/fullkittybed.png");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_MILK, false);
        builder.define(HAS_FOOD, false);
        builder.define(PICKED_UP, false);
        builder.define(SHEET_COLOR, 0);
    }

    public boolean getHasFood() {
        return this.entityData.get(HAS_FOOD);
    }

    public boolean getHasMilk() {
        return this.entityData.get(HAS_MILK);
    }

    public boolean getPickedUp() {
        return this.entityData.get(PICKED_UP);
    }

    public int getSheetColor() {
        return this.entityData.get(SHEET_COLOR);
    }

    public void setHasFood(boolean flag) {
        this.entityData.set(HAS_FOOD, flag);
    }

    public void setHasMilk(boolean flag) {
        this.entityData.set(HAS_MILK, flag);
    }

    public void setPickedUp(boolean flag) {
        this.entityData.set(PICKED_UP, flag);
    }

    public void setSheetColor(int color) {
        this.entityData.set(SHEET_COLOR, color);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.0F;
    }

    /** No recibe daño (salvo el que ignora la invulnerabilidad, como el vacío). */
    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.MILK_BUCKET)) {
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTYBED_POURINGMILK.get());
            setHasMilk(true);
            setHasFood(false);
            return InteractionResult.SUCCESS;
        }
        if (!stack.isEmpty() && !getHasFood() && stack.is(MoCItems.petfood.get())) {
            stack.shrink(1);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTYBED_POURINGFOOD.get());
            setHasMilk(false);
            setHasFood(true);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ItemTags.PICKAXES)) {
            if (!client) {
                player.getInventory().add(new ItemStack(MoCItems.kittybed[getSheetColor()].get()));
                this.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                        (((this.random.nextFloat() - this.random.nextFloat()) * 0.7F) + 1.0F) * 2.0F);
                this.discard();
            }
            return InteractionResult.SUCCESS;
        }
        if (this.getVehicle() == null && !client && this.startRiding(player)) {
            this.setYRot(player.getYRot());
            setPickedUp(true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        if (this.getVehicle() != null || !this.onGround() || !MoCConfig.staticLitter) {
            if (!this.level().isClientSide()) {
                super.move(type, movement);
            }
        }
    }

    @Override
    public void aiStep() {
        this.xxa = 0.0F;
        this.zza = 0.0F;
        super.aiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.onGround()) {
            setPickedUp(false);
        }
        if ((getHasMilk() || getHasFood()) && this.isVehicle() && !this.level().isClientSide()) {
            this.milklevel += 0.003F;
            if (this.milklevel > 2.0F) {
                this.milklevel = 0.0F;
                setHasMilk(false);
                setHasFood(false);
            }
        }
        if (this.isPassenger() && !this.level().isClientSide()) {
            MoCTools.dismountSneakingPlayer(this);
        }
        if (!this.level().isClientSide()) {
            updateMarker();
        }
    }

    @Nullable
    public BlockPos getMarkerPos() {
        return this.markerPos;
    }

    /** Solo al destruirse o cambiar de dimensión: al descargarse el chunk el marcador se queda. */
    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && (reason.shouldDestroy() || reason == RemovalReason.CHANGED_DIMENSION)) {
            releaseMarker();
        }
        super.remove(reason);
    }

    /** Pone, mueve o quita el marcador según dónde esté la cama apoyada. */
    private void updateMarker() {
        BlockPos target = this.isAlive() && !this.isPassenger() && this.onGround() ? findMarkerPos() : null;
        if (this.markerPos != null && !this.markerPos.equals(target)) {
            releaseMarker();
        }
        if (target != null) {
            if (!this.level().getBlockState(target).is(MoCBlocks.kittyBedMarker.get())) {
                this.level().setBlockAndUpdate(target, MoCBlocks.kittyBedMarker.get().defaultBlockState());
            }
            this.markerPos = target;
        }
    }

    /** El bloque de la cama o, si está ocupado (alfombra, losa, hierba), el de encima. */
    @Nullable
    private BlockPos findMarkerPos() {
        BlockPos pos = this.blockPosition();
        for (BlockPos candidate : new BlockPos[] {pos, pos.above()}) {
            BlockState state = this.level().getBlockState(candidate);
            if (state.isAir() || state.is(MoCBlocks.kittyBedMarker.get())) {
                return candidate;
            }
        }
        return null;
    }

    private void releaseMarker() {
        BlockPos old = this.markerPos;
        this.markerPos = null;
        // otra cama puede estar compartiendo el mismo bloque
        if (old != null && this.level().getBlockState(old).is(MoCBlocks.kittyBedMarker.get())
                && !MoCBlockKittyBedMarker.isClaimed(this.level(), old, this)) {
            this.level().removeBlock(old, false);
        }
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0D, dimensions.height() * 0.75D, 0D);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (vehicle instanceof Player) {
            return MoCTools.playerRiderOffset(vehicle, vehicle.isShiftKeyDown() ? 0.25D : 0.5D);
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

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setHasMilk(tag.getBooleanOr("HasMilk", false));
        setSheetColor(tag.getIntOr("SheetColour", 0));
        setHasFood(tag.getBooleanOr("HasFood", false));
        this.milklevel = tag.getFloatOr("MilkLevel", 0.0F);
        this.markerPos = tag.read("MarkerPos", BlockPos.CODEC).orElse(null);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HasMilk", getHasMilk());
        tag.putInt("SheetColour", getSheetColor());
        tag.putBoolean("HasFood", getHasFood());
        tag.putFloat("MilkLevel", this.milklevel);
        tag.storeNullable("MarkerPos", BlockPos.CODEC, this.markerPos);
    }
}
