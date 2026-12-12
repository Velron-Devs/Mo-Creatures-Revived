package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityCricket extends MoCEntityInsect {

    private int jumpCounter;
    private int soundCounter;

    public MoCEntityCricket(EntityType<? extends MoCEntityCricket> type, Level level) {
        super(type, level);
        this.texture = "cricketa.png";
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(100) <= 50 ? 1 : 2);
        }
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/" + (getTypeMoC() == 1 ? "cricketa.png" : "cricketb.png"));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel level) {
            if (getIsFlying() && this.random.nextInt(50) == 0) {
                setIsFlying(false);
            }

            if (getIsFlying() || !this.onGround()) {
                Player player = level.getNearestPlayer(this, 5D);
                if (player != null && --this.soundCounter == -1) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_CRICKET_FLY.get());
                    this.soundCounter = 10;
                }
            } else if (!level.getServer().overworld().isDay()) {
                Player player = level.getNearestPlayer(this, 12D);
                if (player != null && --this.soundCounter == -1) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_CRICKET_AMBIENT.get());
                    this.soundCounter = 20;
                }
            }

            if (this.jumpCounter > 0 && ++this.jumpCounter > 30) {
                this.jumpCounter = 0;
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.onGround() && this.jumpCounter == 0) {
            Vec3 motion = this.getDeltaMovement();
            if (motion.x > 0.05D || motion.z > 0.05D || motion.x < -0.05D || motion.z < -0.05D) {
                this.setDeltaMovement(motion.x * 5D, 0.45D, motion.z * 5D);
                this.jumpCounter = 1;
            }
        }
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.12F;
        }
        return 0.15F;
    }

    @Override
    public boolean isFlyer() {
        return true;
    }
}
