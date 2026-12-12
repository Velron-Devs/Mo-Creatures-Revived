package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

public class MoCEntityGrizzlyBear extends MoCEntityBear {

    public MoCEntityGrizzlyBear(EntityType<? extends MoCEntityGrizzlyBear> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBear.createAttributes().add(Attributes.MAX_HEALTH, 40.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(1);
        }
        super.selectType();
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/bearbrowm.png");
    }

    @Override
    public float getBearSize() {
        return 1.2F;
    }

    @Override
    public int getMaxEdad() {
        return 120;
    }

    @Override
    public float calculateMaxHealth() {
        return 40;
    }

    @Override
    public double getAttackRange() {
        return 6D * (this.level().getDifficulty().getId() > 1 ? 2 : 1);
    }

    @Override
    public int getAttackStrength() {
        return 3 * this.level().getDifficulty().getId();
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.getLightLevelDependentMagicValue() < 0.4F && super.shouldAttackPlayers();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final ItemStack stack = player.getItemInHand(hand);
        result = feedCub(player, stack);
        if (result == null) {
            result = whipOrRide(player, stack);
        }
        return result != null ? result : super.mobInteract(player, hand);
    }

    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        return "grizzlybear";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        return 1;
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        return mate instanceof MoCEntityGrizzlyBear;
    }
}
