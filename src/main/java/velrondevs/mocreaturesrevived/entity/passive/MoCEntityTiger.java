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

public class MoCEntityTiger extends MoCEntityBigCat {

    public MoCEntityTiger(EntityType<? extends MoCEntityTiger> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBigCat.createAttributes()
                .add(Attributes.MAX_HEALTH, 35.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 8.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(20) == 0 ? 2 : 1);
        }
        super.selectType();
    }

    @Override
    public ResourceLocation getTexture() {
        String name = getTypeMoC() == 2 || getTypeMoC() == 3 ? "bcwhitetiger.png" : "bctiger.png";
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean isFlyer() {
        return getTypeMoC() == 3;
    }

    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        if (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2) {
            return "liger";
        }
        if (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return "panthger";
        }
        // el original convertía el leopardo en pantera aquí y fallaba
        if (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return "leoger";
        }
        return "tiger";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        if (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2) {
            return 1;
        }
        if (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return 1;
        }
        if (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return 1;
        }
        return getTypeMoC();
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        return (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() < 3)
                || (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2)
                || (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1)
                || (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1);
    }

    @Override
    public boolean readytoBreed() {
        return getTypeMoC() < 3 && super.readytoBreed();
    }

    @Override
    public float calculateMaxHealth() {
        return getTypeMoC() == 2 ? 40F : 35F;
    }

    @Override
    public double calculateAttackDmg() {
        return getTypeMoC() == 2 ? 8D : 7D;
    }

    @Override
    public double getAttackRange() {
        return 8D;
    }

    @Override
    public int getMaxEdad() {
        return getTypeMoC() > 2 ? 130 : 120;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getIsTamed() && getTypeMoC() == 2 && stack.is(MoCItems.essencelight.get())) {
            return useEssenceMoC(player, hand, 3);
        }

        result = rideIfPossibleMoC(player);
        return result != null ? result : super.mobInteract(player, hand);
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return canHuntMoC(entity, MoCEntityTiger.class, 2F);
    }
}
