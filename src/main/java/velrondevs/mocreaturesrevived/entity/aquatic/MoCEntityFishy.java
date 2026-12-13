package velrondevs.mocreaturesrevived.entity.aquatic;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAquatic;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;

public class MoCEntityFishy extends MoCEntityTameableAquatic {

    public int gestationtime;
    public static final String[] fishNames = {"Blue", "Orange", "Cyan", "Greeny", "Green", "Purple", "Yellow", "Striped",
            "Yellowy", "Red"};
    private static final EntityDataAccessor<Boolean> HAS_EATEN = SynchedEntityData.defineId(MoCEntityFishy.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityFishy(EntityType<? extends MoCEntityFishy> type, Level level) {
        super(type, level);
        setEdad(50 + this.random.nextInt(50));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new EntityAIPanicMoC(this, 1.3D));
        this.goalSelector.addGoal(3, new EntityAIFleeFromEntityMoC(this,
                entity -> entity.getBbHeight() > 0.3F || entity.getBbWidth() > 0.3F, 2.0F, 0.6D, 1.5D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 1.0D, 80));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(fishNames.length) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        int type = getTypeMoC();
        return MoCreaturesRevived.id("textures/models/fishy" + (type >= 1 && type <= 10 ? type : 1) + ".png");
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
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextInt(100) < 70) {
            MoCTools.spawnAtLocation(this, new ItemStack(Items.COD));
        } else {
            int j = this.random.nextInt(2);
            for (int k = 0; k < j; k++) {
                MoCTools.spawnAtLocation(this, MoCItemEgg.stackOf(getTypeMoC()));
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.isSwimmingMoC()) {
            this.setYRot(this.yRotO);
            this.yBodyRot = this.yRotO;
            this.yBodyRotO = this.yRotO;
            this.setXRot(this.xRotO);
        }
        if (!this.level().isClientSide() && getIsTamed() && this.random.nextInt(100) == 0 && getHealth() < getMaxHealth()) {
            this.setHealth(getMaxHealth());
        }
    }

    /**
     * La cría propia de estos peces estaba desactivada en el original (siempre false, a la
     * espera de rehacerla), por eso aquí no hay más código de cría.
     */
    public boolean ReadyforParenting(MoCEntityFishy fishy) {
        return false;
    }

    @Override
    public boolean canBeTrappedInNet() {
        return true;
    }

    @Override
    public int nameYOffset() {
        return -25;
    }

    @Override
    public float rollRotationOffset() {
        if (!this.isSwimmingMoC()) {
            return -90F;
        }
        return 0F;
    }

    @Override
    protected boolean isFisheable() {
        return !getIsTamed();
    }

    @Override
    protected boolean usesNewAI() {
        return true;
    }

    @Override
    public float getSpeed() {
        return 0.10F;
    }

    @Override
    public boolean isMovementCeased() {
        return !isInWater();
    }

    @Override
    protected double minDivingDepth() {
        return 0.2D;
    }

    @Override
    protected double maxDivingDepth() {
        return 2.0D;
    }

    @Override
    public float getSizeFactor() {
        return getEdad() * 0.01F;
    }

    @Override
    public float getAdjustedXOffset() {
        if (!isInWater()) {
            return -0.1F;
        }
        return 0F;
    }

    @Override
    public float getAdjustedYOffset() {
        if (!this.isSwimmingMoC()) {
            return 0.2F;
        }
        return -0.5F;
    }
}
