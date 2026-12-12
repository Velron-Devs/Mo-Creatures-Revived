package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;

public class MoCItemHorseSaddle extends MoCItem {

    public MoCItemHorseSaddle(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof MoCEntityHorse horse && !horse.getIsRideable() && horse.getIsAdult()) {
            horse.setRideable(true);
            stack.shrink(1);
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }
}
