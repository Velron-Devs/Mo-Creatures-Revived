package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.neoforged.neoforge.common.data.JsonCodecProvider;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCArmorMaterials;

import java.util.concurrent.CompletableFuture;

/**
 * {@code assets/<ns>/equipment/<material>.json}: las capas de las armaduras puestas. No llevan capa de
 * cría: su textura tiene otro formato y el mod no la tiene.
 */
public class MoCEquipmentAssetProvider extends JsonCodecProvider<EquipmentClientInfo> {

    public MoCEquipmentAssetProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, PackOutput.Target.RESOURCE_PACK, "equipment", EquipmentClientInfo.CODEC, registries,
                MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void gather() {
        for (ArmorMaterial material : MoCArmorMaterials.ALL) {
            Identifier id = material.assetId().identifier();
            unconditional(id, EquipmentClientInfo.builder()
                    .addLayers(EquipmentClientInfo.LayerType.HUMANOID, new EquipmentClientInfo.Layer(id))
                    .addLayers(EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, new EquipmentClientInfo.Layer(id))
                    .build());
        }
    }
}
