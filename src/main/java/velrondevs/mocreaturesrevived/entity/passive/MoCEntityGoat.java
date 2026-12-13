package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/** Variantes: 1 cabrito, 2-4 hembras, 5-7 machos. */
public class MoCEntityGoat extends MoCEntityTameableAnimal {

    private boolean hungry;
    private boolean swingLeg;
    private boolean swingEar;
    private boolean swingTail;
    private boolean bleat;
    private boolean eating;
    private int bleatcount;
    private int attacking;
    public int movecount;
    private int chargecount;
    private int tailcount; // de 90 a -45
    private int earcount; // de 20 a 40, por defecto 30
    private int eatcount;
    private static final EntityDataAccessor<Boolean> IS_CHARGING = SynchedEntityData.defineId(MoCEntityGoat.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_UPSET = SynchedEntityData.defineId(MoCEntityGoat.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityGoat(EntityType<? extends MoCEntityGoat> type, Level level) {
        super(type, level);
        setEdad(70);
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
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_CHARGING, false);
        builder.define(IS_UPSET, false);
    }

    public boolean getUpset() {
        return this.entityData.get(IS_UPSET);
    }

    public boolean getCharging() {
        return this.entityData.get(IS_CHARGING);
    }

    public void setUpset(boolean flag) {
        this.entityData.set(IS_UPSET, flag);
    }

    public void setCharging(boolean flag) {
        this.entityData.set(IS_CHARGING, flag);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int i = this.random.nextInt(100);
            if (i <= 15) {
                setTypeMoC(1);
                setEdad(50);
            } else if (i <= 30) {
                setTypeMoC(2);
                setEdad(70);
            } else if (i <= 45) {
                setTypeMoC(3);
                setEdad(70);
            } else if (i <= 60) {
                setTypeMoC(4);
                setEdad(70);
            } else if (i <= 75) {
                setTypeMoC(5);
                setEdad(90);
            } else if (i <= 90) {
                setTypeMoC(6);
                setEdad(90);
            } else {
                setTypeMoC(7);
                setEdad(90);
            }
        }
    }

    @Override
    public Identifier getTexture() {
        int type = getTypeMoC();
        int number = type >= 1 && type <= 6 ? type : 1;
        return MoCreaturesRevived.id("textures/models/goat" + number + ".png");
    }

    public void calm() {
        setTarget(null);
        setUpset(false);
        setCharging(false);
        this.attacking = 0;
        this.chargecount = 0;
    }

    @Override
    public void jumpFromGround() {
        double jump;
        if (getTypeMoC() == 1) {
            jump = 0.41D;
        } else if (getTypeMoC() < 5) {
            jump = 0.45D;
        } else {
            jump = 0.5D;
        }
        jump += this.getJumpBoostPower();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, jump, motion.z);
        if (this.isSprinting()) {
            float f = this.getYRot() * Mth.DEG_TO_RAD;
            this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(f) * 0.2F, 0D, Mth.cos(f) * 0.2F));
        }
        this.needsSync = true;
        CommonHooks.onLivingJump(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            if (this.random.nextInt(100) == 0) {
                setSwingEar(true);
            }
            if (this.random.nextInt(80) == 0) {
                setSwingTail(true);
            }
            if (this.random.nextInt(50) == 0) {
                setEating(true);
            }
        }
        if (getBleating()) {
            this.bleatcount++;
            if (this.bleatcount > 15) {
                this.bleatcount = 0;
                setBleating(false);
            }
        }

        if (this.hungry && this.random.nextInt(20) == 0) {
            this.hungry = false;
        }

        if (!this.level().isClientSide() && (getEdad() < 90 || (getTypeMoC() > 4 && getEdad() < 100))
                && this.random.nextInt(500) == 0) {
            setEdad(getEdad() + 1);
            if (getTypeMoC() == 1 && getEdad() > 70) {
                setTypeMoC(this.random.nextInt(6) + 2);
            }
        }

        if (getUpset()) {
            this.attacking += this.random.nextInt(4) + 2;
            if (this.attacking > 75) {
                this.attacking = 75;
            }

            if (this.random.nextInt(200) == 0 || getTarget() == null) {
                calm();
            }

            if (!getCharging() && this.random.nextInt(35) == 0) {
                swingLeg();
            }

            if (!getCharging()) {
                this.getNavigation().stop();
            }

            if (getTarget() != null) {
                this.lookAt(getTarget(), 10F, 10F);
                if (this.random.nextInt(80) == 0) {
                    setCharging(true);
                }
            }
        }

        if (getCharging()) {
            this.chargecount++;
            if (this.chargecount > 120) {
                this.chargecount = 0;
            }
            if (getTarget() == null) {
                calm();
            }
        }

        // solo se comporta así cerca de un jugador
        if (!getUpset() && !getCharging() && this.level().getNearestPlayer(this, 24D) != null) {
            ItemEntity item = getClosestEntityItem(this, 10D);
            if (item != null) {
                float f = item.distanceTo(this);
                if (f > 2.0F) {
                    faceLocation(Mth.floor(item.getX()), Mth.floor(item.getY()), Mth.floor(item.getZ()), 30F);
                    getMyOwnPath(item, f);
                    return;
                }
                if (f < 2.0F && this.deathTime == 0 && this.random.nextInt(50) == 0) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_EATING.get());
                    setEating(true);
                    item.discard();
                    return;
                }
            }

            // busca otra cabra para jugar
            if (getTypeMoC() > 4 && this.random.nextInt(200) == 0
                    && getClosestEntityLiving(this, 14D) instanceof MoCEntityGoat other) {
                setUpset(true);
                setTarget(other);
                other.setUpset(true);
                other.setTarget(this);
            }
        }
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && MoCTools.isItemEdible(stack);
    }

    @Override
    public int getAmbientSoundInterval() {
        return this.hungry ? 80 : 200;
    }

    @Override
    public boolean entitiesToIgnore(Entity entity) {
        return !(entity instanceof MoCEntityGoat goat) || goat.getTypeMoC() < 5;
    }

    @Override
    public boolean isMovementCeased() {
        return getUpset() && !getCharging();
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        this.attacking = 30;
        if (target instanceof MoCEntityGoat goat) {
            MoCTools.bigsmack(this, target, 0.4F);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_SMACK.get());
            if (this.random.nextInt(3) == 0) {
                calm();
                goat.calm();
            }
            return false;
        }
        MoCTools.bigsmack(this, target, 0.8F);
        if (this.random.nextInt(3) == 0) {
            calm();
        }
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public boolean isNotScared() {
        return getTypeMoC() > 4;
    }

    private void swingLeg() {
        if (!getSwingLeg()) {
            setSwingLeg(true);
            this.movecount = 0;
        }
    }

    public boolean getSwingLeg() {
        return this.swingLeg;
    }

    public void setSwingLeg(boolean flag) {
        this.swingLeg = flag;
    }

    public boolean getSwingEar() {
        return this.swingEar;
    }

    public void setSwingEar(boolean flag) {
        this.swingEar = flag;
    }

    public boolean getSwingTail() {
        return this.swingTail;
    }

    public void setSwingTail(boolean flag) {
        this.swingTail = flag;
    }

    public boolean getEating() {
        return this.eating;
    }

    public void setEating(boolean flag) {
        this.eating = flag;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers() && getTypeMoC() > 4) {
                setTarget(living);
                setUpset(true);
            }
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        if (getSwingLeg()) {
            this.movecount += 5;
            if (this.movecount == 30) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_DIGG.get());
            }
            if (this.movecount > 100) {
                setSwingLeg(false);
                this.movecount = 0;
            }
        }

        if (getSwingEar()) {
            this.earcount += 5;
            if (this.earcount > 40) {
                setSwingEar(false);
                this.earcount = 0;
            }
        }

        if (getSwingTail()) {
            this.tailcount += 15;
            if (this.tailcount > 135) {
                setSwingTail(false);
                this.tailcount = 0;
            }
        }

        if (getEating()) {
            this.eatcount += 1;
            if (this.eatcount == 2 && this.level().getNearestPlayer(this, 3D) != null) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_EATING.get());
            }
            if (this.eatcount > 25) {
                setEating(false);
                this.eatcount = 0;
            }
        }

        super.tick();
    }

    public int legMovement() {
        if (!getSwingLeg()) {
            return 0;
        }
        if (this.movecount < 21) {
            return this.movecount * -1;
        }
        if (this.movecount < 70) {
            return this.movecount - 40;
        }
        return -this.movecount + 100;
    }

    public int earMovement() {
        if (!getSwingEar()) {
            return 0;
        }
        if (this.earcount < 11) {
            return this.earcount + 30;
        }
        if (this.earcount < 31) {
            return -this.earcount + 50;
        }
        return this.earcount - 10;
    }

    public int tailMovement() {
        if (!getSwingTail()) {
            return 90;
        }
        return this.tailcount - 45;
    }

    public int mouthMovement() {
        if (!getEating()) {
            return 0;
        }
        if (this.eatcount < 6) {
            return this.eatcount;
        }
        if (this.eatcount < 16) {
            return -this.eatcount + 10;
        }
        return this.eatcount - 20;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && stack.is(Items.BUCKET)) {
            if (getTypeMoC() > 4) {
                setUpset(true);
                setTarget(player);
                return InteractionResult.PASS;
            }
            if (getTypeMoC() == 1) {
                return InteractionResult.PASS;
            }
            stack.shrink(1);
            player.getInventory().add(new ItemStack(Items.MILK_BUCKET));
            return InteractionResult.SUCCESS;
        }

        if (getIsTamed() && !stack.isEmpty() && MoCTools.isItemEdible(stack)) {
            stack.shrink(1);
            this.setHealth(getMaxHealth());
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_EATING.get());
            return InteractionResult.SUCCESS;
        }

        if (!getIsTamed() && !stack.isEmpty() && MoCTools.isItemEdible(stack)) {
            if (!client) {
                MoCTools.tameWithName(player, this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public boolean getBleating() {
        return this.bleat && getAttacking() == 0;
    }

    public void setBleating(boolean flag) {
        this.bleat = flag;
    }

    public int getAttacking() {
        return this.attacking;
    }

    public void setAttacking(int flag) {
        this.attacking = flag;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_GOAT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        setBleating(true);
        if (getTypeMoC() == 1) {
            return MoCSounds.ENTITY_GOAT_AMBIENT_BABY.get();
        }
        if (getTypeMoC() > 2 && getTypeMoC() < 5) {
            return MoCSounds.ENTITY_GOAT_AMBIENT_FEMALE.get();
        }
        return MoCSounds.ENTITY_GOAT_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_GOAT_DEATH.get();
    }

    @Override
    public int getMaxEdad() {
        return 50; // así MoCEntityAnimal no gestiona el crecimiento
    }

    @Override
    public float getSpeed() {
        return 0.15F;
    }
}
