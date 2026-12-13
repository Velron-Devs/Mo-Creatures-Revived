package velrondevs.mocreaturesrevived.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public abstract class MoCEntityTameableAquatic extends MoCEntityAquatic implements IMoCTameable {

    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER_UNIQUE_ID = SynchedEntityData.defineId(MoCEntityTameableAquatic.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Integer> PET_ID = SynchedEntityData.defineId(MoCEntityTameableAquatic.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(MoCEntityTameableAquatic.class, EntityDataSerializers.BOOLEAN);

    private boolean hasEaten;
    private int gestationtime;

    protected MoCEntityTameableAquatic(EntityType<? extends MoCEntityTameableAquatic> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UNIQUE_ID, Optional.empty());
        builder.define(PET_ID, -1);
        builder.define(TAMED, false);
    }

    @Override
    public int getOwnerPetId() {
        return this.entityData.get(PET_ID);
    }

    @Override
    public void setOwnerPetId(int i) {
        this.entityData.set(PET_ID, i);
    }

    @Override
    @Nullable
    public UUID getOwnerId() {
        return this.entityData.get(OWNER_UNIQUE_ID).map(EntityReference::getUUID).orElse(null);
    }

    @Override
    public void setOwnerId(@Nullable UUID uuid) {
        this.entityData.set(OWNER_UNIQUE_ID, Optional.ofNullable(uuid).map(EntityReference::of));
    }

    @Override
    public void setTamed(boolean flag) {
        this.entityData.set(TAMED, flag);
    }

    @Override
    public boolean getIsTamed() {
        return this.entityData.get(TAMED);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (entity != null && ((this.isVehicle() && entity == this.getVehicle())
                || (this.getVehicle() != null && entity == this.getVehicle()))) {
            return false;
        }
        if (usesNewAI()) {
            return super.hurtServer(serverLevel, source, amount);
        }

        // los jugadores no pueden dañar mascotas ajenas
        if (MoCConfig.enableOwnership && this.getOwnerId() != null && entity instanceof Player player
                && !player.getUUID().equals(this.getOwnerId()) && !MoCTools.isThisPlayerAnOP(player)) {
            return false;
        }

        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }
        return super.mobInteract(player, hand);
    }

    /** Debe ejecutarse siempre primero en los acuáticos domesticables. */
    @Override
    @Nullable
    public InteractionResult processTameInteract(Player player, InteractionHand hand) {
        if (!this.checkOwnershipMoC(player, hand)) {
            return InteractionResult.FAIL;
        }

        InteractionResult result = this.processPetItemsMoC(player, hand, true);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);

        if (!stack.isEmpty() && getIsTamed() && isMyHealFood(stack)) {
            stack.shrink(1);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            if (!client) {
                this.setHealth(getMaxHealth());
            }
            return InteractionResult.SUCCESS;
        }

        // se guarda en la red
        if (!stack.isEmpty() && stack.is(MoCItems.fishnet.get()) && this.canBeTrappedInNet()) {
            if (!client) {
                MoCPetMapData mapData = MoCTools.getPetMapData();
                MoCPetData petData = mapData == null ? null : mapData.getPetData(this.getOwnerId());
                if (petData != null) {
                    petData.setInAmulet(this.getOwnerPetId(), true);
                    mapData.setDirty();
                }
            }
            player.setItemInHand(hand, ItemStack.EMPTY);
            if (!client) {
                MoCTools.dropAmulet(this, 1, player);
                this.discardForcedMoC();
            }
            return InteractionResult.SUCCESS;
        }

        return null;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy() && getIsTamed() && getHealth() > 0 && !this.riderIsDisconnecting) {
            return;
        }
        super.remove(reason);
    }

    @Override
    public void setDead() {
        this.discard();
    }

    @Override
    public void discardForcedMoC() {
        super.remove(RemovalReason.DISCARDED);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        this.saveTameDataMoC(tag);
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        this.loadTameDataMoC(tag);
    }

    /** Sin domesticar, el jinete se baja al sumergirse. */
    @Override
    public boolean canBeRiddenUnderFluidType(FluidType type, Entity rider) {
        return this.getIsTamed();
    }

    @Override
    public boolean isRiderDisconnecting() {
        return this.riderIsDisconnecting;
    }

    @Override
    public void setRiderDisconnecting(boolean flag) {
        this.riderIsDisconnecting = flag;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && readytoBreed() && this.random.nextInt(100) == 0) {
            doBreeding();
        }
    }

    /** Evita que las mascotas desaparezcan dentro de bloques. */
    @Override
    public boolean isInWall() {
        return !this.getIsTamed() && super.isInWall();
    }

    protected void doBreeding() {
        this.doBreedingMoC();
    }

    @Override
    public void setHasEaten(boolean flag) {
        this.hasEaten = flag;
    }

    @Override
    public boolean getHasEaten() {
        return this.hasEaten;
    }

    @Override
    public void setGestationTime(int time) {
        this.gestationtime = time;
    }

    @Override
    public int getGestationTime() {
        return this.gestationtime;
    }
}
