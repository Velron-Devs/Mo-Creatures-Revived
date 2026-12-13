package velrondevs.custommobspawner.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import velrondevs.custommobspawner.MoCSpawnSettings;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;

import java.util.ArrayList;
import java.util.List;

/**
 * Apariciones configurables en estructuras (fortaleza del Nether y cabaña de bruja), leídas de las
 * listas {@code netherFortressSpawns} y {@code witchHutSpawns} de cada entorno.
 */
public final class StructureRegistry {

    private StructureRegistry() {
    }

    /** Entradas extra para una posición, filtradas por tipo de aparición (o por categoría si type es null). */
    public static List<Weighted<MobSpawnSettings.SpawnerData>> getSpawns(ServerLevel level, BlockPos pos, MobCategory category, EntitySpawnType type) {
        EnvironmentSettings environment = CMSConfiguration.environment(level);
        List<Weighted<MobSpawnSettings.SpawnerData>> result = new ArrayList<>();
        addSpawns(result, level, pos, category, type, environment, environment.netherFortressSpawns.get(), BuiltinStructures.FORTRESS);
        addSpawns(result, level, pos, category, type, environment, environment.witchHutSpawns.get(), BuiltinStructures.SWAMP_HUT);
        return result;
    }

    private static void addSpawns(List<Weighted<MobSpawnSettings.SpawnerData>> result, ServerLevel level, BlockPos pos, MobCategory category,
                                  EntitySpawnType type, EnvironmentSettings environment, List<? extends String> lines,
                                  ResourceKey<Structure> structureKey) {
        if (lines.isEmpty()) {
            return;
        }
        Structure structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(structureKey);
        if (structure == null || !level.structureManager().getStructureWithPieceAt(pos.getX(), pos.getY(), pos.getZ(), structure).isValid()) {
            return;
        }
        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length != 4) {
                continue;
            }
            Identifier id = Identifier.tryParse(parts[0].trim());
            if (id == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                continue;
            }
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(id);
            EntityData data = MoCSpawnSettings.get(environment.name(), entityType);
            // Como el original: una criatura desactivada no aparece en estructuras.
            if (data != null && !MoCSpawnSettings.isEnabled(environment.name(), data)) {
                continue;
            }
            EntitySpawnType entryType = data != null ? data.type() : EntitySpawnType.byMobCategory(entityType.getCategory());
            if (type != null ? entryType != type : entryType.getMobCategory() != category) {
                continue;
            }
            try {
                result.add(MoCSpawnSettings.spawner(entityType, Integer.parseInt(parts[1].trim()),
                        Integer.parseInt(parts[2].trim()), Integer.parseInt(parts[3].trim())));
            } catch (NumberFormatException ignored) {
                // Línea de config mal escrita: se ignora.
            }
        }
    }
}
