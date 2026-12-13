package velrondevs.mocreaturesrevived.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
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
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBigCat;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKitty;
import velrondevs.mocreaturesrevived.network.MoCMessageHandler;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAppear;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;

/** Red de pesca (fishnet) y amuleto de mascota: guardan una criatura domada y la sueltan. */
public class MoCItemPetAmulet extends MoCItem {

    private final int amuletType;

    public MoCItemPetAmulet(Item.Properties properties) {
        this(0, properties);
    }

    /**
     * @param amuletType 0 = red, 1 = amuleto de mascota
     */
    public MoCItemPetAmulet(int amuletType, Item.Properties properties) {
        super(properties);
        this.amuletType = amuletType;
    }

    /** Id (sin namespace) de la entidad guardada, aceptando los nombres antiguos. */
    static String entityName(String spawnClass) {
        String name = spawnClass.substring(spawnClass.indexOf(':') + 1).toLowerCase(Locale.ROOT);
        if (name.equals("mochorse")) {
            return "wildhorse";
        }
        if (name.equals("polarbear")) {
            return "wildpolarbear";
        }
        return name;
    }

    static Entity createStored(Level level, String name) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(MoCreaturesRevived.id(name))
                .map(type -> (Entity) type.create(level, EntitySpawnReason.SPAWN_ITEM_USE))
                .orElse(null);
    }

    static void addPetTooltip(Consumer<Component> tooltip, CompoundTag data, String spawnClass) {
        if (!spawnClass.isEmpty()) {
            tooltip.accept(Component.translatable("entity." + MoCreaturesRevived.MOD_ID + "." + entityName(spawnClass))
                    .withStyle(ChatFormatting.AQUA));
        }
        String name = data.getStringOr("Name", "");
        if (!name.isEmpty()) {
            tooltip.accept(Component.literal(name).withStyle(ChatFormatting.BLUE));
        }
        String ownerName = data.getStringOr("OwnerName", "");
        if (!ownerName.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.mocreaturesrevived.owned_by", ownerName)
                    .withStyle(ChatFormatting.DARK_BLUE));
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag data = getData(stack);
        if (level instanceof ServerLevel serverLevel && !data.getStringOr("SpawnClass", "").isEmpty()) {
            try {
                release(serverLevel, player, hand, data);
            } catch (Exception ex) {
                if (MoCConfig.debug) {
                    MoCreaturesRevived.LOGGER.warn("Error al soltar una criatura de la red o el amuleto", ex);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    private void release(ServerLevel level, Player player, InteractionHand hand, CompoundTag data) {
        double dist = 1D;
        double angle = MoCTools.realAngle(player.getYRot() - 90F) / 57.29578F;
        double newX = player.getX() - (dist * Math.cos(angle));
        double newZ = player.getZ() - (dist * Math.sin(angle));

        int petId = data.getIntOr("PetId", 0);
        int creatureType = data.getIntOr("CreatureType", 0);
        String petName = data.getStringOr("Name", "");
        UUID ownerUniqueId = data.read("OwnerUUID", UUIDUtil.CODEC).orElse(null);

        String name = entityName(data.getStringOr("SpawnClass", ""));
        if (name.equals("ray")) {
            name = creatureType == 1 ? "mantaray" : creatureType == 2 ? "stingray" : name;
        }
        if (!(createStored(level, name) instanceof IMoCTameable storedCreature)) {
            return;
        }
        LivingEntity living = (LivingEntity) storedCreature;
        living.setPos(newX, player.getY(), newZ);
        storedCreature.setTypeMoC(creatureType);
        storedCreature.setTamed(true);
        storedCreature.setPetName(petName);
        storedCreature.setOwnerPetId(petId);
        storedCreature.setOwnerId(player.getUUID());
        living.setHealth(data.getFloatOr("Health", 0.0F));
        storedCreature.setEdad(data.getIntOr("Edad", 0));
        storedCreature.setAdult(data.getBooleanOr("Adult", false));
        if (storedCreature instanceof MoCEntityBigCat bigCat) {
            bigCat.setHasAmulet(true);
        }
        if (storedCreature instanceof MoCEntityKitty kitty) {
            kitty.setKittyState(3); // permite ver el nombre
        }

        MoCPetMapData mapData = MoCPetMapData.get(level.getServer());
        int maxCount = MoCTools.isThisPlayerAnOP(player) ? MoCConfig.maxOPTamed : MoCConfig.maxTamed;
        if (ownerUniqueId == null) {
            MoCPetData newOwner = mapData.getPetData(player.getUUID());
            if (newOwner == null) {
                if (maxCount > 0 || !MoCConfig.enableOwnership) {
                    mapData.updateOwnerPet(storedCreature);
                }
            } else if (newOwner.getTamedList().size() < maxCount || !MoCConfig.enableOwnership) {
                mapData.updateOwnerPet(storedCreature);
            }
        } else if (!ownerUniqueId.equals(player.getUUID())) {
            MoCPetData oldOwner = mapData.getPetData(ownerUniqueId);
            MoCPetData newOwner = mapData.getPetData(player.getUUID());
            if ((newOwner != null && newOwner.getTamedList().size() < maxCount) || (newOwner == null && maxCount > 0)
                    || !MoCConfig.enableOwnership) {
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

        if (level.addFreshEntity(living)) {
            MoCMessageHandler.sendToAllAround(new MoCMessageAppear(living.getId()), level,
                    player.getX(), player.getY(), player.getZ(), 64);
            if (petName.isEmpty()) {
                MoCTools.tameWithName(player, storedCreature);
            }
            player.setItemInHand(hand,
                    new ItemStack(this.amuletType == 1 ? MoCItems.petamulet.get() : MoCItems.fishnet.get()));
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
        CompoundTag data = getData(stack);
        addPetTooltip(tooltip, data, data.getStringOr("SpawnClass", ""));
    }
}
