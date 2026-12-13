package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityFirefly extends MoCEntityInsect {

    private int soundCount;

    public MoCEntityFirefly(EntityType<? extends MoCEntityFirefly> type, Level level) {
        super(type, level);
        this.texture = "firefly.png";
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            Player player = this.level().getNearestPlayer(this, 5D);
            if (player != null && getIsFlying() && --this.soundCount == -1) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_CRICKET_FLY.get());
                this.soundCount = 20;
            }

            if (getIsFlying() && this.random.nextInt(500) == 0) {
                setIsFlying(false);
            }
        }
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.12F;
        }
        return 0.10F;
    }
}
