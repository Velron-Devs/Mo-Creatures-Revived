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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.registry.MoCItems;

public class MoCEntityPandaBear extends MoCEntityBear {

    public MoCEntityPandaBear(EntityType<? extends MoCEntityPandaBear> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityBear.createAttributes().add(Attributes.MAX_HEALTH, 20.0D);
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
        return MoCreaturesRevived.id("textures/models/bearpanda.png");
    }

    @Override
    public float getBearSize() {
        return 0.8F;
    }

    @Override
    public int getMaxEdad() {
        return 80;
    }

    @Override
    public float calculateMaxHealth() {
        return 20;
    }

    @Override
    public boolean isReadyToHunt() {
        return false;
    }

    @Override
    public int getAttackStrength() {
        return 1;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return false;
    }

    @Override
    public boolean isMyFavoriteFood(ItemStack stack) {
        return getTypeMoC() == 3 && stack.is(Items.SUGAR_CANE);
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return getTypeMoC() == 3 && stack.is(Items.SUGAR_CANE);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide;
        final ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && (stack.is(MoCItems.sugarlump.get()) || stack.is(Items.SUGAR_CANE))) {
            stack.shrink(1);
            if (!client) {
                MoCTools.tameWithName(player, this);
            }
            this.setHealth(getMaxHealth());
            eatingAnimal();
            if (!client && !getIsAdult() && getEdad() < 100) {
                setEdad(getEdad() + 1);
            }
            return InteractionResult.sidedSuccess(client);
        }
        result = whipOrRide(player, stack);
        return result != null ? result : super.mobInteract(player, hand);
    }

    // los panda y sus cachorros se sientan de vez en cuando
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && !getIsTamed() && this.random.nextInt(300) == 0) {
            setBearState(2);
        }
    }

    @Override
    public String getOffspringClazz(IMoCTameable mate) {
        return "pandabear";
    }

    @Override
    public int getOffspringTypeInt(IMoCTameable mate) {
        return 1;
    }

    @Override
    public boolean compatibleMate(Entity mate) {
        return mate instanceof MoCEntityPandaBear;
    }
}
