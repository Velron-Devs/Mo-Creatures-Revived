package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityMole extends MoCEntityTameableAnimal {

    /** 0 fuera / 1 cavando / 2 bajo tierra / 3 asomándose. */
    private static final EntityDataAccessor<Integer> MOLE_STATE = SynchedEntityData.defineId(MoCEntityMole.class, EntityDataSerializers.INT);

    public MoCEntityMole(EntityType<? extends MoCEntityMole> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/mole.png");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOLE_STATE, 0);
    }

    public boolean isOnDirt() {
        BlockState state = this.level().getBlockState(
                new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getBoundingBox().minY - 0.5D), Mth.floor(this.getZ())));
        return isDiggableBlock(state);
    }

    private boolean isDiggableBlock(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND);
    }

    public int getState() {
        return this.entityData.get(MOLE_STATE);
    }

    public void setState(int i) {
        this.entityData.set(MOLE_STATE, i);
    }

    @Override
    public float pitchRotationOffset() {
        return switch (getState()) {
            case 1 -> -45F;
            case 3 -> 60F;
            default -> 0F;
        };
    }

    @Override
    public float getAdjustedYOffset() {
        return switch (getState()) {
            case 1 -> 0.3F;
            case 2 -> 1F;
            case 3 -> 0.1F;
            default -> 0F;
        };
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide()) {
            return;
        }
        if (this.random.nextInt(10) == 0 && getState() == 1) {
            setState(2);
        }

        if (getState() != 2 && getState() != 1 && isOnDirt()) {
            LivingEntity boogey = getBoogey(4D);
            if (boogey != null && this.hasLineOfSight(boogey)) {
                setState(1);
                this.getNavigation().stop();
            }
        }

        // bajo tierra y sin enemigos: se asoma
        if (this.random.nextInt(20) == 0 && getState() == 2 && getBoogey(4D) == null) {
            setState(3);
            this.getNavigation().stop();
        }

        // si no está sobre tierra, sale
        if (getState() != 0 && !isOnDirt()) {
            setState(0);
        }

        if (this.random.nextInt(30) == 0 && getState() == 3) {
            setState(2);
        }

        // efectos de excavación
        setSprinting(getState() == 1 || getState() == 2);
    }

    @Override
    public boolean isMovementCeased() {
        return getState() == 1 || getState() == 3;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (getState() != 2) {
            return super.hurtServer(serverLevel, source, amount);
        }
        return false;
    }

    @Override
    public boolean isPickable() {
        return getState() != 2 && super.isPickable();
    }

    @Override
    public boolean isPushable() {
        return getState() != 2 && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (getState() != 2) {
            super.doPush(entity);
        }
    }

    @Override
    public boolean isInWall() {
        if (getState() == 2) {
            return false;
        }
        return super.isInWall();
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (getState() == 2) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_RABBIT_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_RABBIT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }
}
