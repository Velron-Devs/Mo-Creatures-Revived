package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityManticore extends MoCEntityMob {

    public int mouthCounter;
    public int tailCounter;
    public int wingFlapCounter;
    private boolean isPoisoning;
    private int poisontimer;

    public MoCEntityManticore(EntityType<? extends MoCEntityManticore> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();

        if (getTypeMoC() == 0) {
            setTypeMoC((this.random.nextInt(2) * 2) + 2);
        }
    }

    @Override
    public boolean checkSpawningBiome() {
        if (this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
            setTypeMoC(1);
            return true;
        }

        if (MoCTools.Biomekind(this.level(), this.blockPosition()).is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(3);
        }
        return true;
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "bcmanticore.png";
            case 2 -> "bcmanticoredark.png";
            case 3 -> "bcmanticoreblue.png";
            default -> "bcmanticoregreen.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    public boolean getIsRideable() {
        return false;
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }

    @Override
    public int maxFlyingHeight() {
        return 10;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    public double getMountedYOffset() {
        return (this.getBbHeight() * 0.75D) - 0.1D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), -0.1D, callback);
        passenger.setYRot(this.getYRot());
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    public boolean isOnAir() {
        return this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ()));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
            this.mouthCounter = 0;
        }
        if (this.tailCounter > 0 && ++this.tailCounter > 8) {
            this.tailCounter = 0;
        }
        if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
            this.wingFlapCounter = 0;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (isOnAir() && isFlyer() && this.random.nextInt(5) == 0) {
            this.wingFlapCounter = 1;
        }

        if (this.random.nextInt(200) == 0) {
            moveTail();
        }

        if (!this.level().isClientSide() && isFlyer() && isOnAir()) {
            float myFlyingSpeed = MoCTools.getMyMovementSpeed(this);
            int wingFlapFreq = (int) (25 - (myFlyingSpeed * 10));
            if (!this.isVehicle() || wingFlapFreq < 5) {
                wingFlapFreq = 5;
            }
            if (this.random.nextInt(wingFlapFreq) == 0) {
                wingFlap();
            }
        }

        if (isFlyer()) {
            if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
                this.wingFlapCounter = 0;
            }
            if (this.wingFlapCounter == 5 && !this.level().isClientSide()) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_WINGFLAP.get());
            }
        }

        if (getIsPoisoning()) {
            this.poisontimer++;
            if (this.poisontimer == 1) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_SCORPION_STING.get());
            }
            if (this.poisontimer > 50) {
                this.poisontimer = 0;
                setPoisoning(false);
            }
        }
        if (!this.level().isClientSide()) {
            if (isFlyer() && this.random.nextInt(500) == 0) {
                wingFlap();
            }

            if (!this.isVehicle() && this.random.nextInt(200) == 0) {
                MoCTools.findMobRider(this);
            }
        }
    }

    @Override
    public void makeEntityJump() {
        wingFlap();
        super.makeEntityJump();
    }

    public void wingFlap() {
        if (this.isFlyer() && this.wingFlapCounter == 0) {
            this.wingFlapCounter = 1;
            if (!this.level().isClientSide()) {
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
            }
        }
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 0) { // cola
            setPoisoning(true);
        } else if (animationType == 3) { // aleteo
            this.wingFlapCounter = 1;
        }
    }

    public boolean getIsPoisoning() {
        return this.isPoisoning;
    }

    public void setPoisoning(boolean flag) {
        if (flag && !this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
        }
        this.isPoisoning = flag;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != this && entity instanceof LivingEntity living && this.shouldAttackPlayers() && getIsAdult()) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag) {
            applyStingMoC(target);
        }
        return flag;
    }

    private void applyStingMoC(Entity target) {
        if (!getIsPoisoning() && this.random.nextInt(5) == 0 && target instanceof LivingEntity living) {
            setPoisoning(true);
            if (getTypeMoC() == 4 || getTypeMoC() == 2) { // normales
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0), this);
            } else if (getTypeMoC() == 3) { // azul
                living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 0), this);
            } else if (getTypeMoC() == 1) { // roja
                if (target instanceof Player && !this.level().isClientSide() && !this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
                    living.igniteForSeconds(15);
                }
            }
        } else {
            openMouth();
        }
    }

    public boolean swingingTail() {
        return getIsPoisoning() && this.poisontimer < 15;
    }

    @Override
    protected SoundEvent getDeathSound() {
        openMouth();
        return MoCSounds.ENTITY_LION_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return MoCSounds.ENTITY_LION_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return MoCSounds.ENTITY_LION_AMBIENT.get();
    }

    @Override
    public float getSizeFactor() {
        return 1.4F;
    }

    // Huevo de mantícora en la tirada rara; si no, quitina o aguijón según la variante.
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextInt(100) < MoCConfig.rareItemDropChance) {
            MoCTools.spawnAtLocation(this, MoCItemEgg.stackOf(getTypeMoC() + 61));
        } else {
            MoCEntityHelper.dropDefault(this, level, source, getDropItemMoC());
        }
    }

    private Item getDropItemMoC() {
        boolean flag = this.random.nextInt(100) < MoCConfig.rareItemDropChance;

        return switch (getTypeMoC()) {
            case 1 -> flag ? MoCItems.scorpStingNether.get() : MoCItems.chitinNether.get();
            case 2 -> flag ? MoCItems.scorpStingCave.get() : MoCItems.chitinCave.get();
            case 3 -> flag ? MoCItems.scorpStingFrost.get() : MoCItems.chitinFrost.get();
            case 4 -> flag ? MoCItems.scorpStingDirt.get() : MoCItems.chitin.get();
            default -> MoCItems.chitin.get();
        };
    }
}
