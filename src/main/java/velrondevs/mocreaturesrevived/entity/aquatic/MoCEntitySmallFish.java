package velrondevs.mocreaturesrevived.entity.aquatic;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAquatic;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

public class MoCEntitySmallFish extends MoCEntityTameableAquatic {

    public static final String[] fishNames = {"Anchovy", "Angelfish", "Angler", "Clownfish", "Goldfish", "Hippotang", "Manderin"};

    public MoCEntitySmallFish(EntityType<? extends MoCEntitySmallFish> type, Level level) {
        super(type, level);
        setEdad(70 + this.random.nextInt(30));
    }

    public static MoCEntitySmallFish createEntity(Level level, int type) {
        return switch (type) {
            case 1 -> MoCEntityTypes.ANCHOVY.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 2 -> MoCEntityTypes.ANGELFISH.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 3 -> MoCEntityTypes.ANGLER.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 5 -> MoCEntityTypes.GOLDFISH.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 6 -> MoCEntityTypes.HIPPOTANG.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            case 7 -> MoCEntityTypes.MANDERIN.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            default -> MoCEntityTypes.CLOWNFISH.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        };
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EntityAIPanicMoC(this, 1.3D));
        this.goalSelector.addGoal(2, new EntityAIFleeFromEntityMoC(this,
                entity -> entity.getBbHeight() > 0.3F || entity.getBbWidth() > 0.3F, 2.0F, 0.6D, 1.5D));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 1.0D, 80));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(fishNames.length) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "smallfish_anchovy.png";
            case 2 -> "smallfish_angelfish.png";
            case 3 -> "smallfish_angler.png";
            case 5 -> "smallfish_goldfish.png";
            case 6 -> "smallfish_hippotang.png";
            case 7 -> "smallfish_manderin.png";
            default -> "smallfish_clownfish.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean canBeTrappedInNet() {
        return true;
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

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && getIsTamed() && this.random.nextInt(100) == 0 && getHealth() < getMaxHealth()) {
            this.setHealth(getMaxHealth());
        }
        if (!this.isInWater()) {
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
        if (!this.isInWater()) {
            return 0.5F;
        }
        return 0.3F;
    }

    @Override
    protected boolean isFisheable() {
        return !getIsTamed();
    }

    @Override
    public float yawRotationOffset() {
        if (!this.isInWater()) {
            return 90F;
        }
        return 90F + super.yawRotationOffset();
    }

    @Override
    public float rollRotationOffset() {
        if (!this.isInWater()) {
            return -90F;
        }
        return 0F;
    }

    @Override
    public int nameYOffset() {
        return -25;
    }

    @Override
    protected boolean usesNewAI() {
        return true;
    }

    @Override
    public float getSpeed() {
        return 0.10F;
    }

    @Override
    public boolean isMovementCeased() {
        return !isInWater();
    }

    @Override
    protected double minDivingDepth() {
        return 0.2D;
    }

    @Override
    protected double maxDivingDepth() {
        return 2.0D;
    }

    @Override
    public int getMaxEdad() {
        return 120;
    }

    @Override
    public boolean isNotScared() {
        return getIsTamed();
    }

    @Override
    public float getAdjustedZOffset() {
        if (!isInWater()) {
            return 0.1F;
        }
        return 0F;
    }

    protected int getEggNumber() {
        return 80;
    }
}
