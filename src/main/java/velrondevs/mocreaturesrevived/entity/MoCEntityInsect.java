package velrondevs.mocreaturesrevived.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;

/**
 * Insecto. Las subclases se registran con tamaño 0.2 x 0.2 y van en la etiqueta de artrópodos.
 */
public class MoCEntityInsect extends MoCEntityAmbient {

    private int climbCounter;
    protected EntityAIWanderMoC2 wander;

    private static final EntityDataAccessor<Boolean> IS_FLYING = SynchedEntityData.defineId(MoCEntityInsect.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityInsect(EntityType<? extends MoCEntityInsect> type, Level level) {
        super(type, level);
        this.goalSelector.addGoal(2, this.wander = new EntityAIWanderMoC2(this, 1.0D, 80));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAmbient.createAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_FLYING, false);
    }

    @Override
    public boolean isFlyer() {
        return false;
    }

    @Override
    public boolean isFlyingAlone() {
        return getIsFlying();
    }

    @Override
    public boolean getIsFlying() {
        return this.entityData.get(IS_FLYING);
    }

    public void setIsFlying(boolean flag) {
        this.entityData.set(IS_FLYING, flag);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (!getIsFlying() && onClimbable() && !this.onGround()) {
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
            }

            if (isFlyer() && !getIsFlying() && this.random.nextInt(getFlyingFreq()) == 0) {
                for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(4D, 4D, 4D))) {
                    if (entity instanceof LivingEntity && entity.getBbWidth() >= 0.4F && entity.getBbHeight() >= 0.4F
                            && hasLineOfSight(entity)) {
                        setIsFlying(true);
                        this.wander.makeUpdate();
                    }
                }
            }

            if (isFlyer() && !getIsFlying() && this.random.nextInt(200) == 0) {
                setIsFlying(true);
                this.wander.makeUpdate();
            }

            if (isAttractedToLight() && this.random.nextInt(50) == 0) {
                int[] coords = MoCTools.ReturnNearestBlockCoord(this, Blocks.TORCH, 8D);
                if (coords[0] > -1000) {
                    this.getNavigation().moveTo(coords[0], coords[1], coords[2], 1.0D);
                }
            }

            // el insecto volador se mueve constantemente en el aire
            if (getIsFlying() && this.getNavigation().isDone() && !isMovementCeased() && this.getTarget() == null) {
                this.wander.makeUpdate();
            }
        } else if (this.climbCounter > 0 && ++this.climbCounter > 8) {
            this.climbCounter = 0;
        }
    }

    /** ¿Lo atrae la luz? */
    public boolean isAttractedToLight() {
        return false;
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 1) { // animación de trepar
            this.climbCounter = 1;
        }
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return getCanSpawnHereAnimal(level) && getCanSpawnHereCreature(level);
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 4;
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision;
    }

    public boolean climbing() {
        return this.climbCounter != 0;
    }

    @Override
    public void jumpFromGround() {
    }

    protected int getFlyingFreq() {
        return 20;
    }

    @Override
    public PathNavigation getNavigation() {
        if (this.navigatorFlyer != null && this.getIsFlying()) {
            return this.navigatorFlyer;
        }
        return super.getNavigation();
    }
}
