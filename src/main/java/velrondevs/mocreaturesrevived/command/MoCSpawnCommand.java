package velrondevs.mocreaturesrevived.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityWyvern;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAppear;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import java.util.function.Function;

/** {@code /mocspawn <horse|manticore|wyvern|wyvernghost> <tipo>}. */
public final class MoCSpawnCommand {

    private static final double DISTANCE = 3.0D;

    private MoCSpawnCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("mocspawn")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(creature("horse", 67, level -> adult(MoCEntityTypes.WILDHORSE.get().create(level, EntitySpawnReason.COMMAND), true)))
                .then(creature("manticore", 4, level -> adult(MoCEntityTypes.MANTICORE_PET.get().create(level, EntitySpawnReason.COMMAND), true)))
                .then(creature("wyvern", 12, level -> adult(MoCEntityTypes.WYVERN.get().create(level, EntitySpawnReason.COMMAND), false)))
                .then(creature("wyvernghost", 12, level -> {
                    MoCEntityWyvern wyvern = MoCEntityTypes.WYVERN.get().create(level, EntitySpawnReason.COMMAND);
                    wyvern.setAdult(false);
                    wyvern.setIsGhost(true);
                    return wyvern;
                })));
    }

    private static MoCEntityTameableAnimal adult(MoCEntityTameableAnimal entity, boolean adult) {
        entity.setAdult(adult);
        return entity;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> creature(
            String name, int maxType, Function<ServerLevel, MoCEntityTameableAnimal> factory) {
        return Commands.literal(name)
                .then(Commands.argument("type", IntegerArgumentType.integer())
                        .executes(context -> spawn(context.getSource(), factory, maxType,
                                IntegerArgumentType.getInteger(context, "type"))));
    }

    private static int spawn(CommandSourceStack source, Function<ServerLevel, MoCEntityTameableAnimal> factory,
                             int maxType, int type) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (type < 1 || type > maxType) {
            source.sendFailure(Component.translatable("command.mocreaturesrevived.spawn_invalid_type", type));
            return 0;
        }
        ServerLevel level = player.level();
        MoCEntityTameableAnimal creature = factory.apply(level);
        double angle = MoCTools.realAngle(player.getYRot() - 90F) / 57.29578F;
        creature.setPos(player.getX() - DISTANCE * Math.cos(angle), player.getY(),
                player.getZ() - DISTANCE * Math.sin(angle));
        creature.setTamed(true);
        creature.setOwnerId(null);
        creature.setPetName("Rename_Me");
        creature.setTypeMoC(type);
        level.addFreshEntity(creature);
        MoCTools.sendToAllAround(creature, new MoCMessageAppear(creature.getId()));
        MoCTools.playCustomSound(creature, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());
        return 1;
    }
}
