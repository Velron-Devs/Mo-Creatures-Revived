package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Las texturas concretas de cada pieza las da MoCItemArmor#getArmorTexture. */
public class MoCArmorMaterials {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MoCreaturesRevived.MOD_ID);

    /** Factor de durabilidad común a todas las armaduras del mod. */
    public static final int DURABILITY_FACTOR = 15;

    /** Armaduras de reptil y de escorpión. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SCORP = register("scorp");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FUR = register("fur");
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HIDE = register("hide");

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name) {
        return ARMOR_MATERIALS.register(name, () -> {
            Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
            defense.put(ArmorItem.Type.BOOTS, 2);
            defense.put(ArmorItem.Type.LEGGINGS, 6);
            defense.put(ArmorItem.Type.CHESTPLATE, 5);
            defense.put(ArmorItem.Type.HELMET, 2);
            defense.put(ArmorItem.Type.BODY, 5);
            return new ArmorMaterial(defense, 12, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(MoCreaturesRevived.id(name))), 0.0F, 0.0F);
        });
    }
}
