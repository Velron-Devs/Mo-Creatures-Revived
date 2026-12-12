package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.datamap.MoCDropData;
import velrondevs.mocreaturesrevived.datamap.MoCSpawnData;

/** Data maps del mod. Se registran desde {@code CustomSpawner.register}. */
public final class MoCDataMaps {

    /** Datos de aparición natural por tipo de entidad. */
    public static final DataMapType<EntityType<?>, MoCSpawnData> SPAWN = DataMapType
            .builder(ResourceLocation.fromNamespaceAndPath(MoCreaturesRevived.MOD_ID, "spawn"), Registries.ENTITY_TYPE, MoCSpawnData.CODEC)
            .synced(MoCSpawnData.CODEC, false)
            .build();

    /** Botín de cada tipo de entidad, para JEI. */
    public static final DataMapType<EntityType<?>, MoCDropData> DROPS = DataMapType
            .builder(ResourceLocation.fromNamespaceAndPath(MoCreaturesRevived.MOD_ID, "drops"), Registries.ENTITY_TYPE, MoCDropData.CODEC)
            .synced(MoCDropData.CODEC, false)
            .build();

    private MoCDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(SPAWN);
        event.register(DROPS);
    }
}
