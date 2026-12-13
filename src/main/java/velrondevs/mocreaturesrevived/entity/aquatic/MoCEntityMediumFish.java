package velrondevs.mocreaturesrevived.entity.aquatic;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAquatic;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

public class MoCEntityMediumFish extends MoCEntityTameableAquatic {

    public static final String[] fishNames = {"Salmon", "Cod", "Bass"};

    public MoCEntityMediumFish(EntityType<? extends MoCEntityMediumFish> type, Level level) {
        super(type, level);
        setEdad(30 + this.random.nextInt(70));
    }

    public static MoCEntityMediumFish createEntity(Level level, int type) {
        return switch (type) {
            case 2 -> MoCEntityTypes.COD.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 3 -> MoCEntityTypes.BASS.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            default -> MoCEntityTypes.SALMON.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        };
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new EntityAIFleeFromEntityMoC(this,
                entity -> entity.getBbHeight() > 0.6F && entity.getBbWidth() > 0.3F, 2.0F, 0.6D, 1.5D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 1.0D, 50));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(fishNames.length) + 1);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextInt(100) < 70) {
            MoCTools.spawnAtLocation(this, new ItemStack(Items.COD));
        } else {
            int j = this.random.nextInt(2);
            for (int k = 0; k < j; k++) {
                MoCTools.spawnAtLocation(this, MoCItemEgg.stackOf(getEggNumber()));
            }
        }
    }

    protected int getEggNumber() {
        return 70;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && getIsTamed() && this.random.nextInt(100) == 0 && getHealth() < getMaxHealth()) {
            this.setHealth(getMaxHealth());
        }
        if (!this.isSwimmingMoC()) {
            this.setYRot(this.yRotO);
            this.yBodyRot = this.yRotO;
            this.yBodyRotO = this.yRotO;
            this.setXRot(this.xRotO);
        }
    }

    @Override
    public float getSizeFactor() {
        return getEdad() * 0.01F;
    }

    @Override
    public float getAdjustedYOffset() {
        if (!this.isSwimmingMoC()) {
            return 1F;
        }
        return 0.5F;
    }

    @Override
    protected boolean isFisheable() {
        return !getIsTamed();
    }

    @Override
    public float yawRotationOffset() {
        if (!this.isSwimmingMoC()) {
            return 90F;
        }
        return 90F + super.yawRotationOffset();
    }

    @Override
    public float rollRotationOffset() {
        if (!isInWater() && this.onGround()) {
            return -90F;
        }
        return 0F;
    }

    @Override
    public int nameYOffset() {
        return -30;
    }

    @Override
    public float getAdjustedZOffset() {
        if (!isInWater()) {
            return 0.2F;
        }
        return 0F;
    }

    @Override
    public boolean canBeTrappedInNet() {
        return true;
    }

    @Override
    protected boolean usesNewAI() {
        return true;
    }

    @Override
    public float getSpeed() {
        return 0.15F;
    }

    @Override
    public boolean isMovementCeased() {
        return !isInWater();
    }

    @Override
    protected double minDivingDepth() {
        return 0.5D;
    }

    @Override
    protected double maxDivingDepth() {
        return 4.0D;
    }

    @Override
    public int getMaxEdad() {
        return 120;
    }

    @Override
    public boolean isNotScared() {
        return getIsTamed();
    }
}
