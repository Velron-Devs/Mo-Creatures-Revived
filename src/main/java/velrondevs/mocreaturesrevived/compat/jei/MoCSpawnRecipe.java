package velrondevs.mocreaturesrevived.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Página de aparición de una criatura.
 *
 * @param id        id de la entidad
 * @param name      nombre de la criatura
 * @param entity    instancia de cliente solo para dibujarla (null si no se pudo crear)
 * @param spawnEgg  huevo generador (puede estar vacío)
 * @param hatchEggs huevos de los que nace
 * @param text      reglas de aparición
 */
record MoCSpawnRecipe(Identifier id, Component name, @Nullable LivingEntity entity, ItemStack spawnEgg,
                      List<ItemStack> hatchEggs, List<FormattedText> text) {

    // JEI mete las recetas en conjuntos: desde 26.2 una entidad de cliente sin ID falla al calcular su hashCode
    @Override
    public boolean equals(Object other) {
        return other instanceof MoCSpawnRecipe recipe && this.id.equals(recipe.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
