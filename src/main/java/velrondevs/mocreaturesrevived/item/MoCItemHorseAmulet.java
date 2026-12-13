package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBigCat;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityWyvern;
import velrondevs.mocreaturesrevived.network.MoCMessageHandler;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAppear;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import java.util.UUID;
import java.util.function.Consumer;

/** Amuletos de hueso, fantasma, hada y pegaso (caballos, grandes felinos y wyverns fantasma). */
public class MoCItemHorseAmulet extends MoCItem {

    public MoCItemHorseAmulet(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag data = getData(stack);
        String spawnClass = readSpawnClass(data);
        if (spawnClass.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            try {
                release(serverLevel, player, hand, data, spawnClass);
            } catch (Exception ex) {
                MoCreaturesRevived.LOGGER.error("No se pudo liberar la criatura {} del amuleto", spawnClass, ex);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static String readSpawnClass(CompoundTag data) {
        int oldSpawnClass = data.getIntOr("SpawnClass", 0);
        if (oldSpawnClass > 0) {
            return oldSpawnClass == 100 ? "Wyvern" : "WildHorse";
        }
        return data.getStringOr("SpawnClass", "");
    }

    private void release(ServerLevel level, Player player, InteractionHand hand, CompoundTag data, String spawnClass) {
        double dist = 3D;
        double angle = MoCTools.realAngle(player.getYRot() - 90F) / 57.29578F;
        double newX = player.getX() - (dist * Math.cos(angle));
        double newZ = player.getZ() - (dist * Math.sin(angle));

        int petId = data.getIntOr("PetId", 0);
        int creatureType = data.getIntOr("CreatureType", 0);
        UUID ownerUniqueId = data.read("OwnerUUID", UUIDUtil.CODEC).orElse(null);
        String name = MoCItemPetAmulet.entityName(spawnClass);

        MoCEntityTameableAnimal storedCreature;
        if (name.equals("wyvern")) { // wyvern fantasma
            MoCEntityWyvern wyvern = MoCEntityTypes.WYVERN.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
            wyvern.setIsGhost(true);
            storedCreature = wyvern;
        } else {
            storedCreature = (MoCEntityTameableAnimal) MoCItemPetAmulet.createStored(level, name);
            if (storedCreature instanceof MoCEntityBigCat bigCat) {
                bigCat.setIsGhost(true);
            }
        }

        storedCreature.setPos(newX, player.getY(), newZ);
        storedCreature.setTypeMoC(creatureType);
        storedCreature.setTamed(true);
        storedCreature.setRideable(data.getBooleanOr("Rideable", false));
        storedCreature.setEdad(data.getIntOr("Edad", 0));
        storedCreature.setPetName(data.getStringOr("Name", ""));
        storedCreature.setHealth(data.getFloatOr("Health", 0.0F));
        storedCreature.setAdult(data.getBooleanOr("Adult", false));
        storedCreature.setArmorType(data.getByteOr("Armor", (byte) 0));
        storedCreature.setOwnerPetId(petId);
        storedCreature.setOwnerId(player.getUUID());

        MoCPetMapData mapData = MoCPetMapData.get(level.getServer());
        if (ownerUniqueId == null || !ownerUniqueId.equals(player.getUUID())) {
            MoCPetData oldOwner = ownerUniqueId == null ? null : mapData.getPetData(ownerUniqueId);
            MoCPetData newOwner = mapData.getPetData(player.getUUID());
            int maxCount = MoCTools.isThisPlayerAnOP(player) ? MoCConfig.maxOPTamed : MoCConfig.maxTamed;
            if (newOwner == null) {
                if (maxCount > 0 || !MoCConfig.enableOwnership) {
                    mapData.updateOwnerPet(storedCreature);
                }
            } else if (newOwner.getTamedList().size() < maxCount || !MoCConfig.enableOwnership) {
                mapData.updateOwnerPet(storedCreature);
            }
            // quita la entrada del dueño anterior
            if (oldOwner != null) {
                ListTag list = oldOwner.getTamedList();
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (list.getCompoundOrEmpty(i).getIntOr("PetId", 0) == petId) {
                        list.remove(i);
                        mapData.setDirty();
                    }
                }
            }
        }

        if (level.addFreshEntity(storedCreature)) {
            MoCMessageHandler.sendToAllAround(new MoCMessageAppear(storedCreature.getId()), level,
                    player.getX(), player.getY(), player.getZ(), 64);
            MoCTools.playCustomSound(storedCreature, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());
            // devuelve el amuleto vacío que corresponde
            if (storedCreature instanceof MoCEntityBigCat || storedCreature instanceof MoCEntityWyvern
                    || creatureType == 21 || creatureType == 22) {
                player.setItemInHand(hand, new ItemStack(MoCItems.amuletghost.get()));
            } else if (creatureType == 26 || creatureType == 27 || creatureType == 28) {
                player.setItemInHand(hand, new ItemStack(MoCItems.amuletbone.get()));
            } else if (creatureType > 47 && creatureType < 60) {
                player.setItemInHand(hand, new ItemStack(MoCItems.amuletfairy.get()));
            } else if (creatureType == 39 || creatureType == 40) {
                player.setItemInHand(hand, new ItemStack(MoCItems.amuletpegasus.get()));
            }
            MoCPetData petData = mapData.getPetData(storedCreature.getOwnerId());
            if (petData != null) {
                petData.setInAmulet(storedCreature.getOwnerPetId(), false);
                mapData.setDirty();
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        MoCItemPetAmulet.addPetTooltip(tooltip, getData(stack), readSpawnClass(getData(stack)));
    }
}
