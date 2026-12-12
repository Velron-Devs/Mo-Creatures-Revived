package velrondevs.mocreaturesrevived.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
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
record MoCSpawnRecipe(ResourceLocation id, Component name, @Nullable LivingEntity entity, ItemStack spawnEgg,
                      List<ItemStack> hatchEggs, List<FormattedText> text) {
}
