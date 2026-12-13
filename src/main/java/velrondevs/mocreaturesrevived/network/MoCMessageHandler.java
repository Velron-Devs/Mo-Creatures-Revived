package velrondevs.mocreaturesrevived.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAppear;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAttachedEntity;
import velrondevs.mocreaturesrevived.network.message.MoCMessageEntityDive;
import velrondevs.mocreaturesrevived.network.message.MoCMessageEntityJump;
import velrondevs.mocreaturesrevived.network.message.MoCMessageExplode;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHealth;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHeart;
import velrondevs.mocreaturesrevived.network.message.MoCMessageInstaSpawn;
import velrondevs.mocreaturesrevived.network.message.MoCMessageNameGUI;
import velrondevs.mocreaturesrevived.network.message.MoCMessageShuffle;
import velrondevs.mocreaturesrevived.network.message.MoCMessageTwoBytes;
import velrondevs.mocreaturesrevived.network.message.MoCMessageUpdatePetName;
import velrondevs.mocreaturesrevived.network.message.MoCMessageVanish;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

/** Registro de los paquetes y envíos que usa el mod. */
public final class MoCMessageHandler {

    private MoCMessageHandler() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        // servidor -> cliente. Las lambdas evitan cargar clases de cliente en un servidor dedicado.
        registrar.playToClient(MoCMessageAnimation.TYPE, MoCMessageAnimation.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.animation(message, context));
        registrar.playToClient(MoCMessageAppear.TYPE, MoCMessageAppear.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.appear(message, context));
        registrar.playToClient(MoCMessageAttachedEntity.TYPE, MoCMessageAttachedEntity.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.attachedEntity(message, context));
        registrar.playToClient(MoCMessageExplode.TYPE, MoCMessageExplode.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.explode(message, context));
        registrar.playToClient(MoCMessageHealth.TYPE, MoCMessageHealth.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.health(message, context));
        registrar.playToClient(MoCMessageHeart.TYPE, MoCMessageHeart.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.heart(message, context));
        registrar.playToClient(MoCMessageNameGUI.TYPE, MoCMessageNameGUI.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.nameGui(message, context));
        registrar.playToClient(MoCMessageShuffle.TYPE, MoCMessageShuffle.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.shuffle(message, context));
        registrar.playToClient(MoCMessageTwoBytes.TYPE, MoCMessageTwoBytes.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.twoBytes(message, context));
        registrar.playToClient(MoCMessageVanish.TYPE, MoCMessageVanish.STREAM_CODEC,
                (message, context) -> MoCClientPayloadHandler.vanish(message, context));

        // cliente -> servidor
        registrar.playToServer(MoCMessageEntityDive.TYPE, MoCMessageEntityDive.STREAM_CODEC, MoCMessageHandler::entityDive);
        registrar.playToServer(MoCMessageEntityJump.TYPE, MoCMessageEntityJump.STREAM_CODEC, MoCMessageHandler::entityJump);
        registrar.playToServer(MoCMessageInstaSpawn.TYPE, MoCMessageInstaSpawn.STREAM_CODEC, MoCMessageHandler::instaSpawn);
        registrar.playToServer(MoCMessageUpdatePetName.TYPE, MoCMessageUpdatePetName.STREAM_CODEC, MoCMessageHandler::updatePetName);
    }

    // ---- envíos

    public static void sendTo(CustomPacketPayload message, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, message);
    }

    /** Equivale a sendToAllAround con un TargetPoint en la dimensión dada. */
    public static void sendToAllAround(CustomPacketPayload message, ServerLevel level, double x, double y, double z, double range) {
        PacketDistributor.sendToPlayersNear(level, null, x, y, z, range, message);
    }

    /** A los jugadores a 64 bloques de la entidad (no hace nada en el cliente). */
    public static void sendToAllAround(Entity entity, CustomPacketPayload message) {
        if (entity.level() instanceof ServerLevel level) {
            sendToAllAround(message, level, entity.getX(), entity.getY(), entity.getZ(), 64D);
        }
    }

    // ---- recepción en el servidor

    private static void entityJump(MoCMessageEntityJump message, IPayloadContext context) {
        if (context.player().getVehicle() instanceof IMoCEntity mount) {
            mount.makeEntityJump();
        }
    }

    private static void entityDive(MoCMessageEntityDive message, IPayloadContext context) {
        if (context.player().getVehicle() instanceof IMoCEntity mount) {
            mount.makeEntityDive();
        }
    }

    private static void instaSpawn(MoCMessageInstaSpawn message, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        // en un mundo propio siempre se permite; en un servidor, con allowInstaSpawn o siendo operador
        boolean allowed = MoCConfig.allowInstaSpawn || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
                || player.level().getServer().isSingleplayerOwner(player.nameAndId());
        if (!allowed) {
            if (MoCConfig.debug) {
                MoCreaturesRevived.LOGGER.info("{} intentó usar el insta-spawner sin permiso", player.getName().getString());
            }
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.byId(message.entityId());
        if (MoCEntityTypes.ENTITY_TYPES.getEntries().stream().noneMatch(holder -> holder.get() == type)) {
            return;
        }
        ServerLevel level = player.level();
        int count = Math.min(Math.max(message.numberToSpawn(), 0), 10);
        for (int i = 0; i < count; i++) {
            Entity entity = type.create(level, EntitySpawnReason.COMMAND);
            if (entity == null) {
                continue;
            }
            entity.snapTo(player.getX() - 1, player.getY(), player.getZ() - 1, player.getYRot(), player.getXRot());
            if (entity instanceof Mob mob) {
                EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()),
                        EntitySpawnReason.COMMAND, null);
            }
            level.addFreshEntity(entity);
        }
    }

    private static void updatePetName(MoCMessageUpdatePetName message, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        Entity entity = player.level().getEntity(message.entityId());
        if (!(entity instanceof IMoCTameable pet)) {
            return;
        }
        // solo el dueño (o un operador) puede renombrar y solo de cerca
        if (MoCConfig.enableOwnership && pet.getOwnerId() != null && !pet.getOwnerId().equals(player.getUUID())
                && !player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            return;
        }
        if (player.distanceToSqr(entity) > 64D * 64D) {
            return;
        }
        String name = StringUtil.filterText(message.name());
        if (name.length() > 64) {
            name = name.substring(0, 64);
        }
        pet.setPetName(name);
        MoCPetMapData mapData = MoCPetMapData.get(player.level().getServer());
        MoCPetData petData = mapData.getPetData(pet.getOwnerId());
        if (petData != null && pet.getOwnerPetId() != -1) {
            ListTag list = petData.getTamedList();
            for (int i = 0; i < list.size(); i++) {
                CompoundTag nbt = list.getCompoundOrEmpty(i);
                if (nbt.getIntOr("PetId", 0) == pet.getOwnerPetId()) {
                    nbt.putString("Name", name);
                    mapData.setDirty();
                }
            }
        }
    }
}
