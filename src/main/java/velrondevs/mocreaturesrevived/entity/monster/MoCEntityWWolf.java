package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBigCat;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;

public class MoCEntityWWolf extends MoCEntityMob {

    public int mouthCounter;
    public int tailCounter;

    public MoCEntityWWolf(EntityType<? extends MoCEntityWWolf> type, Level level) {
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
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(4) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "wolfblack.png";
            case 3 -> "wolftimber.png"; // lobo de nieve
            case 4 -> "wolfdark.png";
            case 5 -> "wolfbright.png";
            default -> "wolfwild.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.random.nextInt(200) == 0) {
            moveTail();
        }
        if (this.mouthCounter > 0 && ++this.mouthCounter > 15) {
            this.mouthCounter = 0;
        }
        if (this.tailCounter > 0 && ++this.tailCounter > 8) {
            this.tailCounter = 0;
        }
    }

    @Override
    public boolean checkSpawningBiome() {
        if (MoCTools.Biomekind(this.level(), this.blockPosition()).is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(3);
        }
        selectType();
        return true;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return checkSpawningBiome() && level.canSeeSky(this.blockPosition()) && super.checkSpawnRules(level, reason);
    }

    @Nullable
    public LivingEntity getClosestTarget(Entity entity, double d) {
        double best = -1D;
        LivingEntity result = null;
        for (Entity other : this.level().getEntities(this, this.getBoundingBox().expandTowards(d, d, d))) {
            if (!(other instanceof LivingEntity living) || other == entity || other == entity.getVehicle()
                    || other instanceof Player || other instanceof Monster || other instanceof MoCEntityBigCat
                    || other instanceof MoCEntityBear || other instanceof Cow
                    || (other instanceof Wolf && !MoCConfig.attackWolves)
                    || (other instanceof MoCEntityHorse && !MoCConfig.attackHorses)) {
                continue;
            }
            double dist = other.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if ((d < 0.0D || dist < d * d) && (best == -1D || dist < best) && living.hasLineOfSight(entity)) {
                best = dist;
                result = living;
            }
        }
        return result;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_WOLF_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return MoCSounds.ENTITY_WOLF_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        return MoCSounds.ENTITY_WOLF_AMBIENT.get();
    }

    public double getMountedYOffset() {
        return (this.getBbHeight() * 0.75D) - 0.1D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), 0.1D, callback);
        passenger.setYRot(this.getYRot());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && !this.isVehicle() && this.random.nextInt(100) == 0) {
            MoCTools.findMobRider(this);
        }
    }
}
