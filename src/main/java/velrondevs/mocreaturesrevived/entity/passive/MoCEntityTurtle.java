package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowOwnerPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityTurtle extends MoCEntityTameableAnimal {

    /** Contador propio de la animación (lo lee el renderizador). */
    public float attackAnim;

    private boolean isSwinging;
    private boolean twistright;
    private int flopcounter;
    private static final EntityDataAccessor<Boolean> IS_UPSIDE_DOWN = SynchedEntityData.defineId(MoCEntityTurtle.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_HIDING = SynchedEntityData.defineId(MoCEntityTurtle.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityTurtle(EntityType<? extends MoCEntityTurtle> type, Level level) {
        super(type, level);
        setAdult(false);
        setEdad(60 + this.random.nextInt(50));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EntityAIFollowOwnerPlayer(this, 0.8D, 2F, 10F));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 0.8D, 50));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.15D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_UPSIDE_DOWN, false);
        builder.define(IS_HIDING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (IS_UPSIDE_DOWN.equals(key) && this.level().isClientSide()) {
            this.flopcounter = 0;
            this.attackAnim = 0.0F;
            this.isSwinging = false;
        }
    }

    private boolean isNamed(String... names) {
        String petName = getPetName();
        for (String name : names) {
            if (petName.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean isDonatello() {
        return isNamed("Donatello", "donatello");
    }

    private boolean isLeonardo() {
        return isNamed("Leonardo", "leonardo");
    }

    private boolean isRafael() {
        return isNamed("Rafael", "rafael", "raphael", "Raphael");
    }

    private boolean isMichelangelo() {
        return isNamed("Michelangelo", "michelangelo", "Michaelangelo", "michaelangelo");
    }

    @Override
    public Identifier getTexture() {
        String name = "turtle.png";
        if (isDonatello()) {
            name = "turtled.png";
        }
        if (isLeonardo()) {
            name = "turtlel.png";
        }
        if (isRafael()) {
            name = "turtler.png";
        }
        if (isMichelangelo()) {
            name = "turtlem.png";
        }
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public boolean getIsHiding() {
        return this.entityData.get(IS_HIDING);
    }

    public boolean getIsUpsideDown() {
        return this.entityData.get(IS_UPSIDE_DOWN);
    }

    public void setIsHiding(boolean flag) {
        this.entityData.set(IS_HIDING, flag);
    }

    public void setIsUpsideDown(boolean flag) {
        this.flopcounter = 0;
        this.attackAnim = 0.0F;
        this.entityData.set(IS_UPSIDE_DOWN, flag);
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player player) {
            if (player.isShiftKeyDown()) {
                return -0.25D + (300D - this.getEdad()) / 500D;
            }
            return (300D - this.getEdad()) / 500D;
        }
        return super.getYOffsetMoC();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        if (getIsTamed()) {
            if (getIsUpsideDown()) {
                flipflop(false);
                return InteractionResult.SUCCESS;
            }
            if (this.getVehicle() == null && !client && this.startRiding(player)) {
                this.setYRot(player.getYRot());
            }
            return InteractionResult.SUCCESS;
        }

        flipflop(!getIsUpsideDown());

        return super.mobInteract(player, hand);
    }

    @Override
    public void jumpFromGround() {
        if (this.isEyeInFluid(FluidTags.WATER)) {
            Vec3 motion = this.getDeltaMovement();
            double motionX = motion.x;
            double motionZ = motion.z;
            if (isSprinting()) {
                float f = this.getYRot() * Mth.DEG_TO_RAD;
                motionX -= Mth.sin(f) * 0.2F;
                motionZ += Mth.cos(f) * 0.2F;
            }
            this.setDeltaMovement(motionX, 0.3D, motionZ);
            this.needsSync = true;
        }
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide() || getIsUpsideDown() || getIsTamed()) {
            return;
        }
        LivingEntity boogey = getBoogey(4D);
        if (boogey != null && this.hasLineOfSight(boogey)) {
            if (!getIsHiding() && !isInWater()) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_TURTLE_ANGRY.get());
                setIsHiding(true);
            }
            this.getNavigation().stop();
        } else {
            setIsHiding(false);
            if (this.getNavigation().isDone() && this.random.nextInt(50) == 0) {
                ItemEntity food = getClosestItem(this, 10D, Items.MELON_SLICE, Items.SUGAR_CANE);
                if (food != null) {
                    float distance = food.distanceTo(this);
                    if (distance > 2.0F) {
                        getMyOwnPath(food, distance);
                    }
                    if (distance < 2.0F && this.deathTime == 0) {
                        food.discard();
                        MoCTools.playCustomSound(this, MoCSounds.ENTITY_TURTLE_EATING.get());
                        Player player = this.level().getNearestPlayer(this, 24D);
                        if (player != null) {
                            MoCTools.tameWithName(player, this);
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean swimmerEntity() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (this.getVehicle() != null) {
            return false;
        }
        if (entity == null) {
            return super.hurtServer(serverLevel, source, amount);
        }
        if (getIsHiding()) {
            if (this.random.nextInt(10) == 0) {
                flipflop(true);
            }
            return false;
        }
        boolean flag = super.hurtServer(serverLevel, source, amount);
        if (this.random.nextInt(3) == 0) {
            flipflop(true);
        }
        return flag;
    }

    public void flipflop(boolean flip) {
        setIsUpsideDown(flip);
        setIsHiding(false);
        this.getNavigation().stop();
    }

    @Override
    public boolean entitiesToIgnore(Entity entity) {
        return entity instanceof MoCEntityTurtle
                || (entity.getBbHeight() <= this.getBbHeight() && entity.getBbWidth() <= this.getBbWidth())
                || super.entitiesToIgnore(entity);
    }

    @Override
    public void tick() {
        super.tick();
        final boolean server = !this.level().isClientSide();

        if (this.getVehicle() instanceof Player player) {
            this.setYRot(player.getYRot());
        }
        // las tortugas domesticadas llegan a ser gigantes
        if (server && getIsTamed() && getEdad() < 300 && this.random.nextInt(900) == 0) {
            setEdad(getEdad() + 1);
        }
        if (server && getIsUpsideDown() && isInWater()) {
            setIsUpsideDown(false);
        }
        if (getIsUpsideDown() && this.getVehicle() == null && this.random.nextInt(20) == 0) {
            setSwinging(true);
            this.flopcounter++;
        }

        if (getIsSwinging()) {
            this.attackAnim += 0.2F;

            boolean flag = this.flopcounter > this.random.nextInt(3) + 8;

            if (this.attackAnim > 2.0F && (!flag || this.random.nextInt(20) == 0)) {
                setSwinging(false);
                this.attackAnim = 0.0F;
                if (this.random.nextInt(2) == 0) {
                    this.twistright = !this.twistright;
                }
            } else if (this.attackAnim > 9.0F && flag) {
                setSwinging(false);
                MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
                if (server) {
                    setIsUpsideDown(false);
                }
            }
        }
    }

    public boolean getIsSwinging() {
        return this.isSwinging;
    }

    public void setSwinging(boolean flag) {
        this.isSwinging = flag;
    }

    @Override
    public boolean isMovementCeased() {
        return getIsUpsideDown() || getIsHiding();
    }

    public int getFlipDirection() {
        return this.twistright ? 1 : -1;
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setIsUpsideDown(tag.getBooleanOr("UpsideDown", false));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("UpsideDown", getIsUpsideDown());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_TURTLE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_TURTLE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_TURTLE_DEATH.get();
    }

    private Item dropItemByName() {
        if (isDonatello()) {
            return MoCItems.bo.get();
        }
        if (isLeonardo()) {
            return MoCItems.katana.get();
        }
        if (isRafael()) {
            return MoCItems.sai.get();
        }
        if (isMichelangelo()) {
            return MoCItems.nunchaku.get();
        }
        return MoCItems.turtleraw.get();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        MoCPassiveDrops.dropFewItems(this, level, source, dropItemByName());
    }

    /** Evita dibujar el cubo superior del caparazón. */
    public boolean isTMNT() {
        return isDonatello() || isLeonardo() || isRafael() || isMichelangelo();
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.SUGAR_CANE) || stack.is(Items.MELON_SLICE));
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    @Override
    public int nameYOffset() {
        return -10 - (getEdad() / 5);
    }

    @Override
    public boolean isPushedByFluid() {
        return true;
    }

    @Override
    public boolean isAmphibian() {
        return true;
    }

    @Override
    public float getSpeed() {
        if (isInWater()) {
            return 0.08F;
        }
        return 0.12F;
    }

    @Override
    protected double minDivingDepth() {
        return (getEdad() + 8D) / 340D;
    }

    @Override
    protected double maxDivingDepth() {
        return 1D * (this.getEdad() / 100D);
    }

    @Override
    public int getMaxEdad() {
        return 120;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }
}
