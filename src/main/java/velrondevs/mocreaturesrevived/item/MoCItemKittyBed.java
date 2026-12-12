package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

public class MoCItemKittyBed extends MoCItem {

    private final int sheetType;

    public MoCItemKittyBed(int sheetType, Item.Properties properties) {
        super(properties);
        this.sheetType = sheetType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            MoCEntityKittyBed bed = MoCEntityTypes.KITTY_BED.get().create(level);
            bed.setSheetColor(this.sheetType);
            bed.setPos(player.getX(), player.getY(), player.getZ());
            level.addFreshEntity(bed);
            bed.setDeltaMovement(bed.getDeltaMovement().add(
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F,
                    level.random.nextFloat() * 0.05F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F));
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
