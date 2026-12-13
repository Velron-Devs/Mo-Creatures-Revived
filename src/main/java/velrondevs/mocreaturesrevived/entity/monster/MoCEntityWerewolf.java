package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;
import java.util.Locale;

public class MoCEntityWerewolf extends MoCEntityMob {

    private boolean transforming;
    private int tcounter;
    private int textCounter;
    private static final EntityDataAccessor<Boolean> IS_HUMAN = SynchedEntityData.defineId(MoCEntityWerewolf.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_HUNCHED = SynchedEntityData.defineId(MoCEntityWerewolf.class, EntityDataSerializers.BOOLEAN);

    public MoCEntityWerewolf(EntityType<? extends MoCEntityWerewolf> type, Level level) {
        super(type, level);
        this.transforming = false;
        this.tcounter = 0;
        setHumanForm(true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_HUMAN, false);
        builder.define(IS_HUNCHED, false);
    }

    @Override
    public void setHealth(float health) {
        if (this.getIsHumanForm() && health > 15F) {
            health = 15F;
        }
        super.setHealth(health);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int k = this.random.nextInt(100);
            if (k <= 28) {
                setTypeMoC(1);
            } else if (k <= 56) {
                setTypeMoC(2);
            } else if (k <= 85) {
                setTypeMoC(3);
            } else {
                setTypeMoC(4);
            }
        }
    }

    @Override
    public boolean fireImmune() {
        return getTypeMoC() == 4 || super.fireImmune();
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/" + textureName());
    }

    private String textureName() {
        if (this.getIsHumanForm()) {
            return "wereblank.png";
        }

        switch (getTypeMoC()) {
            case 1:
                return "wolfblack.png";
            case 3:
                return "wolftimber.png";
            case 4:
                if (!MoCConfig.getAnimateTextures()) {
                    return "wolffire1.png";
                }
                this.textCounter++;
                if (this.textCounter < 10 || this.textCounter > 39) {
                    this.textCounter = 10;
                }
                return "wolffire" + (this.textCounter / 10) + ".png";
            default:
                return "wolfbrown.png";
        }
    }

    public boolean getIsHumanForm() {
        return this.entityData.get(IS_HUMAN);
    }

    public void setHumanForm(boolean flag) {
        this.entityData.set(IS_HUMAN, flag);
    }

    public boolean getIsHunched() {
        return this.entityData.get(IS_HUNCHED);
    }

    public void setHunched(boolean flag) {
        this.entityData.set(IS_HUNCHED, flag);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (getIsHumanForm()) {
            setTarget(null);
            return false;
        }
        if (getTypeMoC() == 4) {
            target.igniteForSeconds(10);
        }
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!getIsHumanForm() && source.getEntity() instanceof Player player) {
            ItemStack stack = player.getMainHandItem();
            if (!stack.isEmpty()) {
                amount = silverDamage(stack);
            }
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    /** Los hombres lobo solo sufren de verdad con la plata. */
    private float silverDamage(ItemStack stack) {
        float damage = 1F;
        if (stack.is(MoCItems.silversword.get())) {
            damage = 10F;
        }
        boolean silverName = stack.getItem().getDescriptionId().toLowerCase(Locale.ROOT).contains("silver");
        boolean silver = silverName || isSilverMaterial(stack);
        if (stack.is(ItemTags.SWORDS)) {
            if (silver) {
                damage = materialBonus(stack, 3.0F) * 3F;
            }
        } else if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.HOES)) {
            // el original convertía la herramienta en espada y fallaba
            if (silver) {
                damage = materialBonus(stack, 1.0F) * 2F;
            }
        } else if (silverName) {
            damage = 6F;
        }
        return damage;
    }

    /** El material de reparación indica de qué está hecha la herramienta. */
    private static boolean isSilverMaterial(ItemStack stack) {
        Repairable repairable = stack.get(DataComponents.REPAIRABLE);
        return repairable != null && repairable.items().unwrapKey()
                .map(tag -> tag.location().getPath().contains("silver")).orElse(false);
    }

    /**
     * Daño que aporta el material: los objetos ya no guardan su nivel, así que se saca del daño de
     * ataque del objeto menos la base de su forma.
     */
    private static float materialBonus(ItemStack stack, float base) {
        double attack = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .compute(Attributes.ATTACK_DAMAGE, 0.0D, EquipmentSlot.MAINHAND);
        return Math.max(0.0F, (float) attack - base);
    }

    @Override
    public boolean shouldAttackPlayers() {
        return !getIsHumanForm() && super.shouldAttackPlayers();
    }

    // El original soltaba dos objetos al azar según la forma.
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        for (int i = 0; i < 2; i++) {
            MoCTools.spawnAtLocation(this, getDropItemMoC());
        }
    }

    private Item getDropItemMoC() {
        int i = this.random.nextInt(12);
        if (getIsHumanForm()) {
            return switch (i) {
                case 0 -> Items.WOODEN_SHOVEL;
                case 1 -> Items.WOODEN_AXE;
                case 2 -> Items.WOODEN_SWORD;
                case 3 -> Items.WOODEN_HOE;
                case 4 -> Items.WOODEN_PICKAXE;
                default -> Items.STICK;
            };
        }
        return switch (i) {
            case 0 -> Items.IRON_HOE;
            case 1 -> Items.IRON_SHOVEL;
            case 2 -> Items.IRON_AXE;
            case 3 -> Items.IRON_PICKAXE;
            case 4 -> Items.IRON_SWORD;
            case 5 -> Items.STONE_HOE;
            case 6 -> Items.STONE_SHOVEL;
            case 7 -> Items.STONE_AXE;
            case 8 -> Items.STONE_PICKAXE;
            case 9 -> Items.STONE_SWORD;
            default -> Items.GOLDEN_APPLE;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (getIsHumanForm()) {
            return MoCSounds.ENTITY_WEREWOLF_DEATH_HUMAN.get();
        }
        return MoCSounds.ENTITY_WEREWOLF_DEATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        if (getIsHumanForm()) {
            return this.transforming ? null : MoCSounds.ENTITY_WEREWOLF_HURT_HUMAN.get();
        }
        return MoCSounds.ENTITY_WEREWOLF_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (getIsHumanForm()) {
            return MoCSounds.ENTITY_WEREWOLF_AMBIENT_HUMAN.get();
        }
        return MoCSounds.ENTITY_WEREWOLF_AMBIENT.get();
    }

    public boolean IsNight() {
        return !this.level().isBrightOutside();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            return;
        }
        if (((IsNight() && getIsHumanForm()) || (!IsNight() && !getIsHumanForm())) && this.random.nextInt(250) == 0) {
            this.transforming = true;
        }
        if (getIsHumanForm() && this.getTarget() != null) {
            setTarget(null);
        }
        if (this.getTarget() != null && !getIsHumanForm()) {
            setHunched(this.distanceToSqr(this.getTarget()) > 12D);
        }

        if (this.transforming && this.random.nextInt(3) == 0) {
            this.tcounter++;
            if ((this.tcounter % 2) == 0) {
                this.setPos(this.getX() + 0.3D, this.getY() + this.tcounter / 30, this.getZ());
                hurt(this.damageSources().mobAttack(this), 1);
            }
            if ((this.tcounter % 2) != 0) {
                this.setPos(this.getX() - 0.3D, this.getY(), this.getZ());
            }
            if (this.tcounter == 10) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_WEREWOLF_TRANSFORM.get());
            }
            if (this.tcounter > 30) {
                Transform();
                this.tcounter = 0;
                this.transforming = false;
            }
        }
        // para que no desaparezca tan a menudo
        if (this.random.nextInt(300) == 0) {
            this.noActionTime -= 100 * this.level().getDifficulty().getId();
            if (this.noActionTime < 0) {
                this.noActionTime = 0;
            }
        }
    }

    private void Transform() {
        if (this.deathTime > 0 || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        int i = Mth.floor(this.getX());
        int j = Mth.floor(this.getBoundingBox().minY) + 1;
        int k = Mth.floor(this.getZ());
        float f = 0.1F;
        for (int l = 0; l < 30; l++) {
            double d = i + this.random.nextFloat();
            double d1 = j + this.random.nextFloat();
            double d2 = k + this.random.nextFloat();
            double d3 = d - i;
            double d4 = d1 - j;
            double d5 = d2 - k;
            double d6 = Math.sqrt((d3 * d3) + (d4 * d4) + (d5 * d5));
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = 0.5D / ((d6 / f) + 0.1D);
            d7 *= (this.random.nextFloat() * this.random.nextFloat()) + 0.3F;
            d3 *= d7;
            d4 *= d7;
            d5 *= d7;
            // con cantidad 0 los "deltas" son la velocidad de la partícula
            server.sendParticles(ParticleTypes.POOF, (d + i) / 2D, (d1 + j) / 2D, (d2 + k) / 2D, 0, d3, d4, d5, 1.0D);
        }

        if (getIsHumanForm()) {
            setHumanForm(false);
            this.setHealth(40);
            this.transforming = false;
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.5D);
        } else {
            setHumanForm(true);
            this.setHealth(15);
            this.transforming = false;
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25D);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setHumanForm(tag.getBooleanOr("HumanForm", false));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("HumanForm", getIsHumanForm());
    }

    @Override
    public float getSpeed() {
        if (getIsHumanForm()) {
            return 0.1F;
        }
        return getIsHunched() ? 0.35F : 0.2F;
    }
}
