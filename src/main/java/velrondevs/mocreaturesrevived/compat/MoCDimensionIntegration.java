package velrondevs.mocreaturesrevived.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.custommobspawner.type.EntitySpawnType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Integración opcional con las dimensiones de otros mods. Desactivada, las criaturas del mod no aparecen solas en ellas;
 * activada, aparecen todas las que tienen aparición natural, sea cual sea el bioma. No necesita esos mods para compilar.
 */
public final class MoCDimensionIntegration {

    private static final List<Integration> INTEGRATIONS = new ArrayList<>();

    private record Integration(String namespace, ModConfigSpec.BooleanValue animals, ModConfigSpec.BooleanValue monsters) {
    }

    private MoCDimensionIntegration() {
    }

    /** Define las opciones dentro de la config del CustomSpawner. */
    public static void define(ModConfigSpec.Builder builder) {
        builder.push("integrations");
        add(builder, "twilightforest", "Twilight Forest");
        add(builder, "allthemodium", "Allthemodium (Mining, The Other, The Beyond)");
        builder.pop();
    }

    private static void add(ModConfigSpec.Builder builder, String namespace, String label) {
        builder.push(namespace);
        ModConfigSpec.BooleanValue animals = builder
                .comment("Los animales (terrestres, acuáticos y bichos) de Mo' Creatures aparecen en las dimensiones de " + label + ".")
                .define("spawnAnimals", false);
        ModConfigSpec.BooleanValue monsters = builder
                .comment("Los monstruos de Mo' Creatures aparecen en las dimensiones de " + label + ".")
                .define("spawnMonsters", false);
        builder.pop();
        INTEGRATIONS.add(new Integration(namespace, animals, monsters));
    }

    /** null si la dimensión no es de un mod integrado; si lo es, si ese tipo de criatura está activado en ella. */
    @Nullable
    public static Boolean toggle(ResourceKey<Level> dimension, EntitySpawnType type) {
        String namespace = dimension.identifier().getNamespace();
        for (Integration integration : INTEGRATIONS) {
            if (integration.namespace().equals(namespace)) {
                return type == EntitySpawnType.MONSTER ? integration.monsters().get() : integration.animals().get();
            }
        }
        return null;
    }
}
