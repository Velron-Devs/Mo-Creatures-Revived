package velrondevs.mocreaturesrevived.entity.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityOgre;
import velrondevs.mocreaturesrevived.registry.MoCItems;

public class MoCEntityLitterBox extends Mob {

    public int littertime;
    private static final EntityDataAccessor<Boolean> PICKED_UP = SynchedEntityData.defineId(MoCEntityLitterBox.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> USED_LITTER = SynchedEntityData.defineId(MoCEntityLitterBox.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityLitterBox(EntityType<? extends MoCEntityLitterBox> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D);
    }

    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/litterbox.png");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PICKED_UP, false);
        builder.define(USED_LITTER, false);
    }

    public boolean getPickedUp() {
        return this.entityData.get(PICKED_UP);
    }

    public boolean getUsedLitter() {
        return this.entityData.get(USED_LITTER);
    }

    public void setPickedUp(boolean flag) {
        this.entityData.set(PICKED_UP, flag);
    }

    public void setUsedLitter(boolean flag) {
        this.entityData.set(USED_LITTER, flag);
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
        if (stack.is(ItemTags.PICKAXES)) {
            if (!client) {
                player.getInventory().add(new ItemStack(MoCItems.litterbox.get()));
                this.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                        (((this.random.nextFloat() - this.random.nextFloat()) * 0.7F) + 1.0F) * 2.0F);
                this.discard();
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.SAND) || stack.is(Items.RED_SAND)) {
            stack.shrink(1);
            setUsedLitter(false);
            this.littertime = 0;
            return InteractionResult.SUCCESS;
        }
        if (this.getVehicle() == null && !client && this.startRiding(player)) {
            setPickedUp(true);
            this.setYRot(player.getYRot());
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
    public void tick() {
        super.tick();
        if (this.onGround()) {
            setPickedUp(false);
        }
        if (this.level().isClientSide()) {
            return;
        }
        if (getUsedLitter()) {
            this.littertime++;
            // la arena usada atrae a los monstruos cercanos
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(12D, 4D, 12D))) {
                if (!(entity instanceof Monster monster)) {
                    continue;
                }
                monster.setTarget(this);
                if (monster instanceof Creeper creeper) {
                    creeper.setSwellDir(-1);
                }
                if (monster instanceof MoCEntityOgre ogre) {
                    ogre.smashCounter = 0;
                }
            }
        }
        if (this.littertime > 5000) {
            setUsedLitter(false);
            this.littertime = 0;
        }
        if (this.isPassenger()) {
            MoCTools.dismountSneakingPlayer(this);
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
        setUsedLitter(tag.getBooleanOr("UsedLitter", false));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("UsedLitter", getUsedLitter());
    }
}
