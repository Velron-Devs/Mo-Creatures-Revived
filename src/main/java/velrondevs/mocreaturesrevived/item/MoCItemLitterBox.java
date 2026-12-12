package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

public class MoCItemLitterBox extends MoCItem {

    public MoCItemLitterBox(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            stack.shrink(1);
            MoCEntityLitterBox litterBox = MoCEntityTypes.LITTERBOX.get().create(level);
            litterBox.setPos(player.getX(), player.getY(), player.getZ());
            level.addFreshEntity(litterBox);
            litterBox.setDeltaMovement(litterBox.getDeltaMovement().add(
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F,
                    level.random.nextFloat() * 0.05F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
