package velrondevs.mocreaturesrevived.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** {@code /moc tamed}, {@code /moctp} y {@code /mocpets}. */
public final class MoCPetCommands {

    private static final int PAGE_SIZE = 10;

    private MoCPetCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("moctp")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("petid", IntegerArgumentType.integer(0))
                        .executes(context -> teleportPet(context.getSource(),
                                context.getSource().getPlayerOrException(),
                                IntegerArgumentType.getInteger(context, "petid")))));
        dispatcher.register(Commands.literal("mocpets")
                .requires(source -> source.hasPermission(2))
                .executes(context -> myPets(context.getSource(), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                        .executes(context -> myPets(context.getSource(),
                                IntegerArgumentType.getInteger(context, "page")))));
    }

    static LiteralArgumentBuilder<CommandSourceStack> tamed(String name) {
        return Commands.literal(name)
                .executes(context -> allTamed(context.getSource(), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                        .executes(context -> allTamed(context.getSource(),
                                IntegerArgumentType.getInteger(context, "page"))))
                .then(Commands.argument("playername", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                context.getSource().getOnlinePlayerNames(), builder))
                        .executes(context -> playerTamed(context.getSource(),
                                StringArgumentType.getString(context, "playername"), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(context -> playerTamed(context.getSource(),
                                        StringArgumentType.getString(context, "playername"),
                                        IntegerArgumentType.getInteger(context, "page")))));
    }

    // ---- listados

    /** Resultado de buscar mascotas cargadas y guardadas. */
    private static final class Listing {
        final List<Component> lines = new ArrayList<>();
        final Set<String> found = new HashSet<>();
        int loaded;
        int unloaded;
    }

    private static int allTamed(CommandSourceStack source, int page) {
        MinecraftServer server = source.getServer();
        Listing listing = new Listing();
        addLoaded(server, listing, null);
        for (Map.Entry<UUID, MoCPetData> entry : MoCPetMapData.get(server).getPetMap().entrySet()) {
            addUnloaded(server, listing, entry.getKey(), entry.getValue());
        }
        sendPage(source, listing, page, "command.mocreaturesrevived.tamed_title");
        sendCount(source, listing, listing.loaded + listing.unloaded);
        return listing.loaded + listing.unloaded;
    }

    private static int playerTamed(CommandSourceStack source, String name, int page) {
        MinecraftServer server = source.getServer();
        GameProfile profile = server.getProfileCache() == null ? null : server.getProfileCache().get(name).orElse(null);
        if (profile == null) {
            return MoCCommands.playerNotFound(source, name);
        }
        Listing listing = new Listing();
        addLoaded(server, listing, profile.getId());
        MoCPetData data = MoCPetMapData.get(server).getPetData(profile.getId());
        if (data != null) {
            addUnloaded(server, listing, profile.getId(), data);
        }
        if (listing.lines.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.no_tamed",
                    MoCCommands.green(name)), false);
            return 0;
        }
        sendPage(source, listing, page, "command.mocreaturesrevived.tamed_title");
        sendCount(source, listing, data == null ? listing.loaded : data.getTamedList().size());
        return listing.loaded + listing.unloaded;
    }

    private static int myPets(CommandSourceStack source, int page) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        MinecraftServer server = source.getServer();
        Listing listing = new Listing();
        addLoaded(server, listing, player.getUUID());
        MoCPetData data = MoCPetMapData.get(server).getPetData(player.getUUID());
        if (data != null) {
            addUnloaded(server, listing, player.getUUID(), data);
        }
        if (!listing.lines.isEmpty()) {
            sendPage(source, listing, page, "command.mocreaturesrevived.pets_title");
        }
        sendCount(source, listing, listing.loaded + listing.unloaded);
        return listing.loaded + listing.unloaded;
    }

    /** Criaturas cargadas; con {@code owner} null, todas las que tengan ficha de mascota. */
    private static void addLoaded(MinecraftServer server, Listing listing, UUID owner) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof IMoCTameable pet)) {
                    continue;
                }
                boolean matches = owner == null ? pet.getOwnerPetId() != -1 : owner.equals(pet.getOwnerId());
                if (!matches) {
                    continue;
                }
                listing.loaded++;
                listing.found.add(pet.getOwnerId() + ":" + pet.getOwnerPetId());
                listing.lines.add(Component.translatable("command.mocreaturesrevived.pet",
                        MoCCommands.green(entity.getType().getDescription().getString()),
                        MoCCommands.green(pet.getPetName()),
                        MoCCommands.green(ownerName(server, pet.getOwnerId())),
                        MoCCommands.green(String.valueOf(pet.getOwnerPetId())),
                        MoCCommands.green(level.dimension().location().toString()),
                        position(entity.getX(), entity.getY(), entity.getZ())));
            }
        }
    }

    private static void addUnloaded(MinecraftServer server, Listing listing, UUID owner, MoCPetData data) {
        ListTag list = data.getTamedList();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag nbt = list.getCompound(i);
            if (!nbt.contains("PetId") || listing.found.contains(owner + ":" + nbt.getInt("PetId"))) {
                continue;
            }
            listing.unloaded++;
            Component type = MoCCommands.green(typeName(nbt));
            Component name = MoCCommands.green(nbt.getString("Name"));
            Component ownerName = MoCCommands.green(ownerName(server, owner));
            Component petId = MoCCommands.green(String.valueOf(nbt.getInt("PetId")));
            if (nbt.getBoolean("InAmulet")) {
                listing.lines.add(Component.translatable("command.mocreaturesrevived.pet_amulet",
                        Component.translatable("command.mocreaturesrevived.amulet").withStyle(ChatFormatting.DARK_PURPLE),
                        type, name, ownerName, petId));
            } else {
                ListTag pos = nbt.getList("Pos", Tag.TAG_DOUBLE);
                listing.lines.add(Component.translatable("command.mocreaturesrevived.pet_unloaded",
                        type, name, ownerName, petId, MoCCommands.green(nbt.getString("Dimension")),
                        position(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2))));
            }
        }
    }

    private static String typeName(CompoundTag nbt) {
        ResourceLocation id = ResourceLocation.tryParse(nbt.getString("EntityId"));
        if (id == null || id.getPath().isEmpty()) {
            return "?";
        }
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id)
                .map(EntityType::getDescription)
                .map(Component::getString)
                .orElse("?");
    }

    private static String ownerName(MinecraftServer server, UUID owner) {
        if (owner == null) {
            return "-";
        }
        if (server.getProfileCache() == null) {
            return owner.toString();
        }
        return server.getProfileCache().get(owner).map(GameProfile::getName).orElse(owner.toString());
    }

    private static Component position(double x, double y, double z) {
        return Component.literal(Math.round(x) + ", " + Math.round(y) + ", " + Math.round(z))
                .withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    private static void sendPage(CommandSourceStack source, Listing listing, int page, String titleKey) {
        int pages = Math.max(1, (listing.lines.size() - 1) / PAGE_SIZE + 1);
        int shown = Math.min(page, pages);
        source.sendSuccess(() -> Component.translatable(titleKey, shown, pages).withStyle(ChatFormatting.DARK_GREEN), false);
        for (int i = (shown - 1) * PAGE_SIZE; i < Math.min(shown * PAGE_SIZE, listing.lines.size()); i++) {
            Component line = listing.lines.get(i);
            source.sendSuccess(() -> line, false);
        }
    }

    private static void sendCount(CommandSourceStack source, Listing listing, int total) {
        source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.count",
                Component.literal(String.valueOf(listing.loaded)).withStyle(ChatFormatting.AQUA),
                Component.literal(String.valueOf(listing.unloaded)).withStyle(ChatFormatting.AQUA),
                Component.literal(String.valueOf(total)).withStyle(ChatFormatting.AQUA)), false);
    }

    // ---- teletransporte

    /** Lleva junto a {@code player} su mascota con ese ID, si está cargada. */
    static int teleportPet(CommandSourceStack source, ServerPlayer player, int petId) {
        MinecraftServer server = source.getServer();
        MoCPetData data = MoCPetMapData.get(server).getPetData(player.getUUID());
        CompoundTag nbt = data == null ? null : data.getPetData(petId);
        if (nbt == null) {
            source.sendFailure(Component.translatable("command.mocreaturesrevived.pet_not_found"));
            return 0;
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof IMoCTameable pet && pet.getOwnerPetId() == petId
                        && player.getUUID().equals(pet.getOwnerId()) && !pet.getPetName().isEmpty()) {
                    String name = pet.getPetName();
                    entity.stopRiding();
                    entity.teleportTo(player.serverLevel(), player.getX(), player.getY(), player.getZ(), Set.of(),
                            entity.getYRot(), entity.getXRot());
                    source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.tp_done",
                            MoCCommands.green(name), position(player.getX(), player.getY(), player.getZ()),
                            player.level().dimension().location().toString()), true);
                    return 1;
                }
            }
        }
        ListTag pos = nbt.getList("Pos", Tag.TAG_DOUBLE);
        source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.tp_unloaded",
                MoCCommands.green(typeName(nbt)),
                Component.literal(nbt.getString("Name")).withStyle(ChatFormatting.AQUA),
                position(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)),
                Component.literal(String.valueOf(petId)).withStyle(ChatFormatting.BLUE)), false);
        source.sendFailure(Component.translatable("command.mocreaturesrevived.tp_failed", petId,
                player.getGameProfile().getName()));
        return 0;
    }
}
