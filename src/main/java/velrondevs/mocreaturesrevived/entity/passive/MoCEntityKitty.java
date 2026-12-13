package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/**
 * Gato. Estados: -1 enfadado, 1-2 salvaje, 3 hambriento, 4 comiendo en la cama, 5 busca arenero,
 * 6 usando arenero, 7 normal, 8 jugando con lana, 9 busca pareja, 10 cría, 11 sigue el ovillo,
 * 12 durmiendo, 13 cabreado, 14 colgado de la correa, 15 en brazos, 16 trepando, 17 atascado en
 * el árbol, 18 cortejo, 19-20 embarazada, 21 cuidando crías.
 */
public class MoCEntityKitty extends MoCEntityTameableAnimal {

    /** Contador propio de la animación (lo lee el renderizador). */
    public float attackAnim;

    private int kittytimer;
    private int madtimer;
    private boolean foundTree;
    private final int[] treeCoord = {-1, -1, -1};
    private boolean isSwinging;
    private boolean onTree;
    private ItemEntity itemAttackTarget;

    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(MoCEntityKitty.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HUNGRY = SynchedEntityData.defineId(MoCEntityKitty.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EMO = SynchedEntityData.defineId(MoCEntityKitty.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> KITTY_STATE = SynchedEntityData.defineId(MoCEntityKitty.class, EntityDataSerializers.INT);

    public MoCEntityKitty(EntityType<? extends MoCEntityKitty> type, Level level) {
        super(type, level);
        setAdult(true);
        setEdad(40);
        setKittyState(1);
        this.kittytimer = 0;
        this.madtimer = this.random.nextInt(5);
        this.foundTree = false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIPanicMoC(this, 1.0D));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(8) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        return texture(switch (getTypeMoC()) {
            case 2 -> "pussycatb.png";
            case 3 -> "pussycatc.png";
            case 4 -> "pussycatd.png";
            case 5 -> "pussycate.png";
            case 6 -> "pussycatf.png";
            case 7 -> "pussycatg.png";
            case 8 -> "pussycath.png";
            default -> "pussycata.png";
        });
    }

    private static Identifier texture(String name) {
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SITTING, false);
        builder.define(HUNGRY, false);
        builder.define(EMO, false);
        builder.define(KITTY_STATE, 0);
    }

    public int getKittyState() {
        return this.entityData.get(KITTY_STATE);
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(SITTING);
    }

    public boolean getIsHungry() {
        return this.entityData.get(HUNGRY);
    }

    public boolean getIsEmo() {
        return this.entityData.get(EMO);
    }

    public boolean getIsSwinging() {
        return this.isSwinging;
    }

    public boolean getOnTree() {
        return this.onTree;
    }

    public void setKittyState(int i) {
        this.entityData.set(KITTY_STATE, i);
    }

    public void setSitting(boolean flag) {
        this.entityData.set(SITTING, flag);
    }

    public void setHungry(boolean flag) {
        this.entityData.set(HUNGRY, flag);
    }

    public void setIsEmo(boolean flag) {
        this.entityData.set(EMO, flag);
    }

    public void setOnTree(boolean flag) {
        this.onTree = flag;
    }

    public void setSwinging(boolean flag) {
        this.isSwinging = flag;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (getKittyState() != 18 && getKittyState() != 10) {
            swingArm();
        }
        if ((getKittyState() == 13 && target instanceof Player) || (getKittyState() == 18 && target instanceof MoCEntityKitty)
                || getKittyState() == 10) {
            return false;
        }
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!super.hurtServer(serverLevel, source, amount)) {
            return false;
        }
        Entity entity = source.getEntity();
        if (entity != this && entity instanceof LivingEntity living) {
            if (getKittyState() == 10) {
                for (Entity other : this.level().getEntities(this, this.getBoundingBox().expandTowards(16D, 6D, 16D))) {
                    if (other instanceof MoCEntityKitty kitty && kitty.getKittyState() == 21) {
                        kitty.setTarget(living);
                        return true;
                    }
                }
                return true;
            }
            if (living instanceof Player && super.shouldAttackPlayers()) {
                if (getKittyState() < 2) {
                    setTarget(living);
                    setKittyState(-1);
                }
                if (getKittyState() == 19 || getKittyState() == 20 || getKittyState() == 21) {
                    setTarget(living);
                    setSitting(false);
                    return true;
                }
                if (getKittyState() > 1 && getKittyState() != 10 && getKittyState() != 19 && getKittyState() != 20
                        && getKittyState() != 21) {
                    setKittyState(13);
                    setSitting(false);
                }
                return true;
            }
            setTarget(living);
        }
        return true;
    }

    @Override
    protected boolean canDespawnMoC() {
        return MoCConfig.forceDespawns && getKittyState() < 3;
    }

    private void changeKittyState(int i) {
        setKittyState(i);
        setSitting(false);
        this.kittytimer = 0;
        setOnTree(false);
        this.foundTree = false;
        setTarget(null);
        this.itemAttackTarget = null;
    }

    public boolean climbingTree() {
        return getKittyState() == 16 && onClimbable();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public LivingEntity getClosestTarget(Entity entity, double d) {
        double best = -1D;
        LivingEntity result = null;
        for (Entity other : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, d, d))) {
            if (!(other instanceof Mob mob) || other instanceof MoCEntityKitty || other instanceof Monster
                    || other instanceof MoCEntityKittyBed || other instanceof MoCEntityLitterBox
                    || (other.getBbWidth() > 0.5D && other.getBbHeight() > 0.5D)
                    || (entity instanceof IMoCEntity && !MoCConfig.enableHunters)) {
                continue;
            }
            double dist = mob.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if ((d < 0.0D || dist < (d * d)) && (best == -1D || dist < best) && mob.hasLineOfSight(entity)) {
                best = dist;
                result = mob;
            }
        }
        return result;
    }

    private LivingEntity getBoogey(double d, boolean includePlayers) {
        LivingEntity result = null;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, 4D, d))) {
            if (entity instanceof LivingEntity living && !(entity instanceof MoCEntityDeer) && !(entity instanceof MoCEntityHorse)
                    && (entity.getBbWidth() >= 0.5D || entity.getBbHeight() >= 0.5D)
                    && (includePlayers || !(entity instanceof Player))) {
                result = living;
            }
        }
        return result;
    }

    public Identifier getEmoteIcon() {
        return texture(switch (getKittyState()) {
            case -1 -> "emoticon2.png";
            case 3 -> "emoticon3.png";
            case 4 -> "emoticon4.png";
            case 5 -> "emoticon5.png";
            case 7 -> "emoticon7.png";
            case 8 -> "emoticon8.png";
            case 9, 18 -> "emoticon9.png";
            case 10, 21 -> "emoticon10.png";
            case 11 -> "emoticon11.png";
            case 12 -> "emoticon12.png";
            case 13 -> "emoticon13.png";
            case 16 -> "emoticon16.png";
            case 17 -> "emoticon17.png";
            case 19, 20 -> "emoticon19.png";
            default -> "emoticon1.png";
        });
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (getKittyState() == 10) {
            return MoCSounds.ENTITY_KITTY_DEATH_BABY.get();
        }
        return MoCSounds.ENTITY_KITTY_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        if (getKittyState() == 10) {
            return MoCSounds.ENTITY_KITTY_HURT_BABY.get();
        }
        return MoCSounds.ENTITY_KITTY_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        switch (getKittyState()) {
            case 4 -> {
                if (this.getVehicle() instanceof MoCEntityKittyBed bed) {
                    if (!bed.getHasMilk()) {
                        return MoCSounds.ENTITY_KITTY_DRINKING.get();
                    }
                    if (!bed.getHasFood()) {
                        return MoCSounds.ENTITY_KITTY_EATING.get();
                    }
                }
                return null;
            }
            case 6 -> {
                return MoCSounds.ENTITY_KITTY_LITTER.get();
            }
            case 3 -> {
                return MoCSounds.ENTITY_KITTY_HUNGRY.get();
            }
            case 10 -> {
                return MoCSounds.ENTITY_KITTY_AMBIENT_BABY.get();
            }
            case 13 -> {
                return MoCSounds.ENTITY_KITTY_ANGRY.get();
            }
            case 17 -> {
                return MoCSounds.ENTITY_KITTY_TRAPPED.get();
            }
            case 12, 18 -> {
                return MoCSounds.ENTITY_KITTY_PURR.get();
            }
            default -> {
                return MoCSounds.ENTITY_KITTY_AMBIENT.get();
            }
        }
    }

    /** Arenero libre (litter) o cama más cercanos y a la vista. */
    private Mob getKittyStuff(double d, boolean litter) {
        double best = -1D;
        Mob result = null;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, d, d))) {
            Mob candidate = null;
            if (litter) {
                if (entity instanceof MoCEntityLitterBox box && !box.getUsedLitter()) {
                    candidate = box;
                }
            } else if (entity instanceof MoCEntityKittyBed bed) {
                candidate = bed;
            }
            if (candidate == null) {
                continue;
            }
            double dist = candidate.distanceToSqr(this.getX(), this.getY(), this.getZ());
            if ((d < 0.0D || dist < (d * d)) && (best == -1D || dist < best) && candidate.hasLineOfSight(this)) {
                best = dist;
                result = candidate;
            }
        }
        return result;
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

        if (getKittyState() == 2 && !stack.isEmpty() && stack.is(MoCItems.medallion.get())) {
            if (!client) {
                MoCTools.tameWithName(player, this);
            }
            if (getIsTamed()) {
                stack.shrink(1);
                changeKittyState(3);
                this.setHealth(getMaxHealth());
                return success;
            }
            return InteractionResult.PASS;
        }
        if (getKittyState() == 7 && !stack.isEmpty() && (stack.is(Items.CAKE) || stack.is(ItemTags.FISHES))) {
            stack.shrink(1);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTY_EATING.get());
            this.setHealth(getMaxHealth());
            changeKittyState(9);
            return success;
        }
        if (getKittyState() == 11 && !stack.isEmpty() && stack.is(MoCItems.woolball.get())) {
            stack.shrink(1);
            setKittyState(8);
            if (!client) {
                ItemEntity ball = new ItemEntity(this.level(), this.getX(), this.getY() + 1.0D, this.getZ(),
                        new ItemStack(MoCItems.woolball.get()));
                ball.setPickUpDelay(30);
                ball.setUnlimitedLifetime();
                this.level().addFreshEntity(ball);
                ball.setDeltaMovement(ball.getDeltaMovement().add(
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.3F,
                        this.random.nextFloat() * 0.05F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.3F));
                this.itemAttackTarget = ball;
            }
            return success;
        }
        if (getKittyState() == 13 && !stack.isEmpty() && stack.is(ItemTags.FISHES)) {
            stack.shrink(1);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTY_EATING.get());
            this.setHealth(getMaxHealth());
            changeKittyState(7);
            return success;
        }
        if (!stack.isEmpty() && getKittyState() > 2 && (stack.is(MoCItems.medallion.get()) || stack.is(Items.BOOK))) {
            if (!client) {
                MoCTools.tameWithName(player, this);
            }
            return success;
        }
        if (!stack.isEmpty() && getKittyState() > 2 && pickable() && stack.is(Items.LEAD)) {
            if (!client && this.startRiding(player)) {
                changeKittyState(14);
            }
            return success;
        }
        if (!stack.isEmpty() && getKittyState() > 2 && whipeable() && stack.is(MoCItems.whip.get())) {
            setSitting(!getIsSitting());
            return success;
        }

        if (stack.isEmpty() && getKittyState() > 2 && pickable()) {
            if (!client && this.startRiding(player)) {
                changeKittyState(15);
            }
            return success;
        }
        if (stack.isEmpty() && getKittyState() == 15) {
            changeKittyState(7);
            return success;
        }
        if (getKittyState() == 14 && this.getVehicle() != null) {
            changeKittyState(7);
            return success;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isMovementCeased() {
        return getIsSitting() || getKittyState() == 6 || (getKittyState() == 16 && getOnTree()) || getKittyState() == 12
                || getKittyState() == 17 || getKittyState() == 14 || getKittyState() == 20 || getKittyState() == 23;
    }

    @Override
    public boolean onClimbable() {
        if (getKittyState() == 16) {
            return this.horizontalCollision && getOnTree();
        }
        return super.onClimbable();
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide()) {
            super.aiStep();
            return;
        }

        if (!getIsAdult() && getKittyState() != 10) {
            setKittyState(10);
        }
        if (getKittyState() != 12) {
            super.aiStep();
        }
        if (this.random.nextInt(200) == 0) {
            setIsEmo(!getIsEmo());
        }
        if (!getIsAdult() && this.random.nextInt(200) == 0) {
            setEdad(getEdad() + 1);
            if (getEdad() >= 100) {
                setAdult(true);
            }
        }
        if (!getIsHungry() && !getIsSitting() && this.random.nextInt(100) == 0) {
            setHungry(true);
        }

        if (this.isPassenger()) {
            MoCTools.dismountSneakingPlayer(this);
        }

        switch (getKittyState()) {
            case -1, 23 -> {
            }
            case 1 -> tickWild();
            case 2 -> {
                LivingEntity boogey = getBoogey(6D, false);
                if (boogey != null) {
                    MoCTools.runLikeHell(this, boogey);
                }
            }
            case 3 -> tickHungry();
            case 4 -> tickEating();
            case 5 -> tickLookForLitter();
            case 6 -> tickLitter();
            case 7 -> tickIdle();
            case 8 -> tickPlayingBall();
            case 9 -> tickLookForMate();
            case 10 -> tickKitten();
            case 11 -> tickFollowBall();
            case 12 -> tickSleeping();
            case 13 -> tickAngry();
            case 14 -> tickHeldByRope();
            case 15 -> {
                if (this.onGround()) {
                    changeKittyState(7);
                }
                if (this.getVehicle() != null) {
                    this.setYRot(this.getVehicle().getYRot() + 90F);
                }
            }
            case 16 -> tickTree();
            case 17 -> {
                if (this.level().getNearestPlayer(this, 2D) != null) {
                    changeKittyState(7);
                }
            }
            case 18 -> tickCourting();
            case 19 -> tickPregnantLookForBed();
            case 20 -> tickGivingBirth();
            case 21 -> tickRaising();
            case 0 -> changeKittyState(1);
            default -> changeKittyState(7);
        }
    }

    private void tickWild() {
        if (this.random.nextInt(10) == 0) {
            LivingEntity boogey = getBoogey(6D, true);
            if (boogey != null) {
                MoCTools.runLikeHell(this, boogey);
            }
            return;
        }
        if (!getIsHungry() || this.random.nextInt(10) != 0) {
            return;
        }
        ItemEntity food = getClosestItem(this, 10D, Items.COOKED_COD, Items.COOKED_SALMON);
        if (food == null) {
            return;
        }
        float distance = food.distanceTo(this);
        if (distance > 2.0F) {
            getMyOwnPath(food, distance);
        }
        if (distance < 2.0F && this.deathTime == 0) {
            food.discard();
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTY_EATING.get());
            setHungry(false);
            setKittyState(2);
        }
    }

    private void tickHungry() {
        this.kittytimer++;
        if (this.kittytimer > 500) {
            if (this.random.nextInt(200) == 0) {
                changeKittyState(13);
                return;
            }
            if (this.random.nextInt(500) == 0) {
                changeKittyState(7);
                return;
            }
        }
        if (this.random.nextInt(20) != 0) {
            return;
        }
        if (!(getKittyStuff(18D, false) instanceof MoCEntityKittyBed bed) || bed.isVehicle()
                || (!bed.getHasMilk() && !bed.getHasFood())) {
            return;
        }
        float distance = bed.distanceTo(this);
        if (distance > 2.0F) {
            getMyOwnPath(bed, distance);
        }
        if (distance < 2.0F && this.startRiding(bed)) {
            changeKittyState(4);
            setSitting(true);
        }
    }

    private void tickEating() {
        if (this.getVehicle() != null) {
            if (this.getVehicle() instanceof MoCEntityKittyBed bed && !bed.getHasMilk() && !bed.getHasFood()) {
                this.setHealth(getMaxHealth());
                changeKittyState(5);
            }
        } else {
            this.setHealth(getMaxHealth());
            changeKittyState(5);
        }
        if (this.random.nextInt(2500) == 0) {
            this.setHealth(getMaxHealth());
            changeKittyState(7);
        }
    }

    private void tickLookForLitter() {
        this.kittytimer++;
        if (this.kittytimer > 2000 && this.random.nextInt(1000) == 0) {
            changeKittyState(13);
            return;
        }
        if (this.random.nextInt(20) != 0) {
            return;
        }
        if (!(getKittyStuff(18D, true) instanceof MoCEntityLitterBox box) || box.isVehicle() || box.getUsedLitter()) {
            return;
        }
        float distance = box.distanceTo(this);
        if (distance > 2.0F) {
            getMyOwnPath(box, distance);
        }
        if (distance < 2.0F && this.startRiding(box)) {
            changeKittyState(6);
        }
    }

    private void tickLitter() {
        this.kittytimer++;
        if (this.kittytimer <= 300) {
            return;
        }
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_KITTY_LITTER.get());
        if (this.getVehicle() instanceof MoCEntityLitterBox box) {
            box.setUsedLitter(true);
            box.littertime = 0;
        }
        changeKittyState(7);
    }

    private void tickIdle() {
        if (getIsSitting()) {
            return;
        }
        if (this.random.nextInt(20) == 0) {
            Player player = this.level().getNearestPlayer(this, 12D);
            if (player != null && player.getMainHandItem().is(MoCItems.woolball.get())) {
                changeKittyState(11);
                return;
            }
        }
        if (this.isInWater() && this.random.nextInt(500) == 0) {
            changeKittyState(13);
            return;
        }
        if (this.random.nextInt(500) == 0 && !this.level().isBrightOutside()) {
            changeKittyState(12);
            return;
        }
        if (this.random.nextInt(2000) == 0) {
            changeKittyState(3);
            return;
        }
        if (this.random.nextInt(4000) == 0) {
            changeKittyState(16);
        }
    }

    private void tickPlayingBall() {
        if (this.isInWater() && this.random.nextInt(200) == 0) {
            changeKittyState(13);
            return;
        }

        if (this.itemAttackTarget != null && getTarget() != null && distanceTo(getTarget()) < 1.5F) {
            swingArm();
            if (this.random.nextInt(10) == 0) {
                MoCTools.bigsmack(this, this.itemAttackTarget, 0.3F);
            }
        }
        if (getTarget() == null || this.random.nextInt(1000) == 0) {
            changeKittyState(7);
        }
    }

    private void tickLookForMate() {
        this.kittytimer++;
        if (this.random.nextInt(50) == 0) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(16D, 6D, 16D))) {
                if (entity instanceof MoCEntityKitty kitty && kitty.getKittyState() == 9) {
                    changeKittyState(18);
                    setTarget(kitty);
                    kitty.changeKittyState(18);
                    kitty.setTarget(this);
                    break;
                }
            }
        }
        if (this.kittytimer > 2000) {
            changeKittyState(7);
        }
    }

    private void tickKitten() {
        if (getIsAdult()) {
            changeKittyState(7);
            return;
        }
        if (this.random.nextInt(50) == 0) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(16D, 6D, 16D))) {
                if (entity instanceof MoCEntityKitty mother && mother.getKittyState() == 21 && distanceTo(mother) > 12F) {
                    setTarget(mother);
                }
            }
        }
        if ((this.itemAttackTarget == null || getTarget() == null) && this.random.nextInt(100) == 0) {
            int i = this.random.nextInt(10);
            if (i < 7) {
                // como en el original, con objetos nulos no encuentra nada
                this.itemAttackTarget = getClosestItem(this, 10D, null, null);
            } else {
                this.setTarget(this.level().getNearestPlayer(this, 18D));
            }
        }
        if ((this.getTarget() != null || this.itemAttackTarget != null) && this.random.nextInt(400) == 0) {
            setTarget(null);
            this.itemAttackTarget = null;
        }
        if (this.itemAttackTarget != null && distanceTo(this.itemAttackTarget) < 1.5F) {
            swingArm();
            if (this.random.nextInt(10) == 0) {
                MoCTools.bigsmack(this, this.itemAttackTarget, 0.2F);
            }
        }
        if (getTarget() instanceof MoCEntityKitty && this.random.nextInt(20) == 0 && distanceTo(getTarget()) < 2.0F) {
            swingArm();
            this.getNavigation().stop();
        }
        if (getTarget() instanceof Player && distanceTo(getTarget()) < 2.0F && this.random.nextInt(20) == 0) {
            swingArm();
        }
    }

    private void tickFollowBall() {
        Player player = this.level().getNearestPlayer(this, 18D);
        if (player == null || this.random.nextInt(10) != 0) {
            return;
        }
        if (!player.getMainHandItem().is(MoCItems.woolball.get())) {
            changeKittyState(7);
            return;
        }
        float distance = player.distanceTo(this);
        if (distance > 5F) {
            getPathOrWalkableBlock(player, distance);
        }
    }

    private void tickSleeping() {
        this.kittytimer++;
        if (this.level().isBrightOutside() || (this.kittytimer > 500 && this.random.nextInt(500) == 0)) {
            changeKittyState(7);
            return;
        }
        setSitting(true);
        if (this.random.nextInt(80) == 0 || !this.onGround()) {
            super.aiStep();
        }
    }

    private void tickAngry() {
        setHungry(false);
        setTarget(this.level().getNearestPlayer(this, 18D));
        LivingEntity target = getTarget();
        if (target == null) {
            changeKittyState(7);
            return;
        }
        if (distanceTo(target) < 1.5F) {
            swingArm();
            if (this.random.nextInt(20) == 0) {
                this.madtimer--;
                target.hurt(this.damageSources().mobAttack(this), 1);
                if (this.madtimer < 1) {
                    changeKittyState(7);
                    this.madtimer = this.random.nextInt(5);
                }
            }
        }
        if (this.random.nextInt(500) == 0) {
            changeKittyState(7);
        }
    }

    private void tickHeldByRope() {
        if (this.onGround()) {
            changeKittyState(13);
            return;
        }
        if (this.random.nextInt(50) == 0) {
            swingArm();
        }
        if (this.getVehicle() == null) {
            return;
        }
        this.setYRot(this.getVehicle().getYRot() + 90F);
        if (!(this.getVehicle() instanceof Player player) || !player.getMainHandItem().is(Items.LEAD)) {
            changeKittyState(13);
        }
    }

    private void tickTree() {
        this.kittytimer++;
        if (this.kittytimer > 500 && !getOnTree()) {
            changeKittyState(7);
        }
        if (!getOnTree()) {
            if (!this.foundTree && this.random.nextInt(50) == 0) {
                searchTree();
            }
            if (!this.foundTree || this.random.nextInt(10) != 0) {
                return;
            }
            Path path = this.getNavigation().createPath(new BlockPos(this.treeCoord[0], this.treeCoord[1], this.treeCoord[2]), 0);
            if (path != null) {
                this.getNavigation().moveTo(path, 24D);
            }
            if (this.distanceToSqr(this.treeCoord[0], this.treeCoord[1], this.treeCoord[2]) < 7D) {
                setOnTree(true);
            }
            return;
        }

        int x = this.treeCoord[0];
        int y = this.treeCoord[1];
        int z = this.treeCoord[2];
        faceItem(x, y, z, 30F);
        Vec3 motion = this.getDeltaMovement();
        double motionY = motion.y;
        if ((y - (int) Math.floor(this.getY())) > 2) {
            motionY += 0.03D;
        }
        double motionX = motion.x + (this.getX() < x ? 0.01D : -0.01D);
        double motionZ = motion.z + (this.getZ() < z ? 0.01D : -0.01D);
        this.setDeltaMovement(motionX, motionY, motionZ);
        if (this.onGround() || !this.horizontalCollision || !this.verticalCollision) {
            return;
        }
        for (int i = 0; i < 30; i++) {
            BlockPos pos = new BlockPos(this.treeCoord[0], this.treeCoord[1] + i, this.treeCoord[2]);
            if (this.level().getBlockState(pos).isAir()) {
                this.snapTo(this.treeCoord[0], this.treeCoord[1] + i, this.treeCoord[2], this.getYRot(), this.getXRot());
                changeKittyState(17);
                this.treeCoord[0] = -1;
                this.treeCoord[1] = -1;
                this.treeCoord[2] = -1;
                return;
            }
        }
    }

    private void searchTree() {
        int[] coords = MoCTools.ReturnNearestMaterialCoord(this, MoCEntityKitty::isWood, 18D, 4D);
        if (coords[0] == -9999) {
            return;
        }
        for (int i = 0; i < 20; i++) {
            if (this.level().getBlockState(new BlockPos(coords[0], coords[1] + i, coords[2])).is(BlockTags.LEAVES)) {
                this.foundTree = true;
                this.treeCoord[0] = coords[0];
                this.treeCoord[1] = coords[1];
                this.treeCoord[2] = coords[2];
                break;
            }
        }
    }

    /** Equivalente a Material.WOOD de 1.12. */
    private static boolean isWood(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS) || state.is(BlockTags.WOODEN_FENCES);
    }

    private void tickCourting() {
        if (!(getTarget() instanceof MoCEntityKitty mate)) {
            changeKittyState(9);
            return;
        }
        if (mate.getKittyState() != 18) {
            changeKittyState(9);
            return;
        }
        if (this.random.nextInt(50) == 0) {
            swingArm();
        }
        if (distanceTo(mate) < 5F) {
            this.kittytimer++;
        }
        if (this.kittytimer > 500 && this.random.nextInt(50) == 0) {
            mate.changeKittyState(7);
            changeKittyState(19);
        }
    }

    private void tickPregnantLookForBed() {
        if (this.random.nextInt(20) != 0) {
            return;
        }
        if (!(getKittyStuff(18D, false) instanceof MoCEntityKittyBed bed) || bed.isVehicle()) {
            return;
        }
        float distance = bed.distanceTo(this);
        if (distance > 2.0F) {
            getMyOwnPath(bed, distance);
        }
        if (distance < 2.0F && this.startRiding(bed)) {
            changeKittyState(20);
        }
    }

    private void tickGivingBirth() {
        if (this.getVehicle() == null) {
            changeKittyState(19);
            return;
        }
        this.setYRot(180F);
        this.kittytimer++;
        if (this.kittytimer <= 1000) {
            return;
        }
        int babies = this.random.nextInt(3) + 1;
        for (int i = 0; i < babies; i++) {
            MoCEntityKitty baby = MoCEntityTypes.KITTY.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
            if (baby == null) {
                continue;
            }
            int babyType = this.getTypeMoC();
            if (this.random.nextInt(2) == 0) {
                babyType = this.random.nextInt(8) + 1;
            }
            baby.setTypeMoC(babyType);
            baby.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(baby);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            baby.setAdult(false);
            baby.changeKittyState(10);
        }
        changeKittyState(21);
    }

    private void tickRaising() {
        this.kittytimer++;
        if (this.kittytimer > 2000) {
            int kittens = 0;
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(24D, 8D, 24D))) {
                if (entity instanceof MoCEntityKitty kitty && kitty.getKittyState() == 10) {
                    kittens++;
                }
            }
            if (kittens < 1) {
                changeKittyState(7);
                return;
            }
            this.kittytimer = 1000;
        }
        if (getTarget() instanceof Player && this.random.nextInt(300) == 0) {
            setTarget(null);
        }
    }

    public boolean onMaBack() {
        return getKittyState() == 15;
    }

    @Override
    public void tick() {
        super.tick();
        if (getIsSwinging()) {
            this.attackAnim += 0.2F;
            if (this.attackAnim > 2.0F) {
                setSwinging(false);
                this.attackAnim = 0.0F;
            }
        }
    }

    private boolean pickable() {
        return getKittyState() != 13 && getKittyState() != 14 && getKittyState() != 15 && getKittyState() != 19
                && getKittyState() != 20 && getKittyState() != 21;
    }

    @Override
    public boolean renderName() {
        return getKittyState() != 14 && getKittyState() != 15 && getKittyState() > 1 && super.renderName();
    }

    /** Los gatos con nombre (estado mayor que 2) y vivos no se eliminan. */
    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && reason.shouldDestroy() && getKittyState() > 2 && getHealth() > 0) {
            return;
        }
        super.remove(reason);
    }

    public void swingArm() {
        // se sincroniza enviando la animación a los clientes
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
        }

        if (!getIsSwinging()) {
            setSwinging(true);
            this.attackAnim = 0.0F;
        }
    }

    @Override
    public void performAnimation(int i) {
        swingArm();
    }

    public boolean upsideDown() {
        return getKittyState() == 14;
    }

    public boolean whipeable() {
        return getKittyState() != 13;
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setSitting(tag.getBooleanOr("Sitting", false));
        setKittyState(tag.getIntOr("KittyState", 0));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Sitting", getIsSitting());
        tag.putInt("KittyState", getKittyState());
    }

    // suelta el medallón al morir
    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide() && getIsTamed()) {
            MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.medallion.get()));
        }
        super.die(source);
    }

    @Override
    public boolean swimmerEntity() {
        return true;
    }

    @Override
    public int nameYOffset() {
        if (this.getIsSitting()) {
            return -30;
        }
        return -40;
    }
}
