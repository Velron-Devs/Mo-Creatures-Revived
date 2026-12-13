package velrondevs.mocreaturesrevived.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Un objeto que suelta una criatura.
 *
 * @param mobName    nombre de la criatura
 * @param mobEgg     huevo que la representa (puede estar vacío)
 * @param item       objeto
 * @param count      cantidad
 * @param chance     probabilidad
 * @param conditions condiciones
 */
record MoCDropRecipe(Component mobName, ItemStack mobEgg, ItemStack item, Component count, Component chance,
                     List<FormattedText> conditions) {
}
