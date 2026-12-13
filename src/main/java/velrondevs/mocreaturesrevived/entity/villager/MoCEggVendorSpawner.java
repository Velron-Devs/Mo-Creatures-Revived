package velrondevs.mocreaturesrevived.entity.villager;

import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

/**
 * Aparición periódica del vendedor de huevos cerca de un jugador del overworld, con las mismas reglas
 * de juego que el vendedor ambulante ({@code doTraderSpawning} y {@code doMobSpawning}).
 */
public class MoCEggVendorSpawner implements CustomSpawner {

    private static final int CHECK_INTERVAL = 200;
    /** Espera tras un intento sin sitio válido. */
    private static final int RETRY_DELAY = 1200;
    private static final int SEARCH_RADIUS = 48;
    private static final int SPAWN_ATTEMPTS = 10;

    private final RandomSource random = RandomSource.create();
    private int tickDelay = CHECK_INTERVAL;

    public static void onModifyCustomSpawners(ModifyCustomSpawnersEvent event) {
        if (event.getLevel().dimension() == Level.OVERWORLD) {
            event.addCustomSpawner(new MoCEggVendorSpawner());
        }
    }

    @Override
    public void tick(ServerLevel level, boolean spawnEnemies) {
        if (!MoCConfig.enableEggVendor || !level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)
                || !level.getGameRules().get(GameRules.SPAWN_MOBS) || --this.tickDelay > 0) {
            return;
        }
        this.tickDelay = CHECK_INTERVAL;

        State state = level.getDataStorage().computeIfAbsent(State.TYPE);
        // el mínimo aplica al momento una bajada del intervalo en la configuración
        state.spawnDelay = Math.min(state.spawnDelay, MoCConfig.eggVendorSpawnDelay) - CHECK_INTERVAL;
        state.setDirty();
        if (state.spawnDelay > 0) {
            return;
        }
        state.spawnDelay = MoCConfig.eggVendorSpawnDelay;

        // solo un vendedor cargado a la vez
        Entity current = state.vendor == null ? null : level.getEntity(state.vendor);
        if (current != null && current.isAlive() || this.random.nextInt(100) >= MoCConfig.eggVendorSpawnChance) {
            return;
        }
        MoCEntityEggVendor vendor = spawn(level);
        if (vendor == null) {
            state.spawnDelay = RETRY_DELAY;
            return;
        }
        state.vendor = vendor.getUUID();
    }

    @Nullable
    private MoCEntityEggVendor spawn(ServerLevel level) {
        ServerPlayer player = level.getRandomPlayer();
        if (player == null) {
            return null;
        }
        // como el vendedor ambulante: prefiere la campana de una aldea cercana
        BlockPos center = level.getPoiManager()
                .find(type -> type.is(PoiTypes.MEETING), pos -> true, player.blockPosition(), SEARCH_RADIUS,
                        PoiManager.Occupancy.ANY)
                .orElse(player.blockPosition());
        EntityType<MoCEntityEggVendor> type = MoCEntityTypes.EGG_VENDOR.get();
        for (int i = 0; i < SPAWN_ATTEMPTS; i++) {
            int x = center.getX() + this.random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS;
            int z = center.getZ() + this.random.nextInt(SEARCH_RADIUS * 2) - SEARCH_RADIUS;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
            if (!SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, type) || !hasEnoughSpace(level, pos)
                    || level.getBiome(pos).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
                continue;
            }
            MoCEntityEggVendor vendor = type.spawn(level, pos, EntitySpawnReason.EVENT);
            if (vendor != null) {
                vendor.setDespawnDelay(MoCConfig.eggVendorDespawnDelay);
                vendor.setWanderTarget(center);
                vendor.setHomeTo(center, 16);
                return vendor;
            }
        }
        return null;
    }

    private static boolean hasEnoughSpace(ServerLevel level, BlockPos pos) {
        for (BlockPos check : BlockPos.betweenClosed(pos, pos.offset(1, 2, 1))) {
            if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Cuenta atrás y último vendedor, guardados en el overworld. */
    private static final class State extends SavedData {

        private static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.optionalFieldOf("SpawnDelay", 0).forGetter(state -> state.spawnDelay),
                UUIDUtil.CODEC.optionalFieldOf("Vendor").forGetter(state -> Optional.ofNullable(state.vendor))
        ).apply(instance, State::new));

        private static final SavedDataType<State> TYPE =
                new SavedDataType<>(MoCreaturesRevived.id("egg_vendor"), State::new, CODEC);

        private int spawnDelay;
        @Nullable
        private UUID vendor;

        private State() {
            this.spawnDelay = MoCConfig.eggVendorSpawnDelay;
        }

        private State(int spawnDelay, Optional<UUID> vendor) {
            this.spawnDelay = spawnDelay;
            this.vendor = vendor.orElse(null);
        }
    }
}
