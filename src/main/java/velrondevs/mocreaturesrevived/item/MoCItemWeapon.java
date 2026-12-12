package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.List;

public class MoCItemWeapon extends MoCItem {

    private final Tier material;
    private final int specialWeaponType;
    private final boolean breakable;

    public MoCItemWeapon(Tier material, Item.Properties properties) {
        this(material, 0, false, properties);
    }

    /**
     * @param damageType 0 = normal, 1 = veneno, 2 = lentitud, 3 = fuego, 4 = confusión, 5 = ceguera
     */
    public MoCItemWeapon(Tier material, int damageType, boolean fragile, Item.Properties properties) {
        super(properties
                .durability(material.getUses())
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 4.0D + material.getAttackDamageBonus(),
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build())
                .component(DataComponents.TOOL, new Tool(List.of(
                        Tool.Rule.minesAndDrops(List.of(Blocks.COBWEB), 15.0F),
                        Tool.Rule.overrideSpeed(BlockTags.SWORD_EFFICIENT, 1.5F)), 1.0F, 2)));
        this.material = material;
        this.specialWeaponType = damageType;
        this.breakable = fragile;
    }

    static void applySpecialEffect(int type, LivingEntity target) {
        int potionTime = 100;
        switch (type) {
            case 1 -> target.addEffect(new MobEffectInstance(MobEffects.POISON, potionTime, 0));
            case 2 -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, potionTime, 0));
            case 3 -> target.igniteForSeconds(10);
            case 4 -> target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, potionTime, 0));
            case 5 -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, potionTime, 0));
            default -> {
            }
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        applySpecialEffect(this.specialWeaponType, target);
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(this.breakable ? 10 : 1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    /** En 1.12 cualquier ítem con la acción de bloqueo paraba golpes. */
    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return itemAbility == ItemAbilities.SHIELD_BLOCK;
    }

    @Override
    public int getEnchantmentValue() {
        return this.material.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return this.material.getRepairIngredient().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }
}
