package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.registry.MoCItems;

public class MoCEntityPanther extends MoCEntityBigCat {

    public MoCEntityPanther(EntityType<? extends MoCEntityPanther> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBigCat.createAttributes()
                .add(Attributes.MAX_HEALTH, 25.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 8.0D);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/bcpuma.png");
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(1);
        }
        super.selectType();
    }

    @Override
    public boolean isFlyer() {
        return getTypeMoC() == 2;
    }

    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        if (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return "panthard";
        }
        if (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() == 1) {
            return "panthger";
        }
        if (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2) {
            return "lither";
        }
        return "panther";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        return 1;
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        return (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1)
                || (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1)
                || (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() == 1)
                || (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2);
    }

    @Override
    public float calculateMaxHealth() {
        return 25F;
    }

    @Override
    public double calculateAttackDmg() {
        return 6D;
    }

    @Override
    public double getAttackRange() {
        return 8D;
    }

    @Override
    public int getMaxEdad() {
        return getTypeMoC() >= 4 ? 110 : 100;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getIsTamed() && getTypeMoC() == 1 && stack.is(MoCItems.essencedarkness.get())) {
            return useEssenceMoC(player, hand, 2);
        }

        result = rideIfPossibleMoC(player);
        return result != null ? result : super.mobInteract(player, hand);
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return canHuntMoC(entity, MoCEntityPanther.class, 1.5F);
    }
}
