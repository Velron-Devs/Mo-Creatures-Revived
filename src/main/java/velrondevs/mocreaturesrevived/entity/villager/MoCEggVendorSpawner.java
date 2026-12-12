package velrondevs.mocreaturesrevived.entity.villager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.level.ModifyCustomSpawnersEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import javax.annotation.Nullable;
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
    public int tick(ServerLevel level, boolean spawnEnemies, boolean spawnFriendlies) {
        if (!MoCConfig.enableEggVendor || !level.getGameRules().getBoolean(GameRules.RULE_DO_TRADER_SPAWNING)
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || --this.tickDelay > 0) {
            return 0;
        }
        this.tickDelay = CHECK_INTERVAL;

        State state = level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(State::new, State::load), State.NAME);
        // el mínimo aplica al momento una bajada del intervalo en la configuración
        state.spawnDelay = Math.min(state.spawnDelay, MoCConfig.eggVendorSpawnDelay) - CHECK_INTERVAL;
        state.setDirty();
        if (state.spawnDelay > 0) {
            return 0;
        }
        state.spawnDelay = MoCConfig.eggVendorSpawnDelay;

        // solo un vendedor cargado a la vez
        Entity current = state.vendor == null ? null : level.getEntity(state.vendor);
        if (current != null && current.isAlive() || this.random.nextInt(100) >= MoCConfig.eggVendorSpawnChance) {
            return 0;
        }
        MoCEntityEggVendor vendor = spawn(level);
        if (vendor == null) {
            state.spawnDelay = RETRY_DELAY;
            return 0;
        }
        state.vendor = vendor.getUUID();
        return 1;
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
            MoCEntityEggVendor vendor = type.spawn(level, pos, MobSpawnType.EVENT);
            if (vendor != null) {
                vendor.setDespawnDelay(MoCConfig.eggVendorDespawnDelay);
                vendor.setWanderTarget(center);
                vendor.restrictTo(center, 16);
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

        private static final String NAME = MoCreaturesRevived.MOD_ID + "_egg_vendor";

        private int spawnDelay = MoCConfig.eggVendorSpawnDelay;
        @Nullable
        private UUID vendor;

        private static State load(CompoundTag tag, HolderLookup.Provider registries) {
            State state = new State();
            state.spawnDelay = tag.getInt("SpawnDelay");
            if (tag.hasUUID("Vendor")) {
                state.vendor = tag.getUUID("Vendor");
            }
            return state;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putInt("SpawnDelay", this.spawnDelay);
            if (this.vendor != null) {
                tag.putUUID("Vendor", this.vendor);
            }
            return tag;
        }
    }
}
