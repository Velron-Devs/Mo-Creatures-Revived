package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityMouse extends MoCEntityAnimal {

    public MoCEntityMouse(EntityType<? extends MoCEntityMouse> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EntityAIFleeFromPlayer(this, 1.2D, 4D));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.4D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();

        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(3) + 1);
        }
    }

    @Override
    public ResourceLocation getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "miceb.png";
            case 3 -> "micew.png";
            default -> "miceg.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean checkSpawningBiome() {
        if (this.level().getBiome(this.blockPosition()).is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(3); // ratones blancos
        }
        return true;
    }

    public boolean getIsPicked() {
        return this.getVehicle() != null;
    }

    public boolean climbing() {
        return !this.onGround() && onClimbable();
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        BlockState state = level.getBlockState(this.blockPosition().below());
        return level.isUnobstructed(this) && level.noCollision(this) && !level.containsAnyLiquid(this.getBoundingBox())
                && (state.is(Blocks.COBBLESTONE) || state.is(BlockTags.PLANKS) || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.STONE)
                || state.is(Blocks.GRANITE) || state.is(Blocks.DIORITE) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.GRASS_BLOCK));
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_MOUSE_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_MOUSE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_MOUSE_AMBIENT.get();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player player && this.level().isClientSide) {
            return super.getYOffsetMoC() - (player.isLocalPlayer() ? 0.7D : 0.1D);
        }
        return super.getYOffsetMoC();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.getVehicle() == null) {
            if (!this.level().isClientSide && this.startRiding(player)) {
                this.setYRot(player.getYRot());
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.onGround() && this.getVehicle() != null) {
            this.setYRot(this.getVehicle().getYRot());
        }
    }

    public boolean upsideDown() {
        return getIsPicked();
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }
}
