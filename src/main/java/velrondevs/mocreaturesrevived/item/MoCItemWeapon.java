package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Optional;

public class MoCItemWeapon extends MoCItem {

    private final int specialWeaponType;

    public MoCItemWeapon(ToolMaterial material, Item.Properties properties) {
        this(material, 0, false, properties);
    }

    /**
     * @param damageType 0 = normal, 1 = veneno, 2 = lentitud, 3 = fuego, 4 = confusión, 5 = ceguera
     */
    public MoCItemWeapon(ToolMaterial material, int damageType, boolean fragile, Item.Properties properties) {
        super(properties
                .durability(material.durability())
                .enchantable(material.enchantmentValue())
                .repairable(material.repairItems())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 4.0D + material.attackDamageBonus(),
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build())
                .component(DataComponents.WEAPON, new Weapon(fragile ? 10 : 1))
                .component(DataComponents.TOOL, new Tool(List.of(
                        Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                        Tool.Rule.overrideSpeed(BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK)
                                .getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F)), 1.0F, 2, true))
                // en 1.12 cualquier ítem con la acción de bloqueo paraba los golpes de frente
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(0.0F, 1.0F,
                        List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                        new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                        Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                        Optional.empty(), Optional.empty())));
        this.specialWeaponType = damageType;
    }

    static void applySpecialEffect(int type, LivingEntity target) {
        int potionTime = 100;
        switch (type) {
            case 1 -> target.addEffect(new MobEffectInstance(MobEffects.POISON, potionTime, 0));
            case 2 -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, potionTime, 0));
            case 3 -> target.igniteForSeconds(10);
            case 4 -> target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, potionTime, 0));
            case 5 -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, potionTime, 0));
            default -> {
            }
        }
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        applySpecialEffect(this.specialWeaponType, target);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }
}
