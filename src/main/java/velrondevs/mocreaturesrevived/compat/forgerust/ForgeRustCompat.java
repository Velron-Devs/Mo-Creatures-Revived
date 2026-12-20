package velrondevs.mocreaturesrevived.compat.forgerust;

import net.minecraft.client.model.geom.ModelPart;

import java.util.List;
import java.util.Map;

/**
 * ForgeRust compacta la lista de cubos en el constructor de ModelPart: cambia una lista vacía por List.of(), así que
 * lo que se añada después a la original no se dibuja y las criaturas salen invisibles. Por eso el ModelPart se crea
 * con las cajas ya puestas. Esta clase solo se carga si ForgeRust está instalado.
 */
public final class ForgeRustCompat {

    private ForgeRustCompat() {
    }

    public static ModelPart createPart(List<ModelPart.Cube> cubes) {
        return new ModelPart(List.copyOf(cubes), Map.of());
    }
}
