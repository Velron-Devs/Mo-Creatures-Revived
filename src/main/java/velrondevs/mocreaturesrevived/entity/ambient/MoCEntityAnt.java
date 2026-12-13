package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;

public class MoCEntityAnt extends MoCEntityInsect {

    private static final EntityDataAccessor<Boolean> FOUND_FOOD = SynchedEntityData.defineId(MoCEntityAnt.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityAnt(EntityType<? extends MoCEntityAnt> type, Level level) {
        super(type, level);
        this.texture = "ant.png";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new EntityAIWanderMoC2(this, 1.2D));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FOUND_FOOD, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityInsect.createAttributes().add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    public boolean getHasFood() {
        return this.entityData.get(FOUND_FOOD);
    }

    public void setHasFood(boolean flag) {
        this.entityData.set(FOUND_FOOD, flag);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (!getHasFood()) {
                ItemEntity food = MoCTools.getClosestFood(this, 8D);
                if (food == null || !food.isAlive()) {
                    return;
                }
                if (food.getVehicle() == null) {
                    float f = food.distanceTo(this);
                    if (f > 1.0F) {
                        faceLocation(Mth.floor(food.getX()), Mth.floor(food.getY()), Mth.floor(food.getZ()), 30F);
                        getMyOwnPath(food, f);
                        return;
                    }
                    if (f < 1.0F) {
                        exchangeItem(food);
                        setHasFood(true);
                        return;
                    }
                }
            }
        }

        if (getHasFood() && !this.isVehicle()) {
            ItemEntity food = MoCTools.getClosestFood(this, 2D);
            if (food != null && food.getVehicle() == null) {
                food.startRiding(this);
                return;
            }

            if (!this.isVehicle()) {
                setHasFood(false);
            }
        }
    }

    private void exchangeItem(ItemEntity item) {
        ItemEntity cargo = new ItemEntity(this.level(), this.getX(), this.getY() + 0.2D, this.getZ(), item.getItem().copy());
        item.discard();
        if (!this.level().isClientSide()) {
            this.level().addFreshEntity(cargo);
        }
    }

    @Override
    public boolean getIsFlying() {
        return false;
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && MoCTools.isItemEdible(stack);
    }

    @Override
    public boolean isFlyer() {
        return false;
    }

    @Override
    public float getSpeed() {
        if (getHasFood()) {
            return 0.05F;
        }
        return 0.15F;
    }
}
