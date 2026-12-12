package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityDragonfly extends MoCEntityInsect {

    private int soundCount;

    public MoCEntityDragonfly(EntityType<? extends MoCEntityDragonfly> type, Level level) {
        super(type, level);
        this.texture = "dragonflya.png";
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(4) + 1);
        }
    }

    @Override
    public ResourceLocation getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "dragonflya.png";
            case 2 -> "dragonflyb.png";
            case 3 -> "dragonflyc.png";
            default -> "dragonflyd.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide) {
            Player player = this.level().getNearestPlayer(this, 5D);
            if (player != null && getIsFlying() && --this.soundCount == -1) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_DRAGONFLY_AMBIENT.get());
                this.soundCount = 20;
            }

            if (getIsFlying() && this.random.nextInt(200) == 0) {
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
            return 0.25F;
        }
        return 0.12F;
    }

    @Override
    public int maxFlyingHeight() {
        return 4;
    }
}
