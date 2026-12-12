package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.util.MoCTools;

/** Coloca a distancia el primer bloque que haya en la barra de acceso rápido. */
public class ItemBuilderHammer extends MoCItem {

    public ItemBuilderHammer(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        for (int x = 3; x < 128; x++) {
            if (!level.getBlockState(posAlongView(player, x)).isAir()) {
                BlockPos pos = posAlongView(player, x - 1);
                if (!level.isEmptyBlock(pos)) {
                    return InteractionResultHolder.fail(stack);
                }
                Block block = takeBlockFromBelt(player);
                if (block != null && !level.isClientSide) {
                    BlockState state = block.defaultBlockState();
                    level.setBlock(pos, state, 3);
                    SoundType sound = state.getSoundType(level, pos, player);
                    level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                            (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
                }
                break;
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static BlockPos posAlongView(Player player, int distance) {
        double yaw = MoCTools.realAngle(player.getYRot() - 90F) / 57.29578F;
        double pitch = (player.getXRot() - 90F) / 57.29578F;
        double y = player.getEyeY() - Math.cos(pitch) * distance;
        double x = player.getX() + Math.cos(yaw) * (Math.sin(pitch) * distance);
        double z = player.getZ() + Math.sin(yaw) * (Math.sin(pitch) * distance);
        return BlockPos.containing(x, y, z);
    }

    private static Block takeBlockFromBelt(Player player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack slotStack = player.getInventory().getItem(slot);
            if (slotStack.getItem() instanceof BlockItem blockItem) {
                if (!player.getAbilities().instabuild) {
                    slotStack.shrink(1);
                }
                return blockItem.getBlock();
            }
        }
        return null;
    }
}
