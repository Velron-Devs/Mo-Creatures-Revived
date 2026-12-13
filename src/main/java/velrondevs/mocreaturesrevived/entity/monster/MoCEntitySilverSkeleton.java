package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;

public class MoCEntitySilverSkeleton extends MoCEntityMob {

    public int attackCounterLeft;
    public int attackCounterRight;

    public MoCEntitySilverSkeleton(EntityType<? extends MoCEntitySilverSkeleton> type, Level level) {
        super(type, level);
        this.texture = "silverskeleton.png";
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
                .add(Attributes.MAX_HEALTH, 25.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            setSprinting(this.getTarget() != null);
        }

        if (this.attackCounterLeft > 0 && ++this.attackCounterLeft > 10) {
            this.attackCounterLeft = 0;
        }

        if (this.attackCounterRight > 0 && ++this.attackCounterRight > 10) {
            this.attackCounterRight = 0;
        }

        super.aiStep();
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 1) { // brazo izquierdo
            this.attackCounterLeft = 1;
        }
        if (animationType == 2) { // brazo derecho
            this.attackCounterRight = 1;
        }
    }

    /** Arranca los contadores de ataque y sincroniza la animación. */
    private void startAttackAnimation() {
        if (!this.level().isClientSide()) {
            if (this.random.nextInt(2) == 0) {
                this.attackCounterLeft = 1;
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
            } else {
                this.attackCounterRight = 1;
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 2));
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        startAttackAnimation();
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public float getSpeed() {
        return isSprinting() ? 0.35F : 0.2F;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SKELETON_STEP, 0.15F, 1.0F);
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }
}
