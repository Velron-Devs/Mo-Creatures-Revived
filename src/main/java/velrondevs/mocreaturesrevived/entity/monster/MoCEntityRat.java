package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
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
import net.minecraft.world.phys.AABB;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityRat extends MoCEntityMob {

    public MoCEntityRat(EntityType<? extends MoCEntityRat> type, Level level) {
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
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int i = this.random.nextInt(100);
            if (i <= 65) {
                setTypeMoC(1);
            } else if (i <= 98) {
                setTypeMoC(2);
            } else {
                setTypeMoC(3);
            }
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "ratbl.png";
            case 3 -> "ratw.png";
            default -> "ratb.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        Entity entity = source.getEntity();

        if (entity instanceof LivingEntity living) {
            setTarget(living);
            if (!this.level().isClientSide()) {
                AABB box = new AABB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D,
                        this.getZ() + 1.0D).expandTowards(16D, 4D, 16D);
                for (MoCEntityRat rat : this.level().getEntitiesOfClass(MoCEntityRat.class, box)) {
                    if (rat.getTarget() == null) {
                        rat.setTarget(living);
                    }
                }
            }
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    public boolean climbing() {
        return !this.onGround() && onClimbable();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.random.nextInt(100) == 0 && this.getLightLevelDependentMagicValue() > 0.5F) {
            setTarget(null);
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_RAT_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_RAT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_RAT_AMBIENT.get();
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.getLightLevelDependentMagicValue() < 0.5F && super.shouldAttackPlayers();
    }
}
