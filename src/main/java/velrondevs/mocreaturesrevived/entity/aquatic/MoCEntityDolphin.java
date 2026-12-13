package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAquatic;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHeart;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import java.util.List;

public class MoCEntityDolphin extends MoCEntityTameableAquatic {

    public int gestationtime;
    private static final EntityDataAccessor<Boolean> IS_HUNGRY = SynchedEntityData.defineId(MoCEntityDolphin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_EATEN = SynchedEntityData.defineId(MoCEntityDolphin.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityDolphin(EntityType<? extends MoCEntityDolphin> type, Level level) {
        super(type, level);
        setEdad(60 + this.random.nextInt(100));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EntityAIPanicMoC(this, 1.3D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 1.0D, 30));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int i = this.random.nextInt(100);
            if (i <= 35) {
                setTypeMoC(1);
            } else if (i <= 60) {
                setTypeMoC(2);
            } else if (i <= 85) {
                setTypeMoC(3);
            } else if (i <= 96) {
                setTypeMoC(4);
            } else if (i <= 98) {
                setTypeMoC(5);
            } else {
                setTypeMoC(6);
            }
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "dolphin2.png";
            case 3 -> "dolphin3.png";
            case 4 -> "dolphin4.png";
            case 5 -> "dolphin5.png";
            case 6 -> "dolphin6.png";
            default -> "dolphin.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public int getMaxTemper() {
        return switch (getTypeMoC()) {
            case 1 -> 50;
            case 3 -> 150;
            case 4 -> 200;
            case 5 -> 250;
            case 6 -> 300;
            default -> 100;
        };
    }

    public int getInitialTemper() {
        return switch (getTypeMoC()) {
            case 2 -> 100;
            case 3 -> 150;
            case 4 -> 200;
            case 5 -> 250;
            case 6 -> 300;
            default -> 50;
        };
    }

    @Override
    public double getCustomSpeed() {
        return switch (getTypeMoC()) {
            case 2 -> 2.0D;
            case 3 -> 2.5D;
            case 4 -> 3.0D;
            case 5 -> 3.5D;
            case 6 -> 4.0D;
            default -> 1.5D;
        };
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_HUNGRY, false);
        builder.define(HAS_EATEN, false);
    }

    public boolean getIsHungry() {
        return this.entityData.get(IS_HUNGRY);
    }

    @Override
    public boolean getHasEaten() {
        return this.entityData.get(HAS_EATEN);
    }

    public void setIsHungry(boolean flag) {
        this.entityData.set(IS_HUNGRY, flag);
    }

    @Override
    public void setHasEaten(boolean flag) {
        this.entityData.set(HAS_EATEN, flag);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount) && this.level().getDifficulty() != Difficulty.PEACEFUL) {
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity living) {
                if (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this)) {
                    return true;
                }
                if (entity != this && this.getEdad() >= 100) {
                    setTarget(living);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !this.isVehicle();
    }

    /** Variante de la cría a partir de las de los padres (0 = al azar). */
    private int genetics(MoCEntityDolphin first, MoCEntityDolphin second) {
        if (first.getTypeMoC() == second.getTypeMoC()) {
            return first.getTypeMoC();
        }
        int i = first.getTypeMoC() + second.getTypeMoC();
        boolean flag = this.random.nextInt(3) == 0;
        boolean flag1 = this.random.nextInt(10) == 0;
        if (i < 5 && flag) {
            return i;
        }
        if ((i == 5 || i == 6) && flag1) {
            return i;
        }
        return 0;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_DOLPHIN_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_DOLPHIN_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_DOLPHIN_AMBIENT.get();
    }

    @Override
    protected SoundEvent getUpsetSound() {
        return MoCSounds.ENTITY_DOLPHIN_UPSET.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && MoCTools.isRawFish(stack)) {
            stack.shrink(1);
            if (!client) {
                setTemper(getTemper() + 25);
                if (getTemper() > getMaxTemper()) {
                    setTemper(getMaxTemper() - 1);
                }
                if (getHealth() + 15 > getMaxHealth()) {
                    this.setHealth(getMaxHealth());
                }
                if (!getIsAdult()) {
                    setEdad(getEdad() + 1);
                }
            }
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && MoCTools.isCookedFish(stack) && getIsTamed() && getIsAdult()) {
            stack.shrink(1);
            if (getHealth() + 25 > getMaxHealth()) {
                this.setHealth(getMaxHealth());
            }
            setHasEaten(true);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            return InteractionResult.SUCCESS;
        }

        if (!this.isVehicle()) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            return;
        }
        // crecimiento
        if (!getIsAdult() && this.random.nextInt(50) == 0) {
            setEdad(getEdad() + 1);
            if (getEdad() >= 150) {
                setAdult(true);
            }
        }
        if (!this.isVehicle() && this.deathTime == 0 && (!getIsTamed() || getIsHungry())) {
            ItemEntity fish = getClosestFish(this, 12D);
            if (fish != null) {
                MoveToNextEntity(fish);
                ItemEntity near = getClosestFish(this, 2D);
                if (this.random.nextInt(20) == 0 && near != null && this.deathTime == 0) {
                    near.discard();
                    setTemper(getTemper() + 25);
                    if (getTemper() > getMaxTemper()) {
                        setTemper(getMaxTemper() - 1);
                    }
                    this.setHealth(getMaxHealth());
                }
            }
        }
        breedDolphins();
    }

    private void breedDolphins() {
        if (!ReadyforParenting(this)) {
            return;
        }
        int i = 0;
        for (Entity entity : this.level().getEntities(this, getBoundingBox().expandTowards(8D, 2D, 8D))) {
            if (entity instanceof MoCEntityDolphin) {
                i++;
            }
        }
        if (i > 1) {
            return;
        }
        List<Entity> mates = this.level().getEntities(this, getBoundingBox().expandTowards(4D, 2D, 4D));
        for (Entity entity : mates) {
            if (!(entity instanceof MoCEntityDolphin mate) || entity == this) {
                continue;
            }
            if (!ReadyforParenting(this) || !ReadyforParenting(mate)) {
                continue;
            }
            if (this.random.nextInt(100) == 0) {
                this.gestationtime++;
            }
            if (this.gestationtime % 3 == 0) {
                MoCTools.sendToAllAround(this, new MoCMessageHeart(this.getId()));
            }
            if (this.gestationtime <= 50) {
                continue;
            }
            MoCEntityDolphin baby = MoCEntityTypes.DOLPHIN.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
            baby.setPos(this.getX(), this.getY(), this.getZ());
            if (this.level().addFreshEntity(baby)) {
                MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
                setHasEaten(false);
                mate.setHasEaten(false);
                this.gestationtime = 0;
                mate.gestationtime = 0;
                int babyType = genetics(this, mate);
                baby.setEdad(35);
                baby.setAdult(false);
                baby.setOwnerId(this.getOwnerId());
                baby.setTamed(true);
                Player owner = this.getOwnerId() == null ? null : this.level().getPlayerByUUID(this.getOwnerId());
                if (owner != null) {
                    MoCTools.tameWithName(owner, baby);
                }
                baby.setTypeInt(babyType);
                break;
            }
        }
    }

    public boolean ReadyforParenting(MoCEntityDolphin dolphin) {
        return dolphin.getVehicle() == null && this.getFirstPassenger() == null && dolphin.getIsTamed()
                && dolphin.getHasEaten() && dolphin.getIsAdult();
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    protected boolean usesNewAI() {
        return true;
    }

    @Override
    public float getSpeed() {
        return 0.15F;
    }

    @Override
    public boolean isMovementCeased() {
        return !isInWater();
    }

    @Override
    protected double minDivingDepth() {
        return 0.4D;
    }

    @Override
    protected double maxDivingDepth() {
        return 4.0D;
    }

    @Override
    public int getMaxEdad() {
        return 160;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = 0.8D;
        double x = this.getX() + dist * Math.sin(this.yBodyRot / 57.29578F);
        double z = this.getZ() - dist * Math.cos(this.yBodyRot / 57.29578F);
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);
    }

    @Override
    public double getMountedYOffset() {
        return this.getEdad() * 0.01F * (this.getBbHeight() * 0.3D);
    }
}
