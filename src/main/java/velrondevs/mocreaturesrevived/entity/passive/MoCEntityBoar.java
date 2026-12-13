package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.pig.PigSoundVariants;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;

public class MoCEntityBoar extends MoCEntityAnimal {

    public MoCEntityBoar(EntityType<? extends MoCEntityBoar> type, Level level) {
        super(type, level);
        setEdad(this.random.nextInt(15) + 45);
        setAdult(this.random.nextInt(4) != 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIFleeFromPlayer(this, 1.0D, 4D));
        this.goalSelector.addGoal(3, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAIHunt(this, Animal.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/" + (getIsAdult() ? "boara.png" : "boarb.png"));
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity != null && (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this))) {
                return true;
            }
            if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers() && getIsAdult()) {
                setTarget(living);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isNotScared() {
        return getIsAdult();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().hurtSound().value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIG_SOUNDS.get(PigSoundVariants.SoundSet.CLASSIC).adultSounds().deathSound().value();
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntityBoar) && super.canAttackTarget(entity);
    }

    @Override
    public boolean isReadyToHunt() {
        return this.getIsAdult() && !this.isMovementCeased();
    }

    @Override
    public float getSizeFactor() {
        return getIsAdult() ? 1F : getEdad() * 0.01F;
    }
}
