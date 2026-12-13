package velrondevs.custommobspawner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.living.SpawnClusterSizeEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import velrondevs.mocreaturesrevived.compat.MoCDimensionIntegration;
import velrondevs.custommobspawner.command.CommandCMS;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.handlers.SpawnTickHandler;
import velrondevs.custommobspawner.registry.StructureRegistry;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.custommobspawner.utils.CMSLog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Eventos de juego del CustomSpawner. */
public final class CMSEventHooks {

    private CMSEventHooks() {
    }

    static void register(IEventBus bus) {
        bus.addListener(CMSEventHooks::onPotentialSpawns);
        bus.addListener(CMSEventHooks::onPositionCheck);
        bus.addListener(CMSEventHooks::onClusterSize);
        bus.addListener(CustomDespawner::onDespawn);
        bus.addListener(SpawnTickHandler::onChunkLoad);
        bus.addListener(SpawnTickHandler::onLevelTick);
        bus.addListener(SpawnTickHandler::onServerStopped);
        bus.addListener((DataMapsUpdatedEvent event) -> MoCSpawnSettings.invalidate());
        bus.addListener((RegisterCommandsEvent event) -> CommandCMS.register(event.getDispatcher()));
        bus.addListener(CMSEventHooks::onServerStarted);
    }

    private static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        MobCategory category = event.getMobCategory();
        if (!(event.getLevel() instanceof ServerLevel level) || !CMSConfiguration.isLoaded()
                || EntitySpawnType.byMobCategory(category) == EntitySpawnType.UNDEFINED) {
            return;
        }
        EntitySpawnType collecting = CustomSpawner.COLLECTING.get();
        boolean customEngine = CMSConfiguration.USE_CUSTOM_SPAWNER.get();
        EnvironmentSettings environment = CMSConfiguration.environment(level);

        if (collecting == null) {
            // Spawner vanilla: quitar lo que genera el CustomSpawner y aplicar la config al resto.
            Set<EntityType<?>> present = new HashSet<>();
            List<Weighted<MobSpawnSettings.SpawnerData>> current = new ArrayList<>(event.getSpawnerDataList());
            for (Weighted<MobSpawnSettings.SpawnerData> entry : current) {
                EntityData data = MoCSpawnSettings.get(environment.name(), entry.value().type());
                EntitySpawnType ownType = data == null ? EntitySpawnType.UNDEFINED : data.type();
                Boolean integration = MoCSpawnSettings.isMoC(entry.value().type())
                        ? MoCDimensionIntegration.toggle(level.dimension(), ownType) : null;
                boolean matches = integration != null ? integration
                        : data == null || !data.hasOwnBiomes() || data.matchesBiome(level.getBiome(event.getPos()));
                if (CustomSpawner.isCustomManaged(entry.value().type(), data)
                        || !matches || data != null && !MoCSpawnSettings.isEnabled(environment.name(), data)) {
                    event.removeSpawnerData(entry);
                    continue;
                }
                present.add(entry.value().type());
                if (data != null) {
                    Weighted<MobSpawnSettings.SpawnerData> adjusted = MoCSpawnSettings.adjust(entry, data);
                    if (adjusted != entry) {
                        event.removeSpawnerData(entry);
                        event.addSpawnerData(adjusted);
                    }
                }
            }
            if (!customEngine) {
                addOwnEntries(event, level, environment, category, present);
            }
        }

        // Cada entrada de estructura la usa solo el motor que gestiona esa entidad.
        for (Weighted<MobSpawnSettings.SpawnerData> entry : StructureRegistry.getSpawns(level, event.getPos(), category, collecting)) {
            boolean managed = CustomSpawner.isCustomManaged(entry.value().type(), MoCSpawnSettings.get(environment.name(), entry.value().type()));
            if (!customEngine || managed == (collecting != null)) {
                event.addSpawnerData(entry);
            }
        }
    }

    /** Entidades activadas desde la config que el BiomeModifier no llegó a añadir (cambios sin reiniciar). */
    private static void addOwnEntries(LevelEvent.PotentialSpawns event, ServerLevel level, EnvironmentSettings environment,
                                      MobCategory category, Set<EntityType<?>> present) {
        for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(entry.id()).ifPresent(type -> {
                EntityData data = MoCSpawnSettings.get(environment.name(), type);
                if (!present.contains(type) && data != null && data.type().getMobCategory() == category
                        && MoCSpawnSettings.isEnabled(environment.name(), data)
                        && integrationAllows(level, event.getPos(), data)) {
                    event.addSpawnerData(MoCSpawnSettings.spawner(type, data));
                }
            });
        }
    }

    private static boolean integrationAllows(ServerLevel level, BlockPos pos, EntityData data) {
        Boolean integration = MoCDimensionIntegration.toggle(level.dimension(), data.type());
        return integration != null ? integration : data.hasOwnBiomes() && data.matchesBiome(level.getBiome(pos));
    }

    private static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        EntitySpawnReason reason = event.getSpawnType();
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION && reason != EntitySpawnReason.SPAWNER
                || !CMSConfiguration.isLoaded()) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        EntityType<?> type = event.getEntity().getType();
        EntityData data = MoCSpawnSettings.get(environment.name(), type);
        boolean own = CustomSpawner.SPAWNING.get();

        if (reason == EntitySpawnReason.CHUNK_GENERATION && !own) {
            // Con el CustomSpawner, las apariciones de chunks nuevos las hace él.
            if (CustomSpawner.isCustomManaged(type, data) || !environment.worldGenCreatureSpawning.get() && data != null) {
                event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
                return;
            }
        }
        if (data == null) {
            return;
        }
        if (!MoCSpawnSettings.isEnabled(environment.name(), data)
                || !CustomSpawner.passesExtraRules(event.getLevel(), type, event.getEntity().blockPosition())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
            return;
        }
        // Las consultas de entidades solo son seguras en el hilo del servidor (no en la generación).
        if (environment.enforceMaxSpawnLimits.get() && reason != EntitySpawnReason.CHUNK_GENERATION
                && CustomSpawner.countEntities(level, data.type(), null) >= environment.getSpawnCap(data.type())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    private static void onClusterSize(SpawnClusterSizeEvent event) {
        if (!CMSConfiguration.isLoaded() || event.getEntity().level().isClientSide()) {
            return;
        }
        EntityData data = MoCSpawnSettings.get(EnvironmentSettings.nameOf(event.getEntity().level().dimension()), event.getEntity().getType());
        if (data != null && data.maxInChunk() > 0) {
            event.setSize(data.maxInChunk());
        }
    }

    /** Volcado de las listas efectivas cuando un entorno tiene el modo de depuración. */
    private static void onServerStarted(ServerStartedEvent event) {
        MoCSpawnSettings.invalidate();
        if (!CMSConfiguration.isLoaded()) {
            return;
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            EnvironmentSettings environment = CMSConfiguration.environment(level);
            if (!environment.debug.get()) {
                continue;
            }
            for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
                BuiltInRegistries.ENTITY_TYPE.getOptional(entry.id()).ifPresent(type -> CMSLog.info(environment.name(),
                        entry.name() + ": " + MoCSpawnSettings.get(environment.name(), type)));
            }
        }
    }
}
