package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityFly extends MoCEntityInsect {

    private int soundCount;

    public MoCEntityFly(EntityType<? extends MoCEntityFly> type, Level level) {
        super(type, level);
        this.texture = "fly.png";
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (getIsFlying() && this.random.nextInt(200) == 0) {
                setIsFlying(false);
            }
            if (getIsFlying() && --this.soundCount == -1) {
                Player player = this.level().getNearestPlayer(this, 5D);
                if (player != null) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_FLY_AMBIENT.get());
                    this.soundCount = 55;
                }
            }
        }
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.ROTTEN_FLESH);
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.2F;
        }
        return 0.12F;
    }
}
