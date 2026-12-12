package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAquatic;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;

public class MoCEntityJellyFish extends MoCEntityTameableAquatic {

    private int poisoncounter;
    private static final EntityDataAccessor<Boolean> GLOWS = SynchedEntityData.defineId(MoCEntityJellyFish.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityJellyFish(EntityType<? extends MoCEntityJellyFish> type, Level level) {
        super(type, level);
        setEdad(50 + this.random.nextInt(50));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 0.5D, 120));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.15D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(5) + 1);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GLOWS, false);
    }

    public void setGlowing(boolean flag) {
        this.entityData.set(GLOWS, flag);
    }

    public boolean isGlowing() {
        return this.entityData.get(GLOWS);
    }

    @Override
    public float getSpeed() {
        return 0.02F;
    }

    @Override
    public ResourceLocation getTexture() {
        int type = getTypeMoC();
        char letter = type >= 1 && type <= 12 ? (char) ('a' + type - 1) : 'a';
        return MoCreaturesRevived.id("textures/models/jellyfish" + letter + ".png");
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.random.nextInt(200) == 0) {
                setGlowing(!this.level().isDay());
            }
            if (!getIsTamed() && ++this.poisoncounter > 250 && this.shouldAttackPlayers() && this.random.nextInt(30) == 0) {
                if (MoCTools.findNearPlayerAndPoison(this, true)) {
                    this.poisoncounter = 0;
                }
            }
        }
    }

    @Override
    public float pitchRotationOffset() {
        if (!this.isInWater()) {
            return 90F;
        }
        return 0F;
    }

    @Override
    public int nameYOffset() {
        return (int) (getEdad() * -1 / 2.3);
    }

    @Override
    public float getSizeFactor() {
        float myMoveSpeed = MoCTools.getMyMovementSpeed(this);
        float pulseSpeed = 0.08F;
        if (myMoveSpeed > 0F) {
            pulseSpeed = 0.5F;
        }
        float pulseSize = Mth.cos(this.tickCount * pulseSpeed) * 0.2F;
        return getEdad() * 0.01F + (pulseSize / 5);
    }

    @Override
    public boolean canBeTrappedInNet() {
        return true;
    }

    @Override
    public int getMaxEdad() {
        return 100;
    }
}
