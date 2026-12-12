package velrondevs.custommobspawner.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import velrondevs.custommobspawner.CustomSpawner;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.custommobspawner.utils.CMSLog;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Ejecuta el CustomSpawner en cada tick de nivel y las apariciones de chunks nuevos. */
public final class SpawnTickHandler {

    private record NewChunk(ServerLevel level, ChunkPos pos) {
    }

    private static final Queue<NewChunk> NEW_CHUNKS = new ConcurrentLinkedQueue<>();

    private SpawnTickHandler() {
    }

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.isNewChunk() && event.getLevel() instanceof ServerLevel level
                && CMSConfiguration.isLoaded() && CMSConfiguration.USE_CUSTOM_SPAWNER.get()) {
            // No se pueden añadir entidades durante la carga del chunk: se hace en el siguiente tick.
            NEW_CHUNKS.add(new NewChunk(level, event.getChunk().getPos()));
        }
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CMSConfiguration.isLoaded() || !CMSConfiguration.USE_CUSTOM_SPAWNER.get()) {
            return;
        }
        for (int pending = NEW_CHUNKS.size(); pending > 0; pending--) {
            NewChunk chunk = NEW_CHUNKS.poll();
            if (chunk == null) {
                break;
            }
            if (chunk.level() == level) {
                CustomSpawner.performWorldGenSpawning(level, chunk.pos());
            } else {
                NEW_CHUNKS.add(chunk);
            }
        }

        if (level.players().isEmpty() || level.getServer().getWorldData().isDebugWorld()
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        for (EntitySpawnType spawnType : EntitySpawnType.values()) {
            EnvironmentSettings.TypeSettings settings = environment.type(spawnType);
            if (settings == null || settings.spawnCap.get() <= 0 || level.getGameTime() % settings.spawnTickRate.get() != 0L) {
                continue;
            }
            int spawned = CustomSpawner.doCustomSpawning(level, spawnType);
            if (spawned > 0 && CMSConfiguration.DEBUG.get()) {
                CMSLog.info(environment.name(), "CustomSpawner generó " + spawned + " " + spawnType);
            }
        }
    }

    public static void onServerStopped(ServerStoppedEvent event) {
        NEW_CHUNKS.clear();
    }
}
