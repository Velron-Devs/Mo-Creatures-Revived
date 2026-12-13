package velrondevs.custommobspawner.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.custommobspawner.MoCSpawnDefaults;
import velrondevs.custommobspawner.MoCSpawnSettings;
import velrondevs.custommobspawner.biomes.MoCBiomeGroups;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.entity.SpawnOverride;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.custommobspawner.utils.CMSUtils;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Comando {@code /customspawner} (alias {@code /cms}). Los cambios por entidad y los ajustes se
 * guardan para el entorno (dimensión) desde el que se ejecuta.
 */
public final class CommandCMS {

    private static final int PAGE_SIZE = 10;

    private static final List<String> HELP = List.of(
            "/cms addbg <tag|entidad> <grupo>",
            "/cms bg [tag|entidad]",
            "/cms canspawn <tag|entidad> [true|false]",
            "/cms chunkspawning <true|false>",
            "/cms countentities [chunk|all] [página]",
            "/cms debug <true|false>",
            "/cms despawnlightlevel <min> [max]",
            "/cms enforcemaxspawnlimits <true|false>",
            "/cms entityspawnrange <int>",
            "/cms forcedespawns <true|false>",
            "/cms frequency <tag|entidad> [int]",
            "/cms killall <tag|entidad>",
            "/cms killall force",
            "/cms killall tamed <jugador>",
            "/cms killallvillagers <true|false>",
            "/cms killalluselightlevel <true|false>",
            "/cms min <tag|entidad> [int]",
            "/cms max <tag|entidad> [int]",
            "/cms maxchunk <tag|entidad> [int]",
            "/cms removebg <tag|entidad> <grupo>",
            "/cms spawncap <tipo> [int]",
            "/cms spawntickrate <tipo> [int]",
            "/cms tag");

    @FunctionalInterface
    private interface Handler {
        void run(CommandSourceStack source, String[] args);
    }

    private CommandCMS() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("customspawner")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> {
                    help(context.getSource(), new String[0]);
                    return 1;
                });

        add(root, "help", CommandCMS::help, List.of());
        add(root, "addbg", (source, args) -> changeBiomeGroup(source, args, true), entityNames());
        add(root, "removebg", (source, args) -> changeBiomeGroup(source, args, false), entityNames());
        add(root, "bg", CommandCMS::listBiomeGroups, entityNames());
        add(root, "biomegroups", CommandCMS::listBiomeGroups, entityNames());
        add(root, "canspawn", CommandCMS::canSpawn, entityNames());
        add(root, "frequency", (source, args) -> number(source, args, "frequency"), entityNames());
        add(root, "min", (source, args) -> number(source, args, "min"), entityNames());
        add(root, "max", (source, args) -> number(source, args, "max"), entityNames());
        add(root, "maxchunk", (source, args) -> number(source, args, "maxchunk"), entityNames());
        add(root, "countentities", CommandCMS::countEntities, List.of("chunk", "all"));
        add(root, "killall", CommandCMS::killAll, killSuggestions());
        add(root, "spawncap", (source, args) -> typeSetting(source, args, true), typeNames());
        add(root, "spawntickrate", (source, args) -> typeSetting(source, args, false), typeNames());
        add(root, "tag", CommandCMS::tags, List.of());
        add(root, "tags", CommandCMS::tags, List.of());
        add(root, "chunkspawning", toggle("worldGenCreatureSpawning", settings -> settings.worldGenCreatureSpawning), List.of("true", "false"));
        add(root, "debug", toggle("debug", settings -> settings.debug), List.of("true", "false"));
        add(root, "enforcemaxspawnlimits", toggle("enforceMaxSpawnLimits", settings -> settings.enforceMaxSpawnLimits), List.of("true", "false"));
        add(root, "forcedespawns", toggle("forceDespawns", settings -> settings.forceDespawns), List.of("true", "false"));
        add(root, "killallvillagers", toggle("killAllVillagers", settings -> settings.killallVillagers), List.of("true", "false"));
        add(root, "killalluselightlevel", toggle("killallUseLightLevel", settings -> settings.killallUseLightLevel), List.of("true", "false"));
        add(root, "despawnlightlevel", CommandCMS::despawnLight, List.of());
        add(root, "entityspawnrange", CommandCMS::spawnRange, List.of());

        LiteralCommandNode<CommandSourceStack> node = dispatcher.register(root);
        dispatcher.register(Commands.literal("cms")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(node.getCommand())
                .redirect(node));
    }

    private static void add(LiteralArgumentBuilder<CommandSourceStack> root, String name, Handler handler, List<String> suggestions) {
        root.then(Commands.literal(name)
                .executes(context -> run(context, handler, ""))
                .then(Commands.argument("args", StringArgumentType.greedyString())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(suggestions, builder))
                        .executes(context -> run(context, handler, StringArgumentType.getString(context, "args")))));
    }

    private static int run(CommandContext<CommandSourceStack> context, Handler handler, String args) {
        String trimmed = args.trim();
        handler.run(context.getSource(), trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+"));
        return 1;
    }

    private static List<String> entityNames() {
        return MoCSpawnDefaults.entries().stream().map(MoCSpawnDefaults.Entry::name).toList();
    }

    private static List<String> killSuggestions() {
        List<String> list = new ArrayList<>(entityNames());
        list.add("force");
        list.add("tamed");
        return list;
    }

    private static List<String> typeNames() {
        List<String> list = new ArrayList<>();
        for (EntitySpawnType type : EntitySpawnType.values()) {
            if (type != EntitySpawnType.UNDEFINED) {
                list.add(type.getSerializedName());
            }
        }
        return list;
    }

    // ------------------------------------------------------------------ utilidades

    private static void send(CommandSourceStack source, Component message) {
        source.sendSuccess(() -> message, false);
    }

    private static MutableComponent text(String message, ChatFormatting color) {
        return Component.literal(message).withStyle(color);
    }

    private static void error(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal(message));
    }

    private static EnvironmentSettings environment(CommandSourceStack source) {
        return CMSConfiguration.environment(source.getLevel());
    }

    /** Acepta "Nombre", "modid:nombre" o "TAG|Nombre" (MOC = este mod, MC = minecraft). */
    @Nullable
    private static EntityType<?> parseEntity(String name) {
        String namespace = null;
        String path = name;
        int separator = name.indexOf('|');
        if (separator >= 0) {
            String tag = name.substring(0, separator).toLowerCase(Locale.ROOT);
            namespace = tag.equals("moc") ? MoCreaturesRevived.MOD_ID : tag.equals("mc") ? "minecraft" : tag;
            path = name.substring(separator + 1);
        } else if (name.indexOf(':') >= 0) {
            namespace = name.substring(0, name.indexOf(':'));
            path = name.substring(name.indexOf(':') + 1);
        }
        path = path.toLowerCase(Locale.ROOT);
        List<String> namespaces = namespace != null ? List.of(namespace) : List.of(MoCreaturesRevived.MOD_ID, "minecraft");
        for (String candidate : namespaces) {
            Identifier id = Identifier.tryBuild(candidate, path);
            if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                return BuiltInRegistries.ENTITY_TYPE.getValue(id);
            }
        }
        return null;
    }

    private static String describe(EntityType<?> type) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return id.getNamespace().equals(MoCreaturesRevived.MOD_ID) ? "MOC|" + id.getPath() : id.toString();
    }

    @Nullable
    private static EntityType<?> requireEntity(CommandSourceStack source, String[] args) {
        EntityType<?> type = args.length > 0 ? parseEntity(args[0]) : null;
        if (type == null) {
            error(source, "Entidad no válida" + (args.length > 0 ? ": " + args[0] : ""));
        }
        return type;
    }

    private static void change(CommandSourceStack source, EntityType<?> type, SpawnOverride change) {
        CMSConfiguration.setEnvironmentOverride(environment(source), BuiltInRegistries.ENTITY_TYPE.getKey(type), change);
        MoCSpawnSettings.invalidate();
    }

    private static <T> void set(ModConfigSpec.ConfigValue<T> config, T value) {
        config.set(value);
        CMSConfiguration.SPEC.save();
        MoCSpawnSettings.invalidate();
    }

    // ------------------------------------------------------------------ subcomandos

    private static void help(CommandSourceStack source, String[] args) {
        int pages = (HELP.size() - 1) / PAGE_SIZE + 1;
        int page = Math.clamp(args.length > 0 ? parseInt(args[0], 1) : 1, 1, pages);
        send(source, text("--- Ayuda de CustomSpawner, página " + page + " de " + pages + " (/cms help <página>) ---", ChatFormatting.DARK_GREEN));
        for (int i = (page - 1) * PAGE_SIZE; i < Math.min(page * PAGE_SIZE, HELP.size()); i++) {
            send(source, Component.literal(HELP.get(i)));
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void changeBiomeGroup(CommandSourceStack source, String[] args, boolean add) {
        EntityType<?> type = requireEntity(source, args);
        if (type == null) {
            return;
        }
        if (args.length < 2) {
            error(source, "Falta el grupo de biomas");
            return;
        }
        String group = args[1].toLowerCase(Locale.ROOT);
        ExtraCodecs.TagOrElementLocation ref;
        if (MoCBiomeGroups.defaults().containsKey(group)) {
            ref = MoCBiomeGroups.ref(group);
        } else {
            List<ExtraCodecs.TagOrElementLocation> parsed = SpawnOverride.parseBiomes(List.of(group));
            if (parsed.isEmpty() || !group.contains(":")) {
                error(source, "Grupo de biomas no válido. Usa un grupo de /cms bg, un #tag o un bioma.");
                return;
            }
            ref = parsed.getFirst();
        }
        EntityData data = MoCSpawnSettings.get(environment(source).name(), type);
        List<ExtraCodecs.TagOrElementLocation> biomes = new ArrayList<>(data == null ? List.of() : data.biomes());
        if (add == biomes.contains(ref)) {
            error(source, add ? "El grupo ya está en la entidad" : "La entidad no tiene ese grupo");
            return;
        }
        if (add) {
            biomes.add(ref);
        } else {
            biomes.remove(ref);
        }
        SpawnOverride change = new SpawnOverride();
        change.biomes = biomes;
        change(source, type, change);
        send(source, Component.literal(add ? "Añadido el grupo " : "Quitado el grupo ")
                .append(text(group, ChatFormatting.AQUA))
                .append(add ? " a " : " de ")
                .append(text(describe(type), ChatFormatting.GREEN)));
    }

    private static void listBiomeGroups(CommandSourceStack source, String[] args) {
        if (args.length == 0) {
            send(source, Component.literal("Grupos de biomas disponibles:"));
            send(source, text(String.join(", ", MoCBiomeGroups.defaults().keySet()), ChatFormatting.AQUA));
            return;
        }
        EntityType<?> type = requireEntity(source, args);
        if (type == null) {
            return;
        }
        EntityData data = MoCSpawnSettings.get(environment(source).name(), type);
        String groups = data == null ? "" : data.everywhere() ? "todos los biomas de la dimensión"
                : String.join(", ", data.biomes().stream().map(ExtraCodecs.TagOrElementLocation::toString).toList());
        send(source, Component.literal("Biomas de " + describe(type) + ":"));
        send(source, text(groups.isEmpty() ? "-" : groups, ChatFormatting.AQUA));
    }

    private static void canSpawn(CommandSourceStack source, String[] args) {
        EntityType<?> type = requireEntity(source, args);
        if (type == null) {
            return;
        }
        if (args.length < 2) {
            EntityData data = MoCSpawnSettings.get(environment(source).name(), type);
            send(source, Component.literal(describe(type) + " canSpawn: " + (data == null || data.canSpawn())));
            return;
        }
        SpawnOverride change = new SpawnOverride();
        change.canSpawn = Boolean.parseBoolean(args[1]);
        change(source, type, change);
        send(source, Component.literal(describe(type) + " canSpawn = " + change.canSpawn));
    }

    private static void number(CommandSourceStack source, String[] args, String key) {
        EntityType<?> type = requireEntity(source, args);
        if (type == null) {
            return;
        }
        if (args.length < 2) {
            EntityData data = MoCSpawnSettings.get(environment(source).name(), type);
            if (data == null) {
                send(source, Component.literal(describe(type) + " no tiene ajustes propios"));
                return;
            }
            int value = switch (key) {
                case "frequency" -> data.frequency();
                case "min" -> data.minSpawn();
                case "max" -> data.maxSpawn();
                default -> data.maxInChunk();
            };
            send(source, Component.literal(describe(type) + " " + key + ": " + value));
            return;
        }
        int value = parseInt(args[1], -1);
        if (value < 0) {
            error(source, "Introduce un número válido");
            return;
        }
        SpawnOverride change = new SpawnOverride();
        switch (key) {
            case "frequency" -> change.frequency = value;
            case "min" -> change.minSpawn = value;
            case "max" -> change.maxSpawn = value;
            default -> change.maxChunk = value;
        }
        change(source, type, change);
        send(source, Component.literal(describe(type) + " " + key + " = " + value));
    }

    private static void typeSetting(CommandSourceStack source, String[] args, boolean cap) {
        EntitySpawnType type = args.length > 0 ? EntitySpawnType.byName(args[0]) : null;
        EnvironmentSettings.TypeSettings settings = type == null ? null : environment(source).type(type);
        if (settings == null) {
            send(source, Component.literal("Indica un tipo de aparición válido:"));
            send(source, text(String.join(", ", typeNames()), ChatFormatting.GREEN));
            return;
        }
        ModConfigSpec.IntValue config = cap ? settings.spawnCap : settings.spawnTickRate;
        String key = cap ? "spawnCap" : "spawnTickRate";
        if (args.length < 2) {
            send(source, Component.literal(type.getSerializedName() + " " + key + ": " + config.get()));
            return;
        }
        int value = parseInt(args[1], -1);
        if (value < (cap ? 0 : 1) || value > (cap ? 10000 : 72000)) {
            error(source, "Introduce un número válido");
            return;
        }
        set(config, value);
        send(source, Component.literal(type.getSerializedName() + " " + key + " = " + value));
    }

    private static Handler toggle(String name, Function<EnvironmentSettings, ModConfigSpec.BooleanValue> getter) {
        return (source, args) -> {
            ModConfigSpec.BooleanValue config = getter.apply(environment(source));
            if (args.length == 0) {
                send(source, Component.literal(name + ": " + config.get()));
            } else if (args[0].equalsIgnoreCase("true") || args[0].equalsIgnoreCase("false")) {
                set(config, Boolean.parseBoolean(args[0]));
                send(source, Component.literal(name + " = " + args[0].toLowerCase(Locale.ROOT)));
            } else {
                error(source, "Usa true o false");
            }
        };
    }

    private static void despawnLight(CommandSourceStack source, String[] args) {
        EnvironmentSettings settings = environment(source);
        if (args.length > 0) {
            int min = parseInt(args[0], -2);
            int max = args.length > 1 ? parseInt(args[1], -2) : settings.maxDespawnLight();
            if (min < -1 || min > 15 || max < -1 || max > 15) {
                error(source, "La luz va de -1 a 15");
                return;
            }
            set(settings.minDespawnLightLevel, min);
            set(settings.maxDespawnLightLevel, max);
        }
        send(source, Component.literal("Luz de despawn: " + settings.minDespawnLight() + " - " + settings.maxDespawnLight()));
    }

    private static void spawnRange(CommandSourceStack source, String[] args) {
        EnvironmentSettings settings = environment(source);
        int value = args.length > 0 ? parseInt(args[0], -1) : -1;
        if (value < 1 || value > 8) {
            error(source, "Indica un radio de 1 a 8 chunks");
            return;
        }
        for (EntitySpawnType type : EntitySpawnType.values()) {
            EnvironmentSettings.TypeSettings typeSettings = settings.type(type);
            if (typeSettings != null) {
                set(typeSettings.mobSpawnRange, value);
            }
        }
        send(source, Component.literal("mobSpawnRange = " + value));
    }

    private static void tags(CommandSourceStack source, String[] args) {
        Map<String, Integer> namespaces = new TreeMap<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (MoCSpawnSettings.get(environment(source).name(), type) != null) {
                namespaces.merge(BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace(), 1, Integer::sum);
            }
        }
        namespaces.forEach((namespace, count) -> {
            String tag = namespace.equals(MoCreaturesRevived.MOD_ID) ? "MOC" : namespace.equals("minecraft") ? "MC" : namespace;
            send(source, text(namespace, ChatFormatting.GREEN)
                    .append(text(" usa la etiqueta ", ChatFormatting.WHITE))
                    .append(text(tag, ChatFormatting.LIGHT_PURPLE))
                    .append(text(" (" + count + " entidades)", ChatFormatting.WHITE)));
        });
    }

    private static void countEntities(CommandSourceStack source, String[] args) {
        String mode = args.length > 0 && !Character.isDigit(args[0].charAt(0)) ? args[0].toLowerCase(Locale.ROOT) : "";
        int requestedPage = args.length > 0 ? parseInt(args[args.length - 1], 1) : 1;
        ServerLevel level = source.getLevel();
        ChunkPos chunk = ChunkPos.containing(BlockPos.containing(source.getPosition()));
        Map<String, Integer> counts = new HashMap<>();
        int total = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Player || mode.equals("chunk") && !entity.chunkPosition().equals(chunk)) {
                continue;
            }
            // Sin "all" ni "chunk" solo se cuentan las entidades que conoce el spawner.
            if (mode.isEmpty() && MoCSpawnSettings.get(environment(source).name(), entity.getType()) == null) {
                continue;
            }
            counts.merge(describe(entity.getType()), 1, Integer::sum);
            total++;
        }
        String title = mode.equals("chunk") ? "Entidades en el chunk " + chunk.x() + ", " + chunk.z()
                : "Entidades en " + level.dimension().identifier();
        if (counts.isEmpty()) {
            send(source, Component.literal("No hay entidades: " + title));
            return;
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(CMSUtils.sortByValue(counts).entrySet());
        int pages = (sorted.size() - 1) / PAGE_SIZE + 1;
        int page = Math.clamp(requestedPage, 1, pages);
        send(source, Component.literal(title + " (pág. " + page + "/" + pages + ")"));
        for (int i = (page - 1) * PAGE_SIZE; i < Math.min(page * PAGE_SIZE, sorted.size()); i++) {
            send(source, text(" " + sorted.get(i).getValue() + " ", ChatFormatting.AQUA)
                    .append(text(sorted.get(i).getKey(), ChatFormatting.GREEN)));
        }
        send(source, Component.literal("Total de entidades: " + total));
    }

    private static void killAll(CommandSourceStack source, String[] args) {
        if (args.length == 0) {
            send(source, Component.literal("Indica una entidad válida. Disponibles:"));
            send(source, text(String.join(", ", entityNames()), ChatFormatting.GREEN));
            return;
        }
        int count = 0;
        if (args[0].equalsIgnoreCase("force")) {
            for (Entity entity : all(source.getLevel())) {
                if (!(entity instanceof Player)) {
                    entity.discard();
                    count++;
                }
            }
        } else if (args[0].equalsIgnoreCase("tamed")) {
            if (args.length < 2) {
                error(source, "Falta el nombre del jugador");
                return;
            }
            for (ServerLevel level : source.getServer().getAllLevels()) {
                for (Entity entity : all(level)) {
                    if (!(entity instanceof Player) && CMSUtils.isOwnedBy(level, entity, args[1])) {
                        entity.discard();
                        count++;
                    }
                }
            }
        } else {
            EntityType<?> type = requireEntity(source, args);
            if (type == null) {
                return;
            }
            for (ServerLevel level : source.getServer().getAllLevels()) {
                EnvironmentSettings settings = CMSConfiguration.environment(level);
                for (Entity entity : all(level)) {
                    if (entity.getType() != type || CMSUtils.isTamed(entity)
                            || entity instanceof AbstractVillager && !settings.isKillallVillagers()) {
                        continue;
                    }
                    if (settings.killallUseLightLevel.get() && type.getCategory() != MobCategory.MONSTER
                            && !CMSUtils.isValidDespawnLightLevel(entity, settings.minDespawnLight(), settings.maxDespawnLight())) {
                        continue;
                    }
                    entity.discard();
                    count++;
                }
            }
        }
        int killed = count;
        source.sendSuccess(() -> Component.literal("Eliminadas " + killed + " entidades (" + String.join(" ", args) + ")")
                .withStyle(ChatFormatting.RED), true);
    }

    /** Copia de la lista para poder descartar entidades mientras se recorre. */
    private static List<Entity> all(ServerLevel level) {
        List<Entity> list = new ArrayList<>();
        level.getAllEntities().forEach(list::add);
        return list;
    }
}
