package velrondevs.mocreaturesrevived.entity.ambient;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;

public class MoCEntityButterfly extends MoCEntityInsect {

    private int fCounter;

    public MoCEntityButterfly(EntityType<? extends MoCEntityButterfly> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide() && getIsFlying() && this.random.nextInt(200) == 0) {
            setIsFlying(false);
        }
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(10) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "bfagalaisurticae.png";
            case 2 -> "bfargyreushyperbius.png";
            case 3 -> "bfathymanefte.png";
            case 4 -> "bfcatopsiliapomona.png";
            case 5 -> "bfmorphopeleides.png";
            case 6 -> "bfvanessaatalanta.png";
            case 7 -> "bfpierisrapae.png";
            case 8 -> "mothcamptogrammabilineata.png";
            case 9 -> "mothidiaaemula.png";
            case 10 -> "moththyatirabatis.png";
            default -> "bfpierisrapae.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public float tFloat() {
        if (!getIsFlying()) {
            return 0F;
        }
        if (++this.fCounter > 1000) {
            this.fCounter = 0;
        }

        return Mth.cos(this.fCounter * 0.1F) * 0.2F;
    }

    @Override
    public float getSizeFactor() {
        if (getTypeMoC() < 8) {
            return 0.7F;
        }
        return 1.0F;
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(BlockItemTags.SMALL_FLOWERS.item());
    }

    @Override
    public boolean isAttractedToLight() {
        return getTypeMoC() > 7;
    }

    @Override
    public boolean isFlyer() {
        return true;
    }

    @Override
    public float getSpeed() {
        if (getIsFlying()) {
            return 0.13F;
        }
        return 0.10F;
    }
}
