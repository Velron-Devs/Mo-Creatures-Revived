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
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

public class MoCEntityLeopard extends MoCEntityBigCat {

    public MoCEntityLeopard(EntityType<? extends MoCEntityLeopard> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBigCat.createAttributes()
                .add(Attributes.MAX_HEALTH, 25.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 6.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            checkSpawningBiome();
        }
        super.selectType();
    }

    @Override
    public boolean checkSpawningBiome() {
        boolean snowy = MoCTools.Biomekind(this.level(), this.blockPosition()).is(Tags.Biomes.IS_SNOWY);
        setTypeMoC(snowy ? 2 : 1);
        return true;
    }

    @Override
    public ResourceLocation getTexture() {
        String name = getTypeMoC() == 2 ? "bcsnowleopard.png" : "bcleopard.png";
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    // el original devolvía "Pantard" (no existe), así que leopardo x pantera no daba cría
    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        if (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return "panthard";
        }
        if (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() == 1) {
            return "leoger";
        }
        if (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2) {
            return "liard";
        }
        return "leopard";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        if (mate instanceof MoCEntityPanther panther && panther.getTypeMoC() == 1) {
            return 1;
        }
        if (mate instanceof MoCEntityTiger tiger && tiger.getTypeMoC() == 1) {
            return 1;
        }
        if (mate instanceof MoCEntityLion lion && lion.getTypeMoC() == 2) {
            return 1;
        }
        return getTypeMoC();
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        return (mate instanceof MoCEntityLeopard leopard && leopard.getTypeMoC() == getTypeMoC())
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
        return 5D;
    }

    @Override
    public double getAttackRange() {
        return 6D;
    }

    @Override
    public int getMaxEdad() {
        return 95;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        result = rideIfPossibleMoC(player);
        return result != null ? result : super.mobInteract(player, hand);
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return canHuntMoC(entity, MoCEntityLeopard.class, 1.3F);
    }
}
