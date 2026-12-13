package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;

public class MoCEntityStingRay extends MoCEntityRay {

    private int poisoncounter;
    private int tailCounter;

    public MoCEntityStingRay(EntityType<? extends MoCEntityStingRay> type, Level level) {
        super(type, level);
        setEdad(50 + this.random.nextInt(40));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAquatic.createAttributes().add(Attributes.MAX_HEALTH, 10D);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/stingray.png");
    }

    @Override
    public boolean isPoisoning() {
        return this.tailCounter != 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (!getIsTamed() && ++this.poisoncounter > 250 && this.level().getDifficulty() != Difficulty.PEACEFUL
                    && this.random.nextInt(30) == 0) {
                if (MoCTools.findNearPlayerAndPoison(this, true)) {
                    MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
                    this.poisoncounter = 0;
                }
            }
        } else if (this.tailCounter > 0 && ++this.tailCounter > 50) {
            this.tailCounter = 0;
        }
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 1) { // ataque con la cola
            this.tailCounter = 1;
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount)) {
            if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
                return true;
            }
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity living) {
                if (entity != this) {
                    setTarget(living);
                }
                return true;
            }
        }
        return false;
    }
}
