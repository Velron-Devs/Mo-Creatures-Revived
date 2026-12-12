package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;

public class MoCEntityHellRat extends MoCEntityRat {

    private int textCounter;

    public MoCEntityHellRat(EntityType<? extends MoCEntityHellRat> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityRat.createAttributes().add(Attributes.MAX_HEALTH, 20.0D);
    }

    @Override
    public void selectType() {
        setTypeMoC(4);
    }

    @Override
    public ResourceLocation getTexture() {
        if (this.random.nextInt(2) == 0) {
            this.textCounter++;
        }
        if (this.textCounter < 10 || this.textCounter > 29) {
            this.textCounter = 10;
        }
        return MoCreaturesRevived.id("textures/models/hellrat" + (this.textCounter / 10) + ".png");
    }

    // El original soltaba "fuego" (sin ítem) en la tirada rara y redstone en el resto.
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextInt(100) >= MoCConfig.rareItemDropChance) {
            MoCEntityHelper.dropDefault(this, level, source, Items.REDSTONE);
        }
    }
}
