package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityBee extends MoCEntityInsect {

    private int soundCount;

    public MoCEntityBee(EntityType<? extends MoCEntityBee> type, Level level) {
        super(type, level);
        this.texture = "bee.png";
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (getIsFlying() && --this.soundCount == -1) {
                Player player = this.level().getNearestPlayer(this, 5D);
                if (player != null) {
                    MoCTools.playCustomSound(this, getMySound());
                    this.soundCount = 20;
                }
            }

            if (getIsFlying() && this.random.nextInt(500) == 0) {
                setIsFlying(false);
            }
        }
    }

    private SoundEvent getMySound() {
        if (getTarget() != null) {
            return MoCSounds.ENTITY_BEE_UPSET.get();
        }
        return MoCSounds.ENTITY_BEE_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 2000;
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity living) {
                if (entity != this && this.level().getDifficulty() != Difficulty.PEACEFUL) {
                    setTarget(living);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(BlockItemTags.SMALL_FLOWERS.item());
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.15F;
        }
        return 0.12F;
    }

    @Override
    public boolean isFlyer() {
        return true;
    }
}
