package velrondevs.mocreaturesrevived.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import velrondevs.custommobspawner.MoCEntityData;
import velrondevs.custommobspawner.MoCSpawnDefaults;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** {@code /mocreatures} (alias {@code /moc}) y registro del resto de comandos del mod. */
public final class MoCCommands {

    private static final int PAGE_SIZE = 10;

    private MoCCommands() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        Map<String, ModConfigSpec.ConfigValue<?>> settings = settings();

        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("mocreatures")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> help(context.getSource(), settings, 1))
                .then(Commands.literal("help")
                        .executes(context -> help(context.getSource(), settings, 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(context -> help(context.getSource(), settings,
                                        IntegerArgumentType.getInteger(context, "page")))));

        root.then(MoCPetCommands.tamed("tamed"));
        root.then(MoCPetCommands.tamed("tame"));
        root.then(Commands.literal("tp")
                .then(Commands.argument("petid", IntegerArgumentType.integer(0))
                        .then(Commands.argument("playername", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        context.getSource().getOnlinePlayerNames(), builder))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getServer().getPlayerList()
                                            .getPlayerByName(StringArgumentType.getString(context, "playername"));
                                    if (player == null) {
                                        return playerNotFound(context.getSource(),
                                                StringArgumentType.getString(context, "playername"));
                                    }
                                    return MoCPetCommands.teleportPet(context.getSource(), player,
                                            IntegerArgumentType.getInteger(context, "petid"));
                                }))));
        root.then(Commands.literal("tamedcount")
                .then(Commands.argument("playername", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                context.getSource().getOnlinePlayerNames(), builder))
                        .executes(context -> tamedCount(context.getSource(),
                                StringArgumentType.getString(context, "playername")))));

        root.then(entitySetting("frequency", IntegerArgumentType.integer(0, 10000), MoCEntityData::getFrequency,
                (data, context) -> data.setFrequency(IntegerArgumentType.getInteger(context, "value"))));
        root.then(entitySetting("minspawn", IntegerArgumentType.integer(0, 100), MoCEntityData::getMinSpawn,
                (data, context) -> data.setMinSpawn(IntegerArgumentType.getInteger(context, "value"))));
        root.then(entitySetting("maxspawn", IntegerArgumentType.integer(0, 100), MoCEntityData::getMaxSpawn,
                (data, context) -> data.setMaxSpawn(IntegerArgumentType.getInteger(context, "value"))));
        root.then(entitySetting("maxchunk", IntegerArgumentType.integer(0, 1000), MoCEntityData::getMaxInChunk,
                (data, context) -> data.setMaxInChunk(IntegerArgumentType.getInteger(context, "value"))));
        root.then(canSpawn());

        settings.forEach((name, value) -> root.then(setting(name, value)));

        LiteralCommandNode<CommandSourceStack> node = dispatcher.register(root);
        dispatcher.register(Commands.literal("moc")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> help(context.getSource(), settings, 1))
                .redirect(node));

        MoCPetCommands.register(dispatcher);
        MoCSpawnCommand.register(dispatcher);
    }

    /** Ajustes que se podían cambiar con {@code /moc <nombre> <valor>}. */
    private static Map<String, ModConfigSpec.ConfigValue<?>> settings() {
        Map<String, ModConfigSpec.ConfigValue<?>> map = new LinkedHashMap<>();
        map.put("allowinstaspawn", MoCConfig.ALLOW_INSTA_SPAWN);
        map.put("attackdolphins", MoCConfig.ATTACK_DOLPHINS);
        map.put("attackhorses", MoCConfig.ATTACK_HORSES);
        map.put("attackwolves", MoCConfig.ATTACK_WOLVES);
        map.put("caveogrechance", MoCConfig.CAVE_OGRE_CHANCE);
        map.put("caveogrestrength", MoCConfig.CAVE_OGRE_STRENGTH);
        map.put("debug", MoCConfig.DEBUG);
        map.put("destroydrops", MoCConfig.DESTROY_DROPS);
        map.put("easybreeding", MoCConfig.EASY_BREEDING);
        map.put("elephantbulldozer", MoCConfig.ELEPHANT_BULLDOZER);
        map.put("enablehunters", MoCConfig.ENABLE_HUNTERS);
        map.put("enableownership", MoCConfig.ENABLE_OWNERSHIP);
        map.put("enableresetownerscroll", MoCConfig.ENABLE_RESET_OWNERSHIP);
        map.put("fireogrechance", MoCConfig.FIRE_OGRE_CHANCE);
        map.put("fireogrestrength", MoCConfig.FIRE_OGRE_STRENGTH);
        map.put("forcedespawns", MoCConfig.FORCE_DESPAWNS);
        map.put("golemdestroyblocks", MoCConfig.GOLEM_DESTROY_BLOCKS);
        map.put("killallvillagers", MoCConfig.KILL_ALL_VILLAGERS);
        map.put("maxdespawnlightlevel", MoCConfig.MAX_DESPAWN_LIGHT_LEVEL);
        map.put("maxtamedperop", MoCConfig.MAX_OP_TAMED);
        map.put("maxtamedperplayer", MoCConfig.MAX_TAMED);
        map.put("mindespawnlightlevel", MoCConfig.MIN_DESPAWN_LIGHT_LEVEL);
        map.put("motherwyverneggdropchance", MoCConfig.MOTHER_WYVERN_EGG_DROP_CHANCE);
        map.put("ogreattackrange", MoCConfig.OGRE_ATTACK_RANGE);
        map.put("ogrestrength", MoCConfig.OGRE_STRENGTH);
        map.put("ostricheggdropchance", MoCConfig.OSTRICH_EGG_DROP_CHANCE);
        map.put("rareitemdropchance", MoCConfig.RARE_ITEM_DROP_CHANCE);
        map.put("staticbed", MoCConfig.STATIC_BED);
        map.put("staticlitter", MoCConfig.STATIC_LITTER);
        map.put("wyverneggdropchance", MoCConfig.WYVERN_EGG_DROP_CHANCE);
        map.put("zebrachance", MoCConfig.ZEBRA_CHANCE);
        return map;
    }

    private static int help(CommandSourceStack source, Map<String, ModConfigSpec.ConfigValue<?>> settings, int page) {
        List<String> lines = new ArrayList<>(List.of(
                "/moc canspawn <entity> [boolean]", "/moc frequency <entity> [int]", "/moc maxchunk <entity> [int]",
                "/moc maxspawn <entity> [int]", "/moc minspawn <entity> [int]", "/moc tamed [page]",
                "/moc tamed <playername> [page]", "/moc tamedcount <playername>", "/moc tp <petid> <playername>",
                "/moctp <petid>", "/mocpets [page]", "/mocspawn <horse|manticore|wyvern|wyvernghost> <int>"));
        settings.forEach((name, value) -> lines.add("/moc " + name + " [value]"));
        lines.sort(null);
        int pages = (lines.size() - 1) / PAGE_SIZE + 1;
        int shown = Math.min(page, pages);
        source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.help.title", shown, pages)
                .withStyle(ChatFormatting.DARK_GREEN), false);
        for (int i = (shown - 1) * PAGE_SIZE; i < Math.min(shown * PAGE_SIZE, lines.size()); i++) {
            String line = lines.get(i);
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static int tamedCount(CommandSourceStack source, String name) {
        ServerPlayer player = source.getServer().getPlayerList().getPlayerByName(name);
        if (player == null) {
            return playerNotFound(source, name);
        }
        int count = MoCTools.numberTamedByPlayer(player);
        source.sendSuccess(() -> Component.translatable("command.mocreaturesrevived.tamed_count",
                green(name), Component.literal(String.valueOf(count)).withStyle(ChatFormatting.AQUA)), false);
        return count;
    }

    static int playerNotFound(CommandSourceStack source, String name) {
        source.sendFailure(Component.translatable("command.mocreaturesrevived.player_not_found", name));
        return 0;
    }

    static Component green(String text) {
        return Component.literal(text).withStyle(ChatFormatting.GREEN);
    }

    private static Component aqua(Object value) {
        return Component.literal(String.valueOf(value)).withStyle(ChatFormatting.AQUA);
    }

    // ---- frecuencias y grupos

    private static LiteralArgumentBuilder<CommandSourceStack> entitySetting(
            String name, ArgumentType<Integer> type, ToIntFunction<MoCEntityData> getter,
            BiConsumer<MoCEntityData, CommandContext<CommandSourceStack>> setter) {
        return entityLiteral(name, type, getter::applyAsInt, setter);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> canSpawn() {
        return entityLiteral("canspawn", BoolArgumentType.bool(), MoCEntityData::getCanSpawn,
                (data, context) -> data.setCanSpawn(BoolArgumentType.getBool(context, "value")));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> entityLiteral(
            String name, ArgumentType<?> type, Function<MoCEntityData, Object> getter,
            BiConsumer<MoCEntityData, CommandContext<CommandSourceStack>> setter) {
        return Commands.literal(name)
                .then(Commands.argument("entity", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                MoCSpawnDefaults.entries().stream().map(MoCSpawnDefaults.Entry::name), builder))
                        .executes(context -> entityValue(context, name, getter, null))
                        .then(Commands.argument("value", type)
                                .executes(context -> entityValue(context, name, getter, setter))));
    }

    private static int entityValue(CommandContext<CommandSourceStack> context, String setting,
                                   Function<MoCEntityData, Object> getter,
                                   BiConsumer<MoCEntityData, CommandContext<CommandSourceStack>> setter) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "entity");
        MoCEntityData data = MoCEntityData.get(name);
        if (data == null) {
            source.sendFailure(Component.translatable("command.mocreaturesrevived.unknown_entity", name));
            return 0;
        }
        if (setter != null) {
            setter.accept(data, context);
        }
        String key = setter == null ? "command.mocreaturesrevived.entity_value"
                : "command.mocreaturesrevived.entity_value_set";
        Object value = getter.apply(data);
        source.sendSuccess(() -> Component.translatable(key, green(data.getEntityName()), setting, aqua(value)),
                setter != null);
        return 1;
    }

    // ---- ajustes generales

    @SuppressWarnings("unchecked")
    private static LiteralArgumentBuilder<CommandSourceStack> setting(String name, ModConfigSpec.ConfigValue<?> value) {
        LiteralArgumentBuilder<CommandSourceStack> literal = Commands.literal(name)
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.translatable("command.mocreaturesrevived.value",
                            green(name), aqua(value.get())), false);
                    return 1;
                });
        ArgumentType<?> type;
        Class<?> valueClass;
        if (value instanceof ModConfigSpec.BooleanValue) {
            type = BoolArgumentType.bool();
            valueClass = Boolean.class;
        } else if (value instanceof ModConfigSpec.IntValue) {
            type = IntegerArgumentType.integer();
            valueClass = Integer.class;
        } else {
            type = DoubleArgumentType.doubleArg();
            valueClass = Double.class;
        }
        return literal.then(Commands.argument("value", type)
                .executes(context -> {
                    Object newValue = context.getArgument("value", valueClass);
                    if (!value.getSpec().test(newValue)) {
                        context.getSource().sendFailure(
                                Component.translatable("command.mocreaturesrevived.invalid_value"));
                        return 0;
                    }
                    MoCConfig.set((ModConfigSpec.ConfigValue<Object>) value, newValue);
                    context.getSource().sendSuccess(() -> Component.translatable(
                            "command.mocreaturesrevived.value_set", green(name), aqua(newValue)), true);
                    return 1;
                }));
    }
}
