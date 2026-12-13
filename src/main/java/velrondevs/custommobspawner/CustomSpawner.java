package velrondevs.custommobspawner;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import velrondevs.custommobspawner.biomes.MoCSpawnBiomeModifier;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.custommobspawner.utils.CMSLog;
import velrondevs.custommobspawner.utils.CMSUtils;
import velrondevs.mocreaturesrevived.compat.MoCDimensionIntegration;
import velrondevs.mocreaturesrevived.registry.MoCDataMaps;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Port de DrZhark's CustomSpawner integrado en el mod.
 */
public final class CustomSpawner {

    /** Tipo que está recopilando el CustomSpawner en este hilo (null = llamada del spawner vanilla). */
    static final ThreadLocal<EntitySpawnType> COLLECTING = new ThreadLocal<>();
    /** Marca las comprobaciones de aparición lanzadas por el propio CustomSpawner. */
    static final ThreadLocal<Boolean> SPAWNING = ThreadLocal.withInitial(() -> false);

    private CustomSpawner() {
    }

    /** Llamar desde el constructor de la clase principal. */
    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CMSConfiguration.SPEC, CMSConfiguration.FILE_NAME);
        modBus.addListener(MoCDataMaps::register);
        MoCSpawnBiomeModifier.SERIALIZERS.register(modBus);
        modBus.addListener(CustomSpawner::registerSpawnPlacements);
        modBus.addListener((ModConfigEvent.Loading event) -> MoCSpawnSettings.invalidate());
        modBus.addListener((ModConfigEvent.Reloading event) -> MoCSpawnSettings.invalidate());
        CMSEventHooks.register(NeoForge.EVENT_BUS);
    }

    // ------------------------------------------------------------------ reglas de colocación

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(entry.id())
                    .ifPresent(type -> registerPlacement(event, type, entry.data().type()));
        }
        // Híbridos y mascotas sin aparición natural: mismas reglas que las criaturas.
        for (MoCItems.SpawnEggInfo egg : MoCItems.SPAWN_EGG_INFO.values()) {
            EntityType<?> type = egg.type().get();
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (MoCSpawnDefaults.entries().stream().noneMatch(entry -> entry.id().equals(id))) {
                registerPlacement(event, type, EntitySpawnType.CREATURE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerPlacement(RegisterSpawnPlacementsEvent event, EntityType<?> type, EntitySpawnType spawnType) {
        event.register((EntityType<Mob>) type,
                spawnType.isWater() ? SpawnPlacementTypes.IN_WATER : SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, level, reason, pos, random) -> checkPlacementRules(spawnType, entityType, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static boolean checkPlacementRules(EntitySpawnType spawnType, EntityType<Mob> type, ServerLevelAccessor level,
                                               EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        if (spawnType.isWater()) {
            return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.below()).is(FluidTags.WATER);
        }
        if (spawnType == EntitySpawnType.MONSTER) {
            return level.getDifficulty() != Difficulty.PEACEFUL
                    && (EntitySpawnReason.ignoresLightRequirements(reason) || Monster.isDarkEnoughToSpawn(level, pos, random))
                    && Mob.checkMobSpawnRules(type, level, reason, pos, random);
        }
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    // ------------------------------------------------------------------ consultas

    /** Entidades que genera el CustomSpawner (y que el spawner vanilla debe ignorar). */
    public static boolean isCustomManaged(EntityType<?> type, @Nullable EntityData data) {
        if (!CMSConfiguration.USE_CUSTOM_SPAWNER.get()) {
            return false;
        }
        if (data != null && (MoCSpawnSettings.isMoC(type) || data.hasOwnBiomes())) {
            return true;
        }
        return CMSConfiguration.REPLACE_VANILLA_SPAWNER.get() && EntitySpawnType.byMobCategory(type.getCategory()) != EntitySpawnType.UNDEFINED;
    }

    /** Tipo de aparición con el que cuenta una entidad en el entorno; null si no la gestiona el spawner. */
    @Nullable
    static EntitySpawnType spawnTypeOf(EnvironmentSettings environment, EntityType<?> type) {
        EntityData data = MoCSpawnSettings.get(environment.name(), type);
        if (data != null) {
            return MoCSpawnSettings.isMoC(type) || isCustomManaged(type, data) ? data.type() : null;
        }
        return isCustomManaged(type, null) ? EntitySpawnType.byMobCategory(type.getCategory()) : null;
    }

    /** Número de criaturas de un tipo; si se dan chunks, solo las que están en ellos. */
    public static int countEntities(ServerLevel level, EntitySpawnType spawnType, @Nullable LongOpenHashSet chunks) {
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        int count = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob && (chunks == null || chunks.contains(ChunkPos.pack(entity.blockPosition())))
                    && spawnTypeOf(environment, entity.getType()) == spawnType) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ bucle de aparición

    /** Ejecuta un ciclo de aparición de un tipo y devuelve cuántas criaturas generó. */
    public static int doCustomSpawning(ServerLevel level, EntitySpawnType spawnType) {
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        EnvironmentSettings.TypeSettings settings = environment.type(spawnType);
        if (settings == null || settings.spawnCap.get() == 0) {
            return 0;
        }
        if (spawnType.getMobCategory() == MobCategory.MONSTER && level.getDifficulty() == Difficulty.PEACEFUL) {
            return 0;
        }

        int radius = Math.min(Math.min(settings.mobSpawnRange.get(), level.getServer().getPlayerList().getViewDistance()), 8);
        LongOpenHashSet eligible = new LongOpenHashSet();
        WorldBorder border = level.getWorldBorder();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            ChunkPos center = player.chunkPosition();
            // El anillo exterior no es apto, como en vanilla 1.12.
            for (int dx = -radius + 1; dx < radius; dx++) {
                for (int dz = -radius + 1; dz < radius; dz++) {
                    ChunkPos chunk = new ChunkPos(center.x() + dx, center.z() + dz);
                    if (border.isWithinBounds(chunk)) {
                        eligible.add(chunk.pack());
                    }
                }
            }
        }
        if (eligible.isEmpty()) {
            return 0;
        }

        int divisor = (2 * radius + 1) * (2 * radius + 1);
        int current = countEntities(level, spawnType, eligible);
        int max = settings.spawnCap.get() * eligible.size() / divisor;
        if (current > max) {
            if (environment.debug.get()) {
                CMSLog.info(environment.name(), "[" + spawnType + "] No se genera: total " + current + " supera el límite " + max);
            }
            return 0;
        }

        List<Long> chunks = new ArrayList<>(eligible);
        Collections.shuffle(chunks);
        int remaining = max - current + 1;
        int total = 0;
        for (long packed : chunks) {
            if (remaining <= 0) {
                break;
            }
            ChunkPos chunkPos = ChunkPos.unpack(packed);
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
            if (chunk == null || !level.canSpawnEntitiesInChunk(chunkPos)) {
                continue;
            }
            int spawned = spawnInChunk(level, environment, spawnType, chunk, remaining);
            total += spawned;
            remaining -= spawned;
        }
        return total;
    }

    private static int spawnInChunk(ServerLevel level, EnvironmentSettings environment, EntitySpawnType spawnType, LevelChunk chunk, int limit) {
        RandomSource random = level.getRandom();
        int x = chunk.getPos().getMinBlockX() + random.nextInt(16);
        int z = chunk.getPos().getMinBlockZ() + random.nextInt(16);
        int surface = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1;
        int y = Mth.randomBetweenInclusive(random, level.getMinY(), Math.max(level.getMinY(), surface));
        BlockPos start = new BlockPos(x, y, z);
        BlockState startState = chunk.getBlockState(start);
        boolean validStart = !startState.isRedstoneConductor(chunk, start)
                && (spawnType.isWater() ? startState.getFluidState().is(FluidTags.WATER) : startState.isAir());
        if (!validStart) {
            return 0;
        }

        int spawned = 0;
        for (int pack = 0; pack < 3; pack++) {
            int tx = x;
            int tz = z;
            Weighted<MobSpawnSettings.SpawnerData> entry = null;
            SpawnGroupData groupData = null;
            for (int attempt = 0; attempt < 4; attempt++) {
                tx += random.nextInt(6) - random.nextInt(6);
                tz += random.nextInt(6) - random.nextInt(6);
                BlockPos pos = new BlockPos(tx, y, tz);
                if (level.getChunkSource().getChunkNow(tx >> 4, tz >> 4) == null) {
                    continue;
                }
                double sx = tx + 0.5D;
                double sz = tz + 0.5D;
                if (level.hasNearbyAlivePlayer(sx, y, sz, 24.0D) || level.getRespawnData().pos().distToCenterSqr(sx, y, sz) < 576.0D) {
                    continue;
                }
                if (entry == null) {
                    entry = getRandomCustomMob(level, spawnType, pos);
                    if (entry == null) {
                        break;
                    }
                }
                if (!canCreatureTypeSpawnAtLocation(level, spawnType, entry.value().type(), pos)) {
                    continue;
                }
                Mob mob = createMob(level, entry.value().type(), EntitySpawnReason.NATURAL);
                if (mob == null) {
                    return spawned;
                }
                mob.snapTo(sx, y, sz, random.nextFloat() * 360.0F, 0.0F);
                Player nearest = level.getNearestPlayer(sx, y, sz, -1.0D, false);
                if (nearest != null) {
                    double distance = nearest.distanceToSqr(sx, y, sz);
                    int despawn = mob.getType().getCategory().getDespawnDistance();
                    if (distance > (double) despawn * despawn && mob.removeWhenFarAway(distance)) {
                        continue;
                    }
                }
                if (!canSpawn(level, spawnType, mob, pos, EntitySpawnReason.NATURAL)) {
                    if (environment.debug.get()) {
                        CMSLog.info(environment.name(), "No se puede generar " + mob.getType().toShortString() + " en " + pos.toShortString());
                    }
                    continue;
                }
                groupData = EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, groupData);
                level.addFreshEntityWithPassengers(mob);
                spawned++;
                if (environment.debug.get()) {
                    CMSLog.info(environment.name(), "[" + spawnType + "] generado " + mob.getType().toShortString() + " en "
                            + pos.toShortString() + " (" + entry.weight() + ":" + entry.value().minCount() + ":" + entry.value().maxCount() + ")");
                }
                if (spawned >= EventHooks.getMaxSpawnClusterSize(mob) || spawned >= limit) {
                    return spawned;
                }
            }
        }
        return spawned;
    }

    /** Apariciones al generar un chunk nuevo. */
    public static void performWorldGenSpawning(ServerLevel level, ChunkPos chunkPos) {
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        if (!environment.worldGenCreatureSpawning.get() || !level.getGameRules().get(GameRules.SPAWN_MOBS)
                || level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z()) == null) {
            return;
        }
        RandomSource random = level.getRandom();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        for (EntitySpawnType spawnType : EntitySpawnType.values()) {
            EnvironmentSettings.TypeSettings settings = environment.type(spawnType);
            if (settings == null || settings.spawnCap.get() == 0) {
                continue;
            }
            float chance = settings.chunkGenSpawnChance.get().floatValue();
            while (random.nextFloat() < chance) {
                int x = minX + random.nextInt(16);
                int z = minZ + random.nextInt(16);
                BlockPos sample = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                Weighted<MobSpawnSettings.SpawnerData> entry = getRandomCustomMob(level, spawnType, sample);
                if (entry == null) {
                    break;
                }
                int count = entry.value().minCount() + random.nextInt(1 + entry.value().maxCount() - entry.value().minCount());
                SpawnGroupData groupData = null;
                int startX = x;
                int startZ = z;
                for (int i = 0; i < count; i++) {
                    boolean done = false;
                    for (int attempt = 0; !done && attempt < 4; attempt++) {
                        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                        if (spawnType.isWater()) {
                            pos = pos.below();
                        }
                        if (canCreatureTypeSpawnAtLocation(level, spawnType, entry.value().type(), pos)) {
                            Mob mob = createMob(level, entry.value().type(), EntitySpawnReason.CHUNK_GENERATION);
                            if (mob != null) {
                                mob.snapTo(x + 0.5D, pos.getY(), z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                                if (canSpawn(level, spawnType, mob, pos, EntitySpawnReason.CHUNK_GENERATION)) {
                                    groupData = EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos),
                                            EntitySpawnReason.CHUNK_GENERATION, groupData);
                                    level.addFreshEntityWithPassengers(mob);
                                    done = true;
                                    if (environment.debug.get()) {
                                        CMSLog.info(environment.name(), "[Generación] " + mob.getType().toShortString()
                                                + " en " + pos.toShortString());
                                    }
                                }
                            }
                        }
                        x += random.nextInt(5) - random.nextInt(5);
                        z += random.nextInt(5) - random.nextInt(5);
                        while (x < minX || x >= minX + 16 || z < minZ || z >= minZ + 16) {
                            x = startX + random.nextInt(5) - random.nextInt(5);
                            z = startZ + random.nextInt(5) - random.nextInt(5);
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private static Mob createMob(ServerLevel level, EntityType<?> type, EntitySpawnReason reason) {
        Entity entity = type.create(level, reason);
        return entity instanceof Mob mob ? mob : null;
    }

    private static boolean canSpawn(ServerLevel level, EntitySpawnType spawnType, Mob mob, BlockPos pos, EntitySpawnReason reason) {
        EntityType<?> type = mob.getType();
        if (!level.noCollision(type.getSpawnAABB(mob.getX(), mob.getY(), mob.getZ()))) {
            return false;
        }
        SPAWNING.set(true);
        try {
            if (spawnType == EntitySpawnType.UNDERGROUND
                    && CMSUtils.isValidUndergroundLightLevel(level, pos, level.getRandom()) && level.isUnobstructed(mob)) {
                return passesExtraRules(level, type, pos);
            }
            return SpawnPlacements.checkSpawnRules(type, level, reason, pos, level.getRandom())
                    && EventHooks.checkSpawnPosition(mob, level, reason);
        } finally {
            SPAWNING.set(false);
        }
    }

    /** Reglas configurables por entidad (alturas, bloque, cielo y luz). */
    static boolean passesExtraRules(ServerLevelAccessor level, EntityType<?> type, BlockPos pos) {
        String environment = EnvironmentSettings.nameOf(level.getLevel().dimension());
        EntityData data = MoCSpawnSettings.get(environment, type);
        if (data == null) {
            return true;
        }
        if (data.minSpawnHeight() != EntityData.NO_HEIGHT && pos.getY() < data.minSpawnHeight()) {
            return false;
        }
        if (data.maxSpawnHeight() != EntityData.NO_HEIGHT && pos.getY() > data.maxSpawnHeight()) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (data.opaqueBlock() != null && below.canOcclude() != data.opaqueBlock()) {
            return false;
        }
        if (data.spawnBlockBlacklist().contains(BuiltInRegistries.BLOCK.getKey(below.getBlock()))) {
            return false;
        }
        EnvironmentSettings.TypeSettings settings = CMSConfiguration.environment(environment).type(data.type());
        if (settings != null && settings.shouldSeeSky.get() != EnvironmentSettings.SeeSky.ANY
                && level.canSeeSky(pos) != (settings.shouldSeeSky.get() == EnvironmentSettings.SeeSky.TRUE)) {
            return false;
        }
        // Como el original, los límites de luz solo se aplican a las criaturas.
        if (data.type() == EntitySpawnType.CREATURE) {
            int light = level.getBrightness(LightLayer.BLOCK, pos);
            if (data.minLightLevel() != -1 && light < data.minLightLevel()) {
                return false;
            }
            return data.maxLightLevel() == -1 || light <= data.maxLightLevel();
        }
        return true;
    }

    /** Comprobación de terreno según el tipo de aparición. */
    public static boolean canCreatureTypeSpawnAtLocation(ServerLevel level, EntitySpawnType spawnType, EntityType<?> type, BlockPos pos) {
        EnvironmentSettings.TypeSettings settings = CMSConfiguration.environment(level).type(spawnType);
        if (!level.getWorldBorder().isWithinBounds(pos) || settings == null
                || pos.getY() < settings.minSpawnHeight.get() || pos.getY() > settings.maxSpawnHeight.get()) {
            return false;
        }
        BlockPos above = pos.above();
        if (spawnType.isWater() || SpawnPlacements.getPlacementType(type) == SpawnPlacementTypes.IN_WATER) {
            return !level.getFluidState(pos).isEmpty() && !level.getFluidState(pos.below()).isEmpty()
                    && !level.getBlockState(above).isRedstoneConductor(level, above);
        }
        if (!SpawnPlacements.isSpawnPositionOk(type, level, pos)) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        BlockState state = level.getBlockState(pos);
        return !below.is(Blocks.BEDROCK) && !below.is(Blocks.BARRIER) && !state.isRedstoneConductor(level, pos)
                && state.getFluidState().isEmpty() && !level.getBlockState(above).isRedstoneConductor(level, above);
    }

    /** Criatura aleatoria (según peso) para una posición. */
    @Nullable
    public static Weighted<MobSpawnSettings.SpawnerData> getRandomCustomMob(ServerLevel level, EntitySpawnType spawnType, BlockPos pos) {
        return pickWeighted(getPossibleCustomCreatures(level, spawnType, pos), level.getRandom());
    }

    /** Elige por peso conservando la entrada completa (el peso se usa en la depuración). */
    @Nullable
    private static Weighted<MobSpawnSettings.SpawnerData> pickWeighted(WeightedList<MobSpawnSettings.SpawnerData> list,
                                                                      RandomSource random) {
        int total = 0;
        for (Weighted<MobSpawnSettings.SpawnerData> entry : list.unwrap()) {
            total += entry.weight();
        }
        if (total <= 0) {
            return null;
        }
        int roll = random.nextInt(total);
        for (Weighted<MobSpawnSettings.SpawnerData> entry : list.unwrap()) {
            roll -= entry.weight();
            if (roll < 0) {
                return entry;
            }
        }
        return null;
    }

    /** Lista de criaturas del tipo que pueden aparecer en una posición. */
    public static WeightedList<MobSpawnSettings.SpawnerData> getPossibleCustomCreatures(ServerLevel level, EntitySpawnType spawnType, BlockPos pos) {
        MobCategory category = spawnType.getMobCategory();
        if (category == null) {
            return WeightedList.of();
        }
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        Holder<Biome> biome = level.getBiome(pos);
        List<Weighted<MobSpawnSettings.SpawnerData>> list = new ArrayList<>();

        // Listas de bioma y estructuras (vanilla y otros mods) que gestiona el CustomSpawner.
        for (Weighted<MobSpawnSettings.SpawnerData> entry : biomeSpawns(level, biome, category, pos).unwrap()) {
            EntityData data = MoCSpawnSettings.get(environment.name(), entry.value().type());
            if (MoCSpawnSettings.isMoC(entry.value().type()) || !isCustomManaged(entry.value().type(), data) || data != null && data.hasOwnBiomes()) {
                continue;
            }
            EntitySpawnType entryType = data != null ? data.type() : EntitySpawnType.byMobCategory(entry.value().type().getCategory());
            if (entryType == spawnType && (data == null || MoCSpawnSettings.isEnabled(environment.name(), data))) {
                list.add(data == null ? entry : MoCSpawnSettings.adjust(entry, data));
            }
        }
        // Entidades con biomas propios (data map o config), o todas en una dimensión integrada.
        Boolean integration = MoCDimensionIntegration.toggle(level.dimension(), spawnType);
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            EntityData data = MoCSpawnSettings.get(environment.name(), type);
            if (data != null && data.type() == spawnType && MoCSpawnSettings.isEnabled(environment.name(), data)
                    && (integration != null && MoCSpawnSettings.isMoC(type) ? integration
                    : data.hasOwnBiomes() && data.matchesBiome(biome))) {
                list.add(MoCSpawnSettings.spawner(type, data));
            }
        }

        COLLECTING.set(spawnType);
        try {
            // Lo que añadan otros mods y no gestione el CustomSpawner lo genera ya el spawner vanilla.
            List<Weighted<MobSpawnSettings.SpawnerData>> result = EventHooks
                    .getPotentialSpawns(level, category, pos, WeightedList.of(list)).unwrap().stream()
                    .filter(entry -> isCustomManaged(entry.value().type(), MoCSpawnSettings.get(environment.name(), entry.value().type())))
                    .toList();
            return WeightedList.of(result);
        } finally {
            COLLECTING.remove();
        }
    }

    private static WeightedList<MobSpawnSettings.SpawnerData> biomeSpawns(ServerLevel level, Holder<Biome> biome,
                                                                                MobCategory category, BlockPos pos) {
        if (NaturalSpawner.isInNetherFortressBounds(pos, level, category, level.structureManager())) {
            Structure fortress = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValueOrThrow(BuiltinStructures.FORTRESS);
            if (fortress.spawnOverrides().get(category) != null) {
                return fortress.spawnOverrides().get(category).spawns();
            }
        }
        return level.getChunkSource().getGenerator().getMobsAt(biome, level.structureManager(), category, pos);
    }
}
