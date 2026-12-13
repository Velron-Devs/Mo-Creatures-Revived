package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.client.MoCClientFX;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/**
 * Caballo monstruo. Variantes: 23 no muerto, 24 unicornio no muerto, 25 pegaso no muerto,
 * 26 esqueleto, 27 unicornio esqueleto, 28 pegaso esqueleto, 32 murciélago, 38 pesadilla.
 */
public class MoCEntityHorseMob extends MoCEntityMob {

    public int mouthCounter;
    public int textCounter;
    public int standCounter;
    public int tailCounter;
    public int eatingCounter;
    public int wingFlapCounter;

    public MoCEntityHorseMob(EntityType<? extends MoCEntityHorseMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public void selectType() {
        if (this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
            setTypeMoC(38);
        } else if (getTypeMoC() == 0) {
            int j = this.random.nextInt(100);
            if (j <= 40) {
                setTypeMoC(23); // no muerto
            } else if (j <= 80) {
                setTypeMoC(26); // esqueleto
            } else {
                setTypeMoC(32); // murciélago
            }
        }
    }

    @Override
    public boolean fireImmune() {
        return getTypeMoC() == 38 || super.fireImmune();
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/" + textureName());
    }

    private String textureName() {
        switch (getTypeMoC()) {
            case 26:
                return "horseskeleton.png";
            case 32:
                return "horsebat.png";
            case 38:
                if (!MoCConfig.getAnimateTextures()) {
                    return "horsenightmare1.png";
                }
                this.textCounter++;
                if (this.textCounter < 10 || this.textCounter > 59) {
                    this.textCounter = 10;
                }
                return "horsenightmare" + firstDigit(this.textCounter) + ".png";
            case 23:
                if (!MoCConfig.getAnimateTextures()) {
                    return "horseundead.png";
                }
                if (this.random.nextInt(3) == 0) {
                    this.textCounter++;
                }
                if (this.textCounter < 10 || this.textCounter > 79) {
                    this.textCounter = 10;
                }
                return "horseundead" + firstDigit(getEdad() / 100) + firstDigit(this.textCounter) + ".png";
            default:
                return "horseundead.png";
        }
    }

    private static char firstDigit(int number) {
        return String.valueOf(number).charAt(0);
    }

    @Override
    protected SoundEvent getDeathSound() {
        openMouth();
        return MoCSounds.ENTITY_HORSE_DEATH_UNDEAD.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        stand();
        return MoCSounds.ENTITY_HORSE_HURT_UNDEAD.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        if (this.random.nextInt(10) == 0) {
            stand();
        }
        return MoCSounds.ENTITY_HORSE_AMBIENT_UNDEAD.get();
    }

    public boolean isOnAir() {
        return this.level().isEmptyBlock(BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ()));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
            this.mouthCounter = 0;
        }
        if (this.standCounter > 0 && ++this.standCounter > 20) {
            this.standCounter = 0;
        }
        if (this.tailCounter > 0 && ++this.tailCounter > 8) {
            this.tailCounter = 0;
        }
        if (this.eatingCounter > 0 && ++this.eatingCounter > 50) {
            this.eatingCounter = 0;
        }
        if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
            this.wingFlapCounter = 0;
        }
    }

    @Override
    public boolean isFlyer() {
        int type = getTypeMoC();
        return type == 25 || type == 32 || type == 28;
    }

    /** Con cuerno: se dibuja y embiste. */
    public boolean isUnicorned() {
        int type = getTypeMoC();
        return type == 24 || type == 27 || type == 32;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (isOnAir() && isFlyer() && this.random.nextInt(5) == 0) {
            this.wingFlapCounter = 1;
        }

        if (this.random.nextInt(200) == 0) {
            moveTail();
        }

        if (!isOnAir() && !this.isVehicle() && this.random.nextInt(250) == 0) {
            stand();
        }

        if (this.level().isClientSide()) {
            if (getTypeMoC() == 38 && this.random.nextInt(50) == 0) {
                LavaFX();
            }
            if (getTypeMoC() == 23 && this.random.nextInt(50) == 0) {
                UndeadFX();
            }
        } else {
            if (isFlyer() && this.random.nextInt(500) == 0) {
                wingFlap();
            }
            if (!isOnAir() && !this.isVehicle() && this.random.nextInt(300) == 0) {
                setEating();
            }
            if (!this.isVehicle() && this.random.nextInt(100) == 0) {
                MoCTools.findMobRider(this);
            }
        }
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    private void setEating() {
        this.eatingCounter = 1;
    }

    private void stand() {
        this.standCounter = 1;
    }

    public void wingFlap() {
        this.wingFlapCounter = 1;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        MoCEntityHelper.dropDefault(this, level, source, getDropItemMoC(level));
    }

    private Item getDropItemMoC(ServerLevel level) {
        int type = getTypeMoC();
        boolean flag = this.random.nextInt(100) < MoCConfig.rareItemDropChance;
        if (type == 32 && MoCConfig.rareItemDropChance < 25) {
            flag = this.random.nextInt(100) < 25;
        }

        if (flag && (type == 36 || (type >= 50 && type < 60))) { // unicornio
            return MoCItems.unicornhorn.get();
        }
        if (type == 38 && flag && level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) { // pesadilla
            return MoCItems.heartfire.get();
        }
        if (type == 32 && flag) { // murciélago
            return MoCItems.heartdarkness.get();
        }
        if (type == 26) { // esqueleto
            return Items.BONE;
        }
        if (type == 23 || type == 24 || type == 25) {
            return flag ? MoCItems.heartundead.get() : Items.ROTTEN_FLESH;
        }
        if (type == 21 || type == 22) {
            return Items.GHAST_TEAR;
        }
        return Items.LEATHER;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (target instanceof Player && !shouldAttackPlayers()) {
            return false;
        }
        if (this.onGround() && !isOnAir()) {
            stand();
        }
        openMouth();
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_HORSE_MAD.get());
        return super.doHurtTarget(serverLevel, target);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);

        int type = getTypeMoC();
        if (type == 23 || type == 24 || type == 25) {
            MoCTools.spawnSlimes(this.level(), this);
        }
    }

    /** Las variantes no muertas (23-25) se comportan como no muertos. */
    private boolean isUndeadMoC() {
        int type = getTypeMoC();
        return type == 23 || type == 24 || type == 25;
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return isUndeadMoC() || super.isInvertedHealAndHarm();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (isUndeadMoC() && (effect.is(MobEffects.POISON) || effect.is(MobEffects.REGENERATION))) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    // El atributo "no muerto" depende de la variante y las etiquetas no: el castigo se suma aquí.
    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (isUndeadMoC() && source.getDirectEntity() instanceof LivingEntity attacker) {
            Holder<Enchantment> smite = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.SMITE);
            amount += 2.5F * EnchantmentHelper.getItemEnchantmentLevel(smite, attacker.getMainHandItem());
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }

    @Override
    public int maxFlyingHeight() {
        return 10;
    }

    @Override
    public int minFlyingHeight() {
        return 1;
    }

    public double getMountedYOffset() {
        return (this.getBbHeight() * 0.75D) - 0.1D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        MoCEntityHelper.positionRider(this, passenger, getMountedYOffset(), 0.4D, callback);
        passenger.setYRot(this.getYRot());
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        if (this.getY() < 50D && !this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) {
            setTypeMoC(32);
        }
        return super.checkSpawnRules(level, reason);
    }

    public void UndeadFX() {
        MoCClientFX.UndeadFX(this);
    }

    public void LavaFX() {
        MoCClientFX.LavaFX(this);
    }
}
