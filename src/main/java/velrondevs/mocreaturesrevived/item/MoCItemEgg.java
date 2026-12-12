package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.registry.MoCDataComponents;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MoCItemEgg extends MoCItem {

    /** Variantes de huevo que aparecen en la pestaña creativa (y necesitan nombre en el idioma). */
    public static final List<Integer> EGG_TYPES = createEggTypes();

    public MoCItemEgg(Item.Properties properties) {
        super(properties);
    }

    private static List<Integer> createEggTypes() {
        List<Integer> types = new ArrayList<>();
        addRange(types, 0, 9); // fishy
        addRange(types, 80, 86); // peces pequeños
        addRange(types, 70, 72); // peces medianos
        types.add(90); // piraña
        types.add(11); // tiburón
        addRange(types, 21, 27); // serpientes
        types.add(30); // avestruz
        types.add(31); // huevo de avestruz robado
        types.add(33); // komodo
        addRange(types, 41, 45); // escorpiones
        addRange(types, 50, 64); // wyverns y mantícoras
        return Collections.unmodifiableList(types);
    }

    private static void addRange(List<Integer> types, int from, int to) {
        for (int i = from; i <= to; i++) {
            types.add(i);
        }
    }

    public static int getEggType(ItemStack stack) {
        return stack.getOrDefault(MoCDataComponents.EGG_TYPE.get(), 0);
    }

    /** Un huevo del tipo indicado (equivale a new ItemStack(mocegg, 1, tipo)). */
    public static ItemStack stackOf(int eggType) {
        ItemStack stack = new ItemStack(MoCItems.mocegg.get());
        stack.set(MoCDataComponents.EGG_TYPE.get(), eggType);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int type = getEggType(stack);
        stack.shrink(1);
        if (!level.isClientSide && player.onGround()) {
            if (type == 30) {
                type = 31; // un huevo de avestruz colocado pasa a ser robado
            }
            MoCEntityEgg egg = MoCEntityTypes.EGG.get().create(level);
            egg.setEggType(type);
            egg.setPos(player.getX(), player.getY(), player.getZ());
            level.addFreshEntity(egg);
            egg.setDeltaMovement(egg.getDeltaMovement().add(
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F,
                    level.random.nextFloat() * 0.05F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 0.3F));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return getDescriptionId() + "." + getEggType(stack);
    }
}
