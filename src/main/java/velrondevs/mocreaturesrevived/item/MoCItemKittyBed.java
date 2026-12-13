package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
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
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            MoCEntityKittyBed bed = MoCEntityTypes.KITTY_BED.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            bed.setSheetColor(this.sheetType);
            bed.setPos(player.getX(), player.getY(), player.getZ());
            level.addFreshEntity(bed);
            bed.setDeltaMovement(bed.getDeltaMovement().add(
                    (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.3F,
                    level.getRandom().nextFloat() * 0.05F,
                    (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.3F));
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
