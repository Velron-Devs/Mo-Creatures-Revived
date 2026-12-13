package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityBunny extends MoCEntityTameableAnimal {

    private int bunnyReproduceTickerA;
    private int bunnyReproduceTickerB;
    private int jumpTimer;
    private static final EntityDataAccessor<Boolean> HAS_EATEN = SynchedEntityData.defineId(MoCEntityBunny.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityBunny(EntityType<? extends MoCEntityBunny> type, Level level) {
        super(type, level);
        setAdult(true);
        setTamed(false);
        setEdad(50 + this.random.nextInt(15));
        if (this.random.nextInt(4) == 0) {
            setAdult(false);
        }
        this.bunnyReproduceTickerA = this.random.nextInt(64);
        this.bunnyReproduceTickerB = 0;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EntityAIFollowOwnerPlayer(this, 0.8D, 6F, 5F));
        this.goalSelector.addGoal(2, new EntityAIPanicMoC(this, 1.0D));
        this.goalSelector.addGoal(3, new EntityAIFleeFromPlayer(this, 1.0D, 4D));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAS_EATEN, false);
    }

    @Override
    public boolean getHasEaten() {
        return this.entityData.get(HAS_EATEN);
    }

    @Override
    public void setHasEaten(boolean flag) {
        this.entityData.set(HAS_EATEN, flag);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();

        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(5) + 1);
        }
    }

    @Override
    public boolean checkSpawningBiome() {
        if (this.level().getBiome(this.blockPosition()).is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(3); // conejos blancos de nieve
        }
        return true;
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "bunnyb.png";
            case 3 -> "bunnyc.png";
            case 4 -> "bunnyd.png";
            case 5 -> "bunnye.png";
            default -> "bunny.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_RABBIT_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_RABBIT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && stack.is(Items.GOLDEN_CARROT) && !getHasEaten()) {
            stack.shrink(1);
            setHasEaten(true);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            return InteractionResult.SUCCESS;
        }
        if (this.getVehicle() == null) {
            if (!client && this.startRiding(player)) {
                this.setYRot(player.getYRot());
                if (!getIsTamed()) {
                    MoCTools.tameWithName(player, this);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getVehicle() != null) {
            this.setYRot(this.getVehicle().getYRot());
        }
        if (this.level().isClientSide()) {
            return;
        }
        if (--this.jumpTimer <= 0 && this.onGround()
                && (Math.abs(this.getDeltaMovement().x) > 0.05D || Math.abs(this.getDeltaMovement().z) > 0.05D)) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.3D, this.getDeltaMovement().z);
            this.jumpTimer = 15;
        }

        if (!getIsTamed() || !getIsAdult() || !getHasEaten() || this.getVehicle() != null) {
            return;
        }
        if (this.bunnyReproduceTickerA < 1023) {
            this.bunnyReproduceTickerA++;
        } else if (this.bunnyReproduceTickerB < 127) {
            this.bunnyReproduceTickerB++;
        } else {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(4.0D, 4.0D, 4.0D))) {
                if (!(entity instanceof MoCEntityBunny mate) || entity == this) {
                    continue;
                }
                if (mate.getVehicle() != null || mate.bunnyReproduceTickerA < 1023 || !mate.getIsAdult() || !mate.getHasEaten()) {
                    continue;
                }
                MoCEntityBunny baby = MoCEntityTypes.BUNNY.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
                if (baby == null) {
                    break;
                }
                baby.setPos(this.getX(), this.getY(), this.getZ());
                baby.setAdult(false);
                int babyType = this.getTypeMoC();
                if (this.random.nextInt(2) == 0) {
                    babyType = mate.getTypeMoC();
                }
                baby.setTypeMoC(babyType);
                this.level().addFreshEntity(baby);
                MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
                proceed();
                mate.proceed();
                break;
            }
        }
    }

    public void proceed() {
        setHasEaten(false);
        this.bunnyReproduceTickerB = 0;
        this.bunnyReproduceTickerA = this.random.nextInt(64);
    }

    @Override
    public int nameYOffset() {
        return -40;
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.CARROT);
    }

    /** Para que los conejos usados como gorro no reciban daño. */
    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (this.getVehicle() != null) {
            return false;
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public boolean isNotScared() {
        return getIsTamed();
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player player) {
            return player.isShiftKeyDown() ? 0.25D : 0.5D;
        }
        return super.getYOffsetMoC();
    }

    @Override
    public float getAdjustedYOffset() {
        return 0.2F;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }
}
