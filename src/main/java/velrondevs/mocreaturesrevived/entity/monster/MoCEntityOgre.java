package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.network.message.MoCMessageExplode;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityOgre extends MoCEntityMob {

    public int attackCounterLeft;
    public int attackCounterRight;
    private int movingHead;
    public int smashCounter;
    public int armToAnimate; // 1 = izquierdo, 2 = derecho, 3 = los dos
    public int attackCounter;

    public MoCEntityOgre(EntityType<? extends MoCEntityOgre> type, Level level) {
        super(type, level);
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
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(2) + 1);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != null && (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this))) {
                return true;
            }
            if (entity != this && this.level().getDifficulty().getId() > 0 && entity instanceof LivingEntity living) {
                setTarget(living);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.getLightLevelDependentMagicValue() < 0.5F && super.shouldAttackPlayers();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_OGRE_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_OGRE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_OGRE_AMBIENT.get();
    }

    public boolean isFireStarter() {
        return false;
    }

    /** Potencia de la explosión. */
    public float getDestroyForce() {
        return MoCConfig.ogreStrength;
    }

    /** Radio en el que los ogros "huelen" jugadores. */
    public int getAttackRange() {
        return MoCConfig.ogreAttackRange;
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide()) {
            if (this.smashCounter > 0 && ++this.smashCounter > 10) {
                this.smashCounter = 0;
                performDestroyBlastAttack();
                MoCTools.sendToAllAround(this, new MoCMessageExplode(this.getId()));
            }

            if (this.getTarget() != null && this.random.nextInt(40) == 0 && this.smashCounter == 0
                    && this.attackCounter == 0) {
                startDestroyBlast();
            }
        }

        if (this.attackCounter > 0) {
            if (this.armToAnimate == 3) {
                this.attackCounter++;
            } else {
                this.attackCounter += 2;
            }

            if (this.attackCounter > 10) {
                this.attackCounter = 0;
                this.armToAnimate = 0;
            }
        }
        super.aiStep();
    }

    /** Arranca el contador del golpe de ambos brazos y sincroniza la animación. */
    protected void startDestroyBlast() {
        this.smashCounter = 1;
        MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
    }

    public void performDestroyBlastAttack() {
        if (this.deathTime > 0) {
            return;
        }
        MoCTools.DestroyBlast(this, this.getX(), this.getY() + 1.0D, this.getZ(), getDestroyForce(), isFireStarter());
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return false;
    }

    /** Arranca el golpe de un brazo y sincroniza la animación. */
    protected void startArmSwingAttack() {
        if (this.level().isClientSide() || this.smashCounter != 0) {
            return;
        }
        int type = getTypeMoC();
        boolean leftArm = (type == 2 || type == 4 || type == 6) && this.random.nextInt(2) == 0;

        this.attackCounter = 1;
        this.armToAnimate = leftArm ? 1 : 2;
        MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), this.armToAnimate));
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType != 0) {
            this.attackCounter = 1;
            this.armToAnimate = animationType;
        }
    }

    public int getMovingHead() {
        if (getTypeMoC() == 1) { // ogro de una cabeza
            return 1;
        }

        if (this.random.nextInt(60) == 0) {
            this.movingHead = this.random.nextInt(2) + 2; // cambia la cabeza que mira: 2 o 3
        }
        return this.movingHead;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        startArmSwingAttack();
        return super.doHurtTarget(serverLevel, target);
    }
}
