package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StandingSignBlock;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBigCat;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityElephant;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKitty;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityOstrich;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPetScorpion;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityWyvern;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCItemWhip extends MoCItem {

    public MoCItemWhip(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || context.getClickedFace() == Direction.DOWN || !level.isEmptyBlock(pos.above())
                || level.isEmptyBlock(pos) || level.getBlockState(pos).getBlock() instanceof StandingSignBlock) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        whipFX(level, pos);
        level.playSound(player, pos, MoCSounds.ENTITY_GENERIC_WHIP.get(), SoundSource.PLAYERS, 0.5F,
                0.4F / ((level.random.nextFloat() * 0.4F) + 0.8F));
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));

        for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(12.0D))) {
            if (entity instanceof MoCEntityAnimal animal && MoCConfig.enableOwnership && animal.getOwnerId() != null
                    && !player.getUUID().equals(animal.getOwnerId()) && !MoCTools.isThisPlayerAnOP(player)) {
                continue;
            }

            if (entity instanceof MoCEntityBigCat bigCat) {
                if (bigCat.getIsTamed()) {
                    bigCat.setSitting(!bigCat.getIsSitting());
                } else if (level.getDifficulty() != Difficulty.PEACEFUL && bigCat.getIsAdult()) {
                    bigCat.setTarget(player);
                }
            }
            if (entity instanceof MoCEntityHorse horse && horse.getIsTamed()) {
                if (horse.getVehicle() == null) {
                    horse.setSitting(!horse.getIsSitting());
                } else if (horse.isNightmare()) {
                    horse.setNightmareInt(100);
                } else if (horse.sprintCounter == 0) {
                    horse.sprintCounter = 1;
                }
            }
            if (entity instanceof MoCEntityKitty kitty && kitty.getKittyState() > 2 && kitty.whipeable()) {
                kitty.setSitting(!kitty.getIsSitting());
            }
            if (entity instanceof MoCEntityWyvern wyvern && wyvern.getIsTamed() && wyvern.getVehicle() == null
                    && !wyvern.isOnAir()) {
                wyvern.setSitting(!wyvern.getIsSitting());
            }
            if (entity instanceof MoCEntityPetScorpion scorpion && scorpion.getIsTamed() && scorpion.getVehicle() == null) {
                scorpion.setSitting(!scorpion.getIsSitting());
            }
            if (entity instanceof MoCEntityOstrich ostrich) {
                // hace correr al avestruz montado
                if (ostrich.isVehicle() && ostrich.sprintCounter == 0) {
                    ostrich.sprintCounter = 1;
                }
                // esconde o no a los avestruces domados
                if (ostrich.getIsTamed() && ostrich.getVehicle() == null) {
                    ostrich.setHiding(!ostrich.getHiding());
                }
            }
            // hace embestir a los elefantes
            if (entity instanceof MoCEntityElephant elephant && elephant.isVehicle() && elephant.sprintCounter == 0) {
                elephant.sprintCounter = 1;
            }
            if (entity instanceof MoCEntityBear bear && bear.getIsTamed()) {
                bear.setBearState(bear.getBearState() == 0 ? 2 : 0);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void whipFX(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            return;
        }
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 1.0D;
        double z = pos.getZ() + 0.5D;
        double height = 0.22D;
        double radius = 0.27D;
        double[][] points = {
                {x - radius, y + height, z}, {x + radius, y + height, z},
                {x, y + height, z - radius}, {x, y + height, z + radius}, {x, y, z}};
        for (double[] point : points) {
            level.addParticle(ParticleTypes.SMOKE, point[0], point[1], point[2], 0.0D, 0.0D, 0.0D);
            level.addParticle(ParticleTypes.FLAME, point[0], point[1], point[2], 0.0D, 0.0D, 0.0D);
        }
    }
}
