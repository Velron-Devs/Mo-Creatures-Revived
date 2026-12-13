package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Materiales de armadura: uno por aspecto, porque la textura puesta la decide el equipment asset. */
public final class MoCArmorMaterials {

    /** Factor de durabilidad común a todas las armaduras del mod. */
    public static final int DURABILITY_FACTOR = 15;

    /** Etiqueta vacía: como en el original, las armaduras no se reparan con ningún material. */
    public static final TagKey<Item> REPAIRS_ARMOR =
            TagKey.create(Registries.ITEM, MoCreaturesRevived.id("repairs_armor"));

    public static final ArmorMaterial CROC = material("croc");
    public static final ArmorMaterial FUR = material("fur");
    public static final ArmorMaterial HIDE = material("hide");
    public static final ArmorMaterial SCORP_DIRT = material("scorpd");
    public static final ArmorMaterial SCORP_FROST = material("scorpf");
    public static final ArmorMaterial SCORP_CAVE = material("scorpc");
    public static final ArmorMaterial SCORP_NETHER = material("scorpn");

    /** Para el datagen de los equipment assets. */
    public static final List<ArmorMaterial> ALL =
            List.of(CROC, FUR, HIDE, SCORP_DIRT, SCORP_FROST, SCORP_CAVE, SCORP_NETHER);

    private MoCArmorMaterials() {
    }

    private static ArmorMaterial material(String name) {
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        defense.put(ArmorType.BOOTS, 2);
        defense.put(ArmorType.LEGGINGS, 6);
        defense.put(ArmorType.CHESTPLATE, 5);
        defense.put(ArmorType.HELMET, 2);
        defense.put(ArmorType.BODY, 5);
        ResourceKey<EquipmentAsset> asset = ResourceKey.create(EquipmentAssets.ROOT_ID, MoCreaturesRevived.id(name));
        return new ArmorMaterial(DURABILITY_FACTOR, defense, 12,
                SoundEvents.ARMOR_EQUIP_GENERIC, 0.0F, 0.0F,
                REPAIRS_ARMOR, asset);
    }
}
