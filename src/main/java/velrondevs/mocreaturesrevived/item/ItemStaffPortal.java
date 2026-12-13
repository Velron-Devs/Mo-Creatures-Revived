package velrondevs.mocreaturesrevived.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCDataComponents;
import velrondevs.mocreaturesrevived.world.MoCDirectTeleporter;

import java.util.Set;

/** Bastón de ida y vuelta a la Wyvern Lair. */
public class ItemStaffPortal extends MoCItem {

    public ItemStaffPortal(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();

        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        boolean hasMending = stack.getEnchantmentLevel(enchantments.getOrThrow(Enchantments.MENDING)) > 0;
        boolean hasUnbreaking = stack.getEnchantmentLevel(enchantments.getOrThrow(Enchantments.UNBREAKING)) > 0;
        if (hasMending || hasUnbreaking) {
            String names = hasMending && hasUnbreaking ? "mending, unbreaking" : hasMending ? "mending" : "unbreaking";
            player.sendSystemMessage(Component.literal(MoCreaturesRevived.MOC_LOGO).append(
                    Component.translatable("msg.mocreaturesrevived.staff_illegal_enchantment",
                            Component.literal(names).withStyle(ChatFormatting.GREEN)).withStyle(ChatFormatting.RED)));
            player.getInventory().removeItem(stack);
            return InteractionResult.SUCCESS;
        }

        if (player.isPassenger() || player.isVehicle()) {
            return InteractionResult.FAIL;
        }
        MinecraftServer server = player.level().getServer();

        if (!level.dimension().equals(MoCreaturesRevived.WYVERN_LAIR)) {
            ServerLevel lair = server.getLevel(MoCreaturesRevived.WYVERN_LAIR);
            if (lair == null) {
                MoCreaturesRevived.LOGGER.error("No existe la dimensión {}", MoCreaturesRevived.WYVERN_LAIR.identifier());
                return InteractionResult.FAIL;
            }
            stack.set(MoCDataComponents.PORTAL_ORIGIN.get(), GlobalPos.of(level.dimension(), player.blockPosition()));
            stack.hurtAndBreak(1, player, context.getHand());
            BlockPos arrival = MoCDirectTeleporter.arrival(lair);
            player.teleportTo(lair, arrival.getX(), arrival.getY(), arrival.getZ(), Set.of(), 0.0F, 0.0F, true);
            return InteractionResult.SUCCESS;
        }

        // en la Wyvern Lair solo funciona dentro del portal
        if (Math.abs(player.getX()) > 1.5D || Math.abs(player.getZ()) > 2.5D) {
            return InteractionResult.FAIL;
        }
        GlobalPos origin = stack.get(MoCDataComponents.PORTAL_ORIGIN.get());
        ServerLevel target = origin == null ? null : server.getLevel(origin.dimension());
        BlockPos destination = target == null ? null : origin.pos();
        if (destination == null) {
            // bastón sin origen guardado: al punto de aparición del mundo
            LevelData.RespawnData respawn = server.getRespawnData();
            target = server.getLevel(respawn.dimension());
            if (target == null) {
                target = server.overworld();
            }
            destination = findFreeSpot(target, respawn.pos());
            if (destination == null) {
                if (MoCConfig.debug) {
                    MoCreaturesRevived.LOGGER.info("El bastón portal no encontró sitio libre en el punto de aparición");
                }
                return InteractionResult.FAIL;
            }
        }
        stack.hurtAndBreak(1, player, context.getHand());
        player.teleportTo(target, destination.getX(), destination.getY(), destination.getZ(), Set.of(), 0.0F, 0.0F, true);
        return InteractionResult.SUCCESS;
    }

    private static BlockPos findFreeSpot(ServerLevel level, BlockPos spawn) {
        for (int i = 0; i < 60; i++) {
            BlockPos pos = spawn.above(i);
            if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) {
                return pos;
            }
        }
        return null;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }
}
