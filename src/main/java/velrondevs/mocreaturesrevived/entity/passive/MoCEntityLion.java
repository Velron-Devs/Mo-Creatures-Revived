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

public class MoCEntityLion extends MoCEntityBigCat {

    public MoCEntityLion(EntityType<? extends MoCEntityLion> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBigCat.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 8.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            if (this.random.nextInt(20) == 0) {
                setTypeMoC(this.random.nextInt(2) + 6); // leones blancos
            } else {
                setTypeMoC(this.random.nextInt(2) + 1);
            }
        }
        super.selectType();
    }

    @Override
    public ResourceLocation getTexture() {
        String name = switch (getTypeMoC()) {
            case 2, 3 -> "bcmalelion.png";
            case 6, 7, 8 -> "bcwhitelion.png";
            default -> "bcfemalelion.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean hasMane() {
        return getIsAdult() && ((getTypeMoC() >= 2 && getTypeMoC() < 4) || getTypeMoC() == 7);
    }

    @Override
    public boolean isFlyer() {
        return getTypeMoC() == 3 || getTypeMoC() == 5 || getTypeMoC() == 8;
    }

    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        if (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() < 3) {
            return "liger";
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return "liard";
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return "lither";
        }
        return "lion";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        if (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() < 3) {
            return 1;
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return 1;
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return 1;
        }
        int x = 0;
        if (mate instanceof MoCEntityLion lion) {
            int own = getTypeMoC();
            int other = lion.getTypeMoC();
            if ((own == 1 && other == 2) || (own == 2 && other == 1)) {
                x = this.random.nextInt(2) + 1;
            }
            if ((own == 6 && other == 7) || (own == 7 && other == 6)) {
                x = this.random.nextInt(2) + 6;
            }
            if ((own == 7 && other == 1) || (own == 6 && other == 2) || (own == 1 && other == 7)
                    || (own == 2 && other == 6)) {
                x = this.random.nextInt(2) + 1;
            }
        }
        return x;
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        if (getTypeMoC() == 2 && mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() < 3) {
            return true;
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == 1) {
            return true;
        }
        if (getTypeMoC() == 2 && mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return true;
        }
        return mate instanceof MoCEntityLion lion && getOffspringTypeInt(lion) != 0;
    }

    @Override
    public boolean readytoBreed() {
        return (getTypeMoC() < 3 || getTypeMoC() == 6 || getTypeMoC() == 7) && super.readytoBreed();
    }

    @Override
    public float calculateMaxHealth() {
        if (getTypeMoC() == 2 || getTypeMoC() == 7) {
            return 35F;
        }
        return getTypeMoC() == 4 ? 40F : 30F;
    }

    @Override
    public double calculateAttackDmg() {
        return 7D;
    }

    @Override
    public double getAttackRange() {
        return getTypeMoC() == 1 || getTypeMoC() == 6 ? 12D : 8D;
    }

    @Override
    public int getMaxEdad() {
        if (getTypeMoC() == 1 || getTypeMoC() == 6) {
            return 110;
        }
        return getTypeMoC() == 9 ? 100 : 120;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && getIsTamed() && (getTypeMoC() == 2 || getTypeMoC() == 7) && stack.is(MoCItems.essencelight.get())) {
            return useEssenceMoC(player, hand, getTypeMoC() + 1);
        }

        result = rideIfPossibleMoC(player);
        return result != null ? result : super.mobInteract(player, hand);
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return canHuntMoC(entity, MoCEntityLion.class, 2F);
    }
}
