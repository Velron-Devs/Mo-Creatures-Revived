package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromEntityMoC;

public class MoCEntityRoach extends MoCEntityInsect {

    public MoCEntityRoach(EntityType<? extends MoCEntityRoach> type, Level level) {
        super(type, level);
        this.texture = "roach.png";
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new EntityAIFleeFromEntityMoC(this,
                entity -> !(entity instanceof MoCEntityCrab) && (entity.getBbHeight() > 0.3F || entity.getBbWidth() > 0.3F),
                6.0F, 0.8D, 1.3D));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide() && getIsFlying() && this.random.nextInt(50) == 0) {
            setIsFlying(false);
        }
    }

    @Override
    public boolean entitiesToInclude(Entity entity) {
        return !(entity instanceof MoCEntityInsect) && super.entitiesToInclude(entity);
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.ROTTEN_FLESH);
    }

    @Override
    protected int getFlyingFreq() {
        return 500;
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.1F;
        }
        return 0.25F;
    }

    @Override
    public boolean isNotScared() {
        return getIsFlying();
    }
}
