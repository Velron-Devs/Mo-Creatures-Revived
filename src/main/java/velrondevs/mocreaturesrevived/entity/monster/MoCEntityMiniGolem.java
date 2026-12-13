package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityMiniGolem extends MoCEntityMob {

    public int tcounter;
    public MoCEntityThrowableRock tempRock;
    private static final EntityDataAccessor<Boolean> ANGRY = SynchedEntityData.defineId(MoCEntityMiniGolem.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_ROCK = SynchedEntityData.defineId(MoCEntityMiniGolem.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityMiniGolem(EntityType<? extends MoCEntityMiniGolem> type, Level level) {
        super(type, level);
        this.texture = "minigolem.png";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANGRY, false);
        builder.define(HAS_ROCK, false);
    }

    public boolean getIsAngry() {
        return this.entityData.get(ANGRY);
    }

    public void setIsAngry(boolean flag) {
        this.entityData.set(ANGRY, flag);
    }

    public boolean getHasRock() {
        return this.entityData.get(HAS_ROCK);
    }

    public void setHasRock(boolean flag) {
        this.entityData.set(HAS_ROCK, flag);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            setIsAngry(this.getTarget() != null);

            if (getIsAngry()) {
                if (!getHasRock() && this.random.nextInt(30) == 0) {
                    acquireTRock();
                }

                if (getHasRock()) {
                    this.getNavigation().stop();
                    attackWithTRock();
                }
            }
        }
    }

    protected void acquireTRock() {
        BlockState rockState = MoCTools.destroyRandomBlockWithIBlockState(this, 3D);
        if (rockState == null) {
            this.tcounter = 1;
            setHasRock(false);
            return;
        }

        // roca "sostenida" sobre la cabeza
        MoCEntityThrowableRock rock =
                new MoCEntityThrowableRock(this.level(), this, this.getX(), this.getY() + 1.5D, this.getZ());
        this.level().addFreshEntity(rock);
        rock.setState(rockState);
        rock.setBehavior(1);
        this.tempRock = rock;
        setHasRock(true);
    }

    @Override
    public boolean isMovementCeased() {
        return getHasRock() && this.getTarget() != null;
    }

    protected void attackWithTRock() {
        if (this.tempRock == null || this.tempRock.isRemoved()) {
            setHasRock(false);
            this.tcounter = 0;
            return;
        }
        this.tcounter++;

        if (this.tcounter < 50) {
            // mantiene la roca sobre la cabeza
            this.tempRock.setPos(this.getX(), this.getY() + 1.0D, this.getZ());
        }

        if (this.tcounter >= 50) {
            // lanza una roca nueva y destruye la sostenida
            if (this.getTarget() != null && this.distanceTo(this.getTarget()) < 48F) {
                MoCTools.ThrowStone(this, this.getTarget(), this.tempRock.getState(), 10D, 0.25D);
            }

            this.tempRock.discard();
            setHasRock(false);
            this.tcounter = 0;
        }
    }

    @Override
    public float getSizeFactor() {
        return 1.0F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_WALK.get());
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_GOLEM_DYING.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_GOLEM_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_GOLEM_AMBIENT.get();
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }
}
