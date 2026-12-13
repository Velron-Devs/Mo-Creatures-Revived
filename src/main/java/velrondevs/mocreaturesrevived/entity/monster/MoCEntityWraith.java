package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityWraith extends MoCEntityMob {

    public int attackCounter;

    public MoCEntityWraith(EntityType<? extends MoCEntityWraith> type, Level level) {
        super(type, level);
        this.texture = "wraith.png";
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(level.getDifficulty().getId() == 1 ? 2.0D : 3.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_WRAITH_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_WRAITH_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_WRAITH_AMBIENT.get();
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public int maxFlyingHeight() {
        return 10;
    }

    @Override
    public int minFlyingHeight() {
        return 3;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        startArmSwingAttack();
        return super.doHurtTarget(serverLevel, target);
    }

    /** Arranca el contador de ataque y sincroniza la animación. */
    private void startArmSwingAttack() {
        if (!this.level().isClientSide()) {
            this.attackCounter = 1;
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
        }
    }

    @Override
    public void aiStep() {
        if (this.attackCounter > 0) {
            this.attackCounter += 2;
            if (this.attackCounter > 10) {
                this.attackCounter = 0;
            }
        }
        super.aiStep();
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 1) {
            this.attackCounter = 1;
        }
    }
}
