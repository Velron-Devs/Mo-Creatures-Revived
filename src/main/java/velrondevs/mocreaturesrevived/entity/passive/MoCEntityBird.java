package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityBird extends MoCEntityTameableAnimal {

    private boolean fleeing;
    public float wingb;
    public float wingc;
    public float wingd;
    public float winge;
    public float wingh;
    public boolean textureSet;
    private int jumpTimer;
    protected EntityAIWanderMoC2 wander;
    public static final String[] birdNames = {"Dove", "Crow", "Parrot", "Blue", "Canary", "Red"};
    private static final EntityDataAccessor<Boolean> PRE_TAMED = SynchedEntityData.defineId(MoCEntityBird.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_FLYING = SynchedEntityData.defineId(MoCEntityBird.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityBird(EntityType<? extends MoCEntityBird> type, Level level) {
        super(type, level);
        this.verticalCollision = true;
        this.wingb = 0.0F;
        this.wingc = 0.0F;
        this.wingh = 1.0F;
        this.fleeing = false;
        this.textureSet = false;
        setTamed(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIFleeFromEntityMoC(this,
                entity -> !(entity instanceof MoCEntityBird) && (entity.getBbHeight() > 0.4F || entity.getBbWidth() > 0.4F),
                6.0F, 1.D, 1.3D));
        this.goalSelector.addGoal(3, new EntityAIFollowOwnerPlayer(this, 0.8D, 2F, 10F));
        this.goalSelector.addGoal(4, this.wander = new EntityAIWanderMoC2(this, 1.0D, 80));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(6) + 1);
        }
    }

    @Override
    public ResourceLocation getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "birdwhite.png";
            case 2 -> "birdblack.png";
            case 3 -> "birdgreen.png";
            case 5 -> "birdyellow.png";
            case 6 -> "birdred.png";
            default -> "birdblue.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PRE_TAMED, false);
        builder.define(IS_FLYING, false);
    }

    public boolean getPreTamed() {
        return this.entityData.get(PRE_TAMED);
    }

    public void setPreTamed(boolean flag) {
        this.entityData.set(PRE_TAMED, flag);
    }

    @Override
    public boolean getIsFlying() {
        return this.entityData.get(IS_FLYING);
    }

    public void setIsFlying(boolean flag) {
        this.entityData.set(IS_FLYING, flag);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    private boolean FlyToNextEntity(Entity entity) {
        if (entity == null) {
            return false;
        }
        int i = Mth.floor(entity.getX());
        int j = Mth.floor(entity.getY());
        int k = Mth.floor(entity.getZ());
        faceLocation(i, j, k, 30F);
        Vec3 motion = this.getDeltaMovement();
        double motionX = motion.x;
        double motionY = motion.y;
        double motionZ = motion.z;
        if (Mth.floor(this.getY()) < j) {
            motionY += 0.15D;
        }
        if (this.getX() < entity.getX()) {
            if (entity.getX() - this.getX() > 0.5D) {
                motionX += 0.05D;
            }
        } else if (this.getX() - entity.getX() > 0.5D) {
            motionX -= 0.05D;
        }
        if (this.getZ() < entity.getZ()) {
            if (entity.getZ() - this.getZ() > 0.5D) {
                motionZ += 0.05D;
            }
        } else if (this.getZ() - entity.getZ() > 0.5D) {
            motionZ -= 0.05D;
        }
        this.setDeltaMovement(motionX, motionY, motionZ);
        return true;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_BIRD_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_BIRD_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (getTypeMoC()) {
            case 1 -> MoCSounds.ENTITY_BIRD_AMBIENT_WHITE.get();
            case 2 -> MoCSounds.ENTITY_BIRD_AMBIENT_BLACK.get();
            case 3 -> MoCSounds.ENTITY_BIRD_AMBIENT_GREEN.get();
            case 4 -> MoCSounds.ENTITY_BIRD_AMBIENT_BLUE.get();
            case 5 -> MoCSounds.ENTITY_BIRD_AMBIENT_YELLOW.get();
            default -> MoCSounds.ENTITY_BIRD_AMBIENT_RED.get();
        };
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player player) {
            return player.isShiftKeyDown() ? 0.2D : 0.45D;
        }
        return super.getYOffsetMoC();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide;
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getPreTamed() && !getIsTamed() && stack.is(Items.WHEAT_SEEDS)) {
            stack.shrink(1);
            if (!client) {
                MoCTools.tameWithName(player, this);
            }
            return InteractionResult.sidedSuccess(client);
        }

        if (!getIsTamed()) {
            return InteractionResult.PASS;
        }
        if (this.getVehicle() == null) {
            if (!client && this.startRiding(player)) {
                this.setYRot(player.getYRot());
            }
            return InteractionResult.sidedSuccess(client);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.winge = this.wingb;
        this.wingd = this.wingc;
        this.wingc = (float) (this.wingc + ((this.onGround() ? -1 : 4) * 0.3D));
        if (this.wingc < 0.0F) {
            this.wingc = 0.0F;
        }
        if (this.wingc > 1.0F) {
            this.wingc = 1.0F;
        }
        if (!this.onGround() && this.wingh < 1.0F) {
            this.wingh = 1.0F;
        }
        this.wingh = (float) (this.wingh * 0.9D);
        if (!this.onGround() && this.getDeltaMovement().y < 0.0D) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, 0.8D, 1.0D));
        }
        this.wingb += this.wingh * 2.0F;

        if (this.level().isClientSide) {
            return;
        }

        if (isMovementCeased() && getIsFlying()) {
            setIsFlying(false);
        }

        if (getIsFlying() && this.getNavigation().isDone() && !isMovementCeased() && this.getTarget() == null
                && this.random.nextInt(30) == 0) {
            this.wander.makeUpdate();
        }

        if (!getIsFlying() && !getIsTamed() && this.random.nextInt(10) == 0) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(4D, 4D, 4D))) {
                if (!(entity instanceof LivingEntity) || entity instanceof MoCEntityBird) {
                    continue;
                }
                if (entity.getBbWidth() >= 0.4F && entity.getBbHeight() >= 0.4F && this.hasLineOfSight(entity)) {
                    setIsFlying(true);
                    this.fleeing = true;
                    this.wander.makeUpdate();
                }
            }
        }

        if (!isMovementCeased() && !getIsFlying() && this.random.nextInt(getIsTamed() ? 1000 : 400) == 0) {
            setIsFlying(true);
            this.wander.makeUpdate();
        }

        if (getIsFlying() && this.random.nextInt(200) == 0) {
            setIsFlying(false);
        }

        if (this.fleeing && this.random.nextInt(50) == 0) {
            this.fleeing = false;
        }

        if (!this.fleeing) {
            ItemEntity seeds = getClosestItem(this, 12D, Items.WHEAT_SEEDS, Items.MELON_SEEDS);
            if (seeds != null) {
                FlyToNextEntity(seeds);
                ItemEntity near = getClosestItem(this, 1.0D, Items.WHEAT_SEEDS, Items.MELON_SEEDS);
                if (this.random.nextInt(50) == 0 && near != null) {
                    near.discard();
                    setPreTamed(true);
                }
            }
        }
        if (this.random.nextInt(10) == 0 && this.isEyeInFluid(FluidTags.WATER)) {
            WingFlap();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getVehicle() != null) {
            this.setYRot(this.getVehicle().getYRot());
        }

        if (this.getVehicle() instanceof Player player) {
            player.fallDistance = 0.0F;
            if (player.getDeltaMovement().y < -0.1D) {
                player.setDeltaMovement(player.getDeltaMovement().multiply(1.0D, 0.6D, 1.0D));
            }
        }

        if (--this.jumpTimer <= 0 && this.onGround()
                && (Math.abs(this.getDeltaMovement().x) > 0.05D || Math.abs(this.getDeltaMovement().z) > 0.05D)) {
            float velX = Mth.sin(this.getYRot() * Mth.DEG_TO_RAD);
            float velZ = Mth.cos(this.getYRot() * Mth.DEG_TO_RAD);
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x - 0.2F * velX, 0.25D, motion.z + 0.2F * velZ);
            this.jumpTimer = 15;
        }
    }

    private void WingFlap() {
        double motionX = 0D;
        double motionZ = 0D;
        if (this.random.nextInt(30) == 0) {
            motionX += 0.2D;
        }
        if (this.random.nextInt(30) == 0) {
            motionX -= 0.2D;
        }
        if (this.random.nextInt(30) == 0) {
            motionZ += 0.2D;
        }
        if (this.random.nextInt(30) == 0) {
            motionZ -= 0.2D;
        }
        this.setDeltaMovement(this.getDeltaMovement().add(motionX, 0.05D, motionZ));
    }

    @Override
    public int nameYOffset() {
        return -40;
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.WHEAT_SEEDS) || stack.is(Items.MELON_SEEDS));
    }

    @Override
    public boolean isNotScared() {
        return getIsTamed();
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public int maxFlyingHeight() {
        return getIsTamed() ? 4 : 6;
    }

    @Override
    public int minFlyingHeight() {
        return 2;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }
}
