package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCParticles;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class ItemStaffTeleport extends MoCItem {

    public ItemStaffTeleport(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger() || player.isVehicle()) {
            return InteractionResultHolder.pass(stack);
        }

        double yaw = MoCTools.realAngle(player.getYRot() - 90F) / 57.29578F;
        double pitch = (player.getXRot() - 90F) / 57.29578F;
        double eyeY = player.getEyeY();
        for (int x = 4; x < 128; x++) {
            BlockPos pos = BlockPos.containing(
                    player.getX() + Math.cos(yaw) * (Math.sin(pitch) * x),
                    eyeY - Math.cos(pitch) * x,
                    player.getZ() + Math.sin(yaw) * (Math.sin(pitch) * x));
            if (!level.getBlockState(pos).isAir()) {
                double newX = player.getX() + Math.cos(yaw) * (Math.sin(pitch) * (x - 1));
                double newY = eyeY - Math.cos(pitch) * (x - 1);
                double newZ = player.getZ() + Math.sin(yaw) * (Math.sin(pitch) * (x - 1));
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.teleport(newX, newY, newZ, player.getYRot(), player.getXRot());
                    MoCTools.playCustomSound(player, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());
                } else {
                    teleportFX(player);
                }
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                break;
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void teleportFX(Player player) {
        Level level = player.level();
        ColorParticleOption particle =
                ColorParticleOption.create(MoCParticles.MATERIALIZE.get(), 189F / 256F, 110F / 256F, 229F / 256F);
        for (int i = 0; i < MoCConfig.particleFX * 50; ++i) {
            double x = player.getX() + level.random.nextFloat();
            double y = 0.7D + player.getY() + level.random.nextFloat();
            double z = player.getZ() + level.random.nextFloat();
            int sign = level.random.nextInt(2) * 2 - 1;
            double speedY = (level.random.nextFloat() - 0.5D) * 0.5D;
            double speedX = level.random.nextFloat() * 2.0F * sign;
            double speedZ = level.random.nextFloat() * 2.0F * sign;
            level.addParticle(particle, x, y, z, speedX, speedY, speedZ);
        }
    }
}
