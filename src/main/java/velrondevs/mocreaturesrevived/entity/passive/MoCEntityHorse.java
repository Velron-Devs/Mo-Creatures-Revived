package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import com.mojang.serialization.Codec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.client.MoCClientFX;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHeart;
import velrondevs.mocreaturesrevived.network.message.MoCMessageVanish;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/**
 * Caballos. Variantes: 1-9 comunes, 11-13 y 16-17 razas puras, 21-22 fantasma, 23-25 no muertos,
 * 26-28 esqueleto, 30 bicho, 32 murciélago, 36 unicornio, 38 pesadilla, 39 pegaso, 40 pegaso negro,
 * 45-59 hadas, 60 cebra, 61 cebrallo, 65 burro, 66 mula, 67 cebrasno.
 */
public class MoCEntityHorse extends MoCEntityTameableAnimal {

    private int gestationCounter;
    private int countEating;
    private int textCounter;
    private int fCounter;
    public int shuffleCounter;
    public int wingFlapCounter;
    private float transFloat = 0.2F;

    public MoCAnimalChest localchest;
    public boolean eatenpumpkin;
    private boolean hasReproduced;
    private int nightmareInt;
    public int mouthCounter;
    public int standCounter;
    public int tailCounter;
    public int vanishCounter;
    public int sprintCounter;
    public int transformType;
    public int transformCounter;
    protected EntityAIWanderMoC2 wander;
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityHorse.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(MoCEntityHorse.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(MoCEntityHorse.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BRED = SynchedEntityData.defineId(MoCEntityHorse.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARMOR_TYPE = SynchedEntityData.defineId(MoCEntityHorse.class, EntityDataSerializers.INT);

    /** Cruces de la tabla genética: {padre, madre, cría}. */
    private static final int[][] GENETICS = {
            {1, 2, 6}, {1, 3, 2}, {1, 4, 7}, {1, 5, 9}, {1, 7, 12}, {1, 8, 7}, {1, 9, 13}, {1, 11, 12}, {1, 12, 13},
            {1, 17, 16}, {2, 4, 3}, {2, 5, 4}, {2, 7, 8}, {2, 8, 3}, {2, 12, 6}, {2, 16, 13}, {2, 17, 12}, {3, 4, 8},
            {3, 5, 8}, {3, 6, 2}, {3, 7, 11}, {3, 9, 8}, {3, 12, 11}, {3, 16, 11}, {3, 17, 11}, {4, 6, 3}, {4, 7, 8},
            {4, 9, 7}, {4, 11, 7}, {4, 12, 7}, {4, 13, 7}, {4, 16, 13}, {4, 17, 5}, {5, 6, 4}, {5, 7, 4}, {5, 8, 4},
            {5, 11, 17}, {5, 12, 13}, {5, 13, 16}, {5, 16, 17}, {6, 8, 2}, {6, 17, 7}, {7, 16, 13}, {8, 11, 7},
            {8, 12, 7}, {8, 13, 7}, {8, 16, 7}, {8, 17, 7}, {9, 16, 13}, {11, 16, 13}, {11, 17, 7}, {12, 16, 13},
            {13, 17, 9}};

    public MoCEntityHorse(EntityType<? extends MoCEntityHorse> type, Level level) {
        super(type, level);
        this.gestationCounter = 0;
        this.eatenpumpkin = false;
        this.nightmareInt = 0;
        setEdad(50);
        setIsChested(false);

        if (!level.isClientSide()) {
            setAdult(this.random.nextInt(5) != 0);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(4, this.wander = new EntityAIWanderMoC2(this, 1.0D, 80));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RIDEABLE, false); // montura puesta
        builder.define(SITTING, false);
        builder.define(CHESTED, false);
        builder.define(BRED, false);
        builder.define(ARMOR_TYPE, 0);
    }

    @Override
    public int getArmorType() {
        return this.entityData.get(ARMOR_TYPE);
    }

    @Override
    public void setArmorType(int i) {
        this.entityData.set(ARMOR_TYPE, i);
    }

    public boolean getIsChested() {
        return this.entityData.get(CHESTED);
    }

    public void setIsChested(boolean flag) {
        this.entityData.set(CHESTED, flag);
    }

    @Override
    public boolean getIsSitting() {
        return this.entityData.get(SITTING);
    }

    public void setSitting(boolean flag) {
        this.entityData.set(SITTING, flag);
    }

    public boolean getHasBred() {
        return this.entityData.get(BRED);
    }

    public void setBred(boolean flag) {
        this.entityData.set(BRED, flag);
    }

    @Override
    public boolean getIsRideable() {
        return this.entityData.get(RIDEABLE);
    }

    @Override
    public void setRideable(boolean flag) {
        this.entityData.set(RIDEABLE, flag);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        Entity entity = source.getEntity();
        if (this.isVehicle() && entity == this.getVehicle()) {
            return false;
        }
        if (entity instanceof Wolf wolf) {
            wolf.setTarget(null);
            return false;
        }
        amount = amount - (getArmorType() + 2);
        if (amount < 0F) {
            amount = 0F;
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public boolean isPickable() {
        return !this.isVehicle() && super.isPickable();
    }

    @Override
    public boolean checkSpawningBiome() {
        BlockPos pos = this.blockPosition();
        Holder<Biome> biome = this.level().getBiome(pos);

        if (biome.is(Tags.Biomes.IS_PLAINS) && this.random.nextInt(3) == 0) {
            setTypeMoC(60); // cebra
        }
        if (biome.is(Tags.Biomes.IS_SANDY)) {
            setTypeMoC(60); // cebra
        }

        // en las praderas solo aparecen caballos normales, nada de cebras
        if (biome.unwrapKey().map(key -> key.identifier().getPath().contains("prairie")).orElse(false)) {
            setTypeMoC(this.random.nextInt(5) + 1);
        }
        return true;
    }

    /**
     * Componentes del color de las partículas.
     *
     * @param sColor 1 rojo, 2 verde, 3 azul
     * @param typeInt variante del caballo
     */
    public float colorFX(int sColor, int typeInt) {
        int rgb = switch (typeInt) {
            case 48 -> rgb(179, 160, 22); // amarillo
            case 49 -> rgb(147, 90, 195); // morado
            case 51 -> rgb(30, 144, 255); // azul
            case 52 -> rgb(255, 105, 180); // rosa
            case 53 -> rgb(188, 238, 104); // verde claro
            case 54 -> rgb(110, 123, 139); // hada negra
            case 55 -> rgb(194, 29, 34); // hada roja
            case 56 -> rgb(63, 45, 255); // hada azul oscuro
            case 57 -> rgb(69, 146, 145); // cian
            case 58 -> rgb(90, 136, 43); // verde
            case 59 -> rgb(218, 40, 0); // naranja
            case 23, 24, 25 -> rgb(60, 179, 112); // no muertos
            case 40 -> rgb(139, 0, 0); // pegaso negro
            default -> rgb(255, 236, 139); // dorado claro
        };
        int shift = sColor == 1 ? 16 : sColor == 2 ? 8 : 0;
        return ((rgb >> shift) & 255) / 256F;
    }

    private static int rgb(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    /** Hace desaparecer el caballo sin efectos. */
    public void dissapearHorse() {
        if (!this.level().isClientSide()) {
            this.discardForcedMoC();
        }
    }

    private void drinkingHorse() {
        openMouth();
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_DRINKING.get());
    }

    /** Suelta la armadura si la tiene. */
    @Override
    public void dropArmor() {
        if (this.level().isClientSide()) {
            return;
        }
        int i = getArmorType();
        if (i != 0) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
        }

        Item armor = switch (i) {
            case 1 -> Items.IRON_HORSE_ARMOR;
            case 2 -> Items.GOLDEN_HORSE_ARMOR;
            case 3 -> Items.DIAMOND_HORSE_ARMOR;
            case 4 -> MoCItems.horsearmorcrystal.get();
            default -> null;
        };
        if (armor != null) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(armor));
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
        }
        setArmorType(0);
    }

    /** Suelta el cofre si el caballo lleva alforjas. */
    public void dropBags() {
        if (!isBagger() || !getIsChested() || this.level().isClientSide()) {
            return;
        }

        ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.CHEST));
        float f = 0.05F;
        item.setDeltaMovement((float) this.random.nextGaussian() * f, ((float) this.random.nextGaussian() * f) + 0.2F,
                (float) this.random.nextGaussian() * f);
        this.level().addFreshEntity(item);
        setIsChested(false);
    }

    private void eatingHorse() {
        openMouth();
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        if (isFlyer() || isFloater()) {
            return false;
        }

        float damage = (float) (Math.ceil(distance - 3F) / 2F);
        if (this.level().isClientSide() || damage <= 0) {
            return false;
        }
        if (getTypeMoC() >= 10) {
            damage /= 2;
        }
        if (damage > 1F) {
            this.hurt(source, damage);
        }
        if (this.isVehicle() && damage > 1F) {
            for (Entity entity : this.getIndirectPassengers()) {
                entity.hurt(source, damage);
            }
        }
        BlockPos pos = BlockPos.containing(this.getX(), this.getY() - 0.2D, this.getZ());
        BlockState state = this.level().getBlockState(pos);
        if (!state.isAir() && !this.isSilent()) {
            SoundType soundType = state.getSoundType(this.level(), pos, this);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), soundType.getStepSound(), this.getSoundSource(),
                    soundType.getVolume() * 0.5F, soundType.getPitch() * 0.75F);
        }
        return true;
    }

    public int getInventorySize() {
        if (getTypeMoC() == 40) {
            return 18;
        } else if (getTypeMoC() > 64) {
            return 27;
        }
        return 9;
    }

    @Override
    public double getCustomJump() {
        int type = getTypeMoC();
        if (type < 6) { // nivel 1
            return 0.35D;
        } else if (type < 11) { // nivel 2
            return 0.40D;
        } else if (type < 16) { // nivel 3
            return 0.45D;
        } else if (type < 21) { // nivel 4
            return 0.50D;
        } else if (type > 20 && type < 26) { // fantasma y no muerto
            return 0.45D;
        } else if (type > 25 && type < 30) { // esqueleto
            return 0.5D;
        } else if (type >= 30 && type < 40) { // mágicos
            return 0.55D;
        } else if (type >= 40 && type < 60) { // pegaso negro y hadas
            return 0.6D;
        } else if (type >= 60) { // burros, cebras y similares
            return 0.4D;
        }
        return 0.35D;
    }

    @Override
    public double getCustomSpeed() {
        int type = getTypeMoC();
        double speed = 0.8D;
        if (type < 6) { // nivel 1
            speed = 0.9D;
        } else if (type < 11) { // nivel 2
            speed = 1.0D;
        } else if (type < 16) { // nivel 3
            speed = 1.1D;
        } else if (type < 21 && type > 15) { // nivel 4
            speed = 1.2D;
        } else if (type > 20 && type < 26) { // fantasma y no muerto
            speed = 0.8D;
        } else if (type > 25 && type < 30) { // esqueleto
            speed = 1.0D;
        } else if (type > 30 && type < 40) { // mágicos
            speed = 1.2D;
        } else if (type >= 40 && type < 60) { // pegaso negro y hadas
            speed = 1.3D;
        } else if (type == 60 || type == 61) { // cebra y cebrallo
            speed = 1.1D;
        } else if (type == 65) { // burro
            speed = 0.7D;
        } else if (type > 65) { // mula y cebrasno
            speed = 0.9D;
        }
        if (this.sprintCounter > 0 && this.sprintCounter < 150) {
            speed *= 1.5D;
        }
        if (this.sprintCounter > 150) {
            speed *= 0.5D;
        }
        return speed;
    }

    private boolean isZebraType() {
        return getTypeMoC() == 60 || getTypeMoC() == 61;
    }

    private boolean isDonkeyType() {
        return getTypeMoC() >= 65 && getTypeMoC() <= 67;
    }

    @Override
    protected SoundEvent getDeathSound() {
        openMouth();
        if (this.isUndead()) {
            return MoCSounds.ENTITY_HORSE_DEATH_UNDEAD.get();
        }
        if (this.getIsGhost()) {
            return MoCSounds.ENTITY_HORSE_DEATH_GHOST.get();
        }
        if (isZebraType()) {
            return MoCSounds.ENTITY_HORSE_HURT_ZEBRA.get();
        }
        if (isDonkeyType()) {
            return MoCSounds.ENTITY_HORSE_DEATH_DONKEY.get();
        }
        return MoCSounds.ENTITY_HORSE_DEATH.get();
    }

    @Override
    public boolean renderName() {
        if (getIsGhost() && getEdad() < 10) {
            return false;
        }
        return super.renderName();
    }

    /** Objeto que suelta al morir, según la variante. */
    private Item getDropItemMoC() {
        boolean rare = this.random.nextInt(100) < MoCConfig.rareItemDropChance;
        int type = getTypeMoC();

        if (rare && (type == 36 || (type >= 50 && type < 60))) { // unicornio
            return MoCItems.unicornhorn.get();
        }
        if (type == 39 || type == 40) { // pegasos
            return Items.FEATHER;
        }
        if (type == 38 && rare && this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition())) { // pesadilla
            return MoCItems.heartfire.get();
        }
        if (type == 32 && rare) { // murciélago
            return MoCItems.heartdarkness.get();
        }
        if (type == 26) { // esqueleto
            return Items.BONE;
        }
        if (type == 23 || type == 24 || type == 25) {
            return rare ? MoCItems.heartundead.get() : Items.ROTTEN_FLESH;
        }
        if (type == 21 || type == 22) {
            return Items.GHAST_TEAR;
        }
        return Items.LEATHER;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        MoCPassiveDrops.dropFewItems(this, level, source, getDropItemMoC());
    }

    public boolean getHasReproduced() {
        return this.hasReproduced;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        if (isFlyer() && !this.isVehicle()) {
            wingFlap();
        } else if (this.random.nextInt(3) == 0) {
            stand();
        }
        if (this.isUndead()) {
            return MoCSounds.ENTITY_HORSE_HURT_UNDEAD.get();
        }
        if (this.getIsGhost()) {
            return MoCSounds.ENTITY_HORSE_HURT_GHOST.get();
        }
        if (isZebraType()) {
            return MoCSounds.ENTITY_HORSE_HURT_ZEBRA.get();
        }
        if (isDonkeyType()) {
            return MoCSounds.ENTITY_HORSE_HURT_DONKEY.get();
        }
        return MoCSounds.ENTITY_HORSE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        if (this.random.nextInt(10) == 0 && !isMovementCeased()) {
            stand();
        }
        if (this.isUndead()) {
            return MoCSounds.ENTITY_HORSE_AMBIENT_UNDEAD.get();
        }
        if (this.getIsGhost()) {
            return MoCSounds.ENTITY_HORSE_AMBIENT_GHOST.get();
        }
        if (isZebraType()) {
            return MoCSounds.ENTITY_HORSE_AMBIENT_ZEBRA.get();
        }
        if (isDonkeyType()) {
            return MoCSounds.ENTITY_HORSE_HURT_DONKEY.get();
        }
        return MoCSounds.ENTITY_HORSE_AMBIENT.get();
    }

    /** Sonido al derribar al jinete de una montura sin domesticar. */
    @Override
    protected SoundEvent getAngrySound() {
        openMouth();
        stand();
        if (this.isUndead()) {
            return MoCSounds.ENTITY_HORSE_ANGRY_UNDEAD.get();
        }
        if (this.getIsGhost()) {
            return MoCSounds.ENTITY_HORSE_ANGRY_GHOST.get();
        }
        if (isZebraType()) {
            return MoCSounds.ENTITY_HORSE_HURT_ZEBRA.get();
        }
        if (isDonkeyType()) {
            return MoCSounds.ENTITY_HORSE_HURT_DONKEY.get();
        }
        return MoCSounds.ENTITY_HORSE_MAD.get();
    }

    public float calculateMaxHealth() {
        int type = getTypeMoC();
        if (type < 6) { // nivel 1
            return 25;
        } else if (type < 11) { // nivel 2
            return 30;
        } else if (type > 10 && type < 16) { // nivel 3
            return 35;
        } else if (type > 15 && type < 21) { // nivel 4
            return 40;
        } else if (type > 20 && type < 30) { // fantasma, no muerto y esqueleto
            return 35;
        } else if (type >= 30 && type <= 40) { // mágicos y pegaso negro
            return 50;
        } else if (type > 40 && type < 60) { // hadas
            return 40;
        }
        return 30;
    }

    /** Dificultad de domesticación. */
    @Override
    public int getMaxTemper() {
        if (getTypeMoC() == 60) {
            return 200; // las cebras cuestan más
        }
        return 100;
    }

    public int getNightmareInt() {
        return this.nightmareInt;
    }

    public void setNightmareInt(int i) {
        this.nightmareInt = i;
    }

    public void setReproduced(boolean flag) {
        this.hasReproduced = flag;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    /** Las texturas de los no muertos y las pesadillas están animadas. */
    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 1 -> "horsewhite.png";
            case 2 -> "horsecreamy.png";
            case 3 -> "horsebrown.png";
            case 4 -> "horsedarkbrown.png";
            case 5 -> "horseblack.png";
            case 6 -> "horsebrightcreamy.png";
            case 7 -> "horsespeckled.png";
            case 8 -> "horsepalebrown.png";
            case 9 -> "horsegrey.png";
            case 11 -> "horsepinto.png";
            case 12 -> "horsebrightpinto.png";
            case 13 -> "horsepalespeckles.png";
            case 16 -> "horsespotted.png";
            case 17 -> "horsecow.png";
            case 21 -> "horseghost.png";
            case 22 -> "horseghostb.png";
            case 23 -> "horseundead.png";
            case 24 -> "horseundeadunicorn.png";
            case 25 -> "horseundeadpegasus.png";
            case 26 -> "horseskeleton.png";
            case 27 -> "horseunicornskeleton.png";
            case 28 -> "horsepegasusskeleton.png";
            case 30 -> "horsebug.png";
            case 32 -> "horsebat.png";
            case 36 -> "horseunicorn.png";
            case 38 -> "horsenightmare.png";
            case 39 -> "horsepegasus.png";
            case 40 -> "horsedarkpegasus.png";
            case 48 -> "horsefairyyellow.png";
            case 49 -> "horsefairypurple.png";
            case 50 -> "horsefairywhite.png";
            case 51 -> "horsefairyblue.png";
            case 52 -> "horsefairypink.png";
            case 53 -> "horsefairylightgreen.png";
            case 54 -> "horsefairyblack.png";
            case 55 -> "horsefairyred.png";
            case 56 -> "horsefairydarkblue.png";
            case 57 -> "horsefairycyan.png";
            case 58 -> "horsefairygreen.png";
            case 59 -> "horsefairyorange.png";
            case 60 -> "horsezebra.png";
            case 61 -> "horsezorse.png";
            case 65 -> "horsedonkey.png";
            case 66 -> "horsemule.png";
            case 67 -> "horsezonky.png";
            default -> "horsebug.png";
        };

        if ((isArmored() || isMagicHorse()) && getArmorType() > 0) {
            String armorTex = switch (getArmorType()) {
                case 1 -> "metal.png";
                case 2 -> "gold.png";
                case 3 -> "diamond.png";
                case 4 -> "crystaline.png";
                default -> "";
            };
            return texture(name.replace(".png", armorTex));
        }

        if (this.isUndead() && this.getTypeMoC() < 26) {
            String baseTex = "horseundead";
            int max = 79;
            if (this.getTypeMoC() == 25) { // pegaso no muerto
                baseTex = "horseundeadpegasus";
            }
            if (this.getTypeMoC() == 24) { // unicornio no muerto: una animación menos
                baseTex = "horseundeadunicorn";
                max = 69;
            }

            String iteratorTex = "1";
            if (MoCConfig.animateTextures) {
                if (this.random.nextInt(3) == 0) {
                    this.textCounter++;
                }
                if (this.textCounter < 10 || this.textCounter > max) {
                    this.textCounter = 10;
                }
                iteratorTex = String.valueOf(this.textCounter).substring(0, 1);
            }

            String decayTex = String.valueOf(getEdad() / 100).substring(0, 1);
            return texture(baseTex + decayTex + iteratorTex + ".png");
        }

        // con las animaciones desactivadas, textura plana
        if (!MoCConfig.animateTextures) {
            return texture(name);
        }

        if (this.isNightmare()) {
            this.textCounter++;
            if (this.textCounter < 10 || this.textCounter > 59) {
                this.textCounter = 10;
            }
            return texture("horsenightmare" + String.valueOf(this.textCounter).substring(0, 1) + ".png");
        }

        if (this.transformCounter != 0 && this.transformType != 0) {
            String newText = switch (this.transformType) {
                case 24 -> "horseundeadunicorn.png";
                case 25 -> "horseundeadpegasus.png";
                case 32 -> "horsebat.png";
                case 36 -> "horseunicorn.png";
                case 38 -> "horsenightmare1.png";
                case 39 -> "horsepegasus.png";
                case 40 -> "horseblackpegasus.png";
                case 48 -> "horsefairyyellow.png";
                case 49 -> "horsefairypurple.png";
                case 50 -> "horsefairywhite.png";
                case 51 -> "horsefairyblue.png";
                case 52 -> "horsefairypink.png";
                case 53 -> "horsefairylightgreen.png";
                case 54 -> "horsefairyblack.png";
                case 55 -> "horsefairyred.png";
                case 56 -> "horsefairydarkblue.png";
                case 57 -> "horsefairycyan.png";
                case 58 -> "horsefairygreen.png";
                case 59 -> "horsefairyorange.png";
                default -> "horseundead.png";
            };
            if ((this.transformCounter % 5) == 0
                    || (this.transformCounter > 50 && (this.transformCounter % 3) == 0)
                    || (this.transformCounter > 75 && (this.transformCounter % 4) == 0)) {
                return texture(newText);
            }
        }

        return texture(name);
    }

    private static Identifier texture(String name) {
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public byte getVanishC() {
        return (byte) this.vanishCounter;
    }

    public void setVanishC(byte i) {
        this.vanishCounter = i;
    }

    /** Reglas de cría entre caballos. */
    private int HorseGenetics(int typeA, int typeB) {
        // dos caballos iguales no tienen mezcla
        if (typeA == typeB) {
            return typeA;
        }
        // cebra con cualquier caballo: cebrallo
        if (typeA == 60 && typeB < 21 || typeB == 60 && typeA < 21) {
            return 61;
        }
        // burro con cualquier caballo: mula
        if (typeA == 65 && typeB < 21 || typeB == 65 && typeA < 21) {
            return 66;
        }
        // cebra con burro: cebrasno
        if (typeA == 60 && typeB == 65 || typeB == 60 && typeA == 65) {
            return 67;
        }
        // caballo raro con uno común: siempre sale el común
        if (typeA > 20 && typeB < 21 || typeB > 20 && typeA < 21) {
            return Math.min(typeA, typeB);
        }
        // unicornio con pegaso blanco: hada blanca (los padres desaparecen)
        if (typeA == 36 && typeB == 39 || typeB == 36 && typeA == 39) {
            return 50;
        }
        // unicornio con pegaso negro: hada negra (los padres desaparecen)
        if (typeA == 36 && typeB == 40 || typeB == 36 && typeA == 40) {
            return 54;
        }
        // mezcla de dos raros: sale un caballo común 1-5
        if (typeA > 20 && typeB > 20) {
            return this.random.nextInt(5) + 1;
        }

        // el resto devuelve uno de los padres o una mezcla nueva
        int chance = this.random.nextInt(4) + 1;
        if (!MoCConfig.easyBreeding) {
            if (chance == 1) {
                return typeA;
            } else if (chance == 2) {
                return typeB;
            }
        }

        for (int[] cross : GENETICS) {
            if ((cross[0] == typeA && cross[1] == typeB) || (cross[0] == typeB && cross[1] == typeA)) {
                return cross[2];
            }
        }
        return typeA;
    }

    private void giveBottle(Player player, InteractionHand hand, ItemStack stack) {
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        } else {
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
    }

    private void equipArmor(ItemStack stack, int armor) {
        if (getArmorType() == 0) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_ON.get());
        }
        dropArmor();
        setArmorType(armor);
        stack.shrink(1);
    }

    private void feed(ItemStack stack, int temperGain, int healThreshold, int growth) {
        stack.shrink(1);
        if (!this.level().isClientSide()) {
            setTemper(getTemper() + temperGain);
            if (getTemper() > getMaxTemper()) {
                setTemper(getMaxTemper() - 5);
            }
        }
        if ((getHealth() + healThreshold) > getMaxHealth()) {
            this.setHealth(getMaxHealth());
        }
        eatingHorse();
        if (!getIsAdult() && (getEdad() < getMaxEdad())) {
            setEdad(getEdad() + growth);
        }
    }

    /** Esencia de curación: si ya es de esa clase y está sano, queda listo para criar. */
    private void healWithEssence(boolean sameKind) {
        if (sameKind) {
            if (getIsAdult() && getHealth() == getMaxHealth()) {
                this.eatenpumpkin = true;
            }
            this.setHealth(getMaxHealth());
        }
    }

    private void transformByDye(DyeColor color) {
        switch (color) {
            case ORANGE -> transform(59);
            case LIGHT_BLUE -> transform(51);
            case YELLOW -> transform(48);
            case LIME -> transform(53);
            case PINK -> transform(52);
            case CYAN -> transform(57);
            case PURPLE -> transform(49);
            case BLUE -> transform(56);
            case GREEN -> transform(58);
            case RED -> transform(55);
            case BLACK -> transform(54);
            default -> {
                // magenta, grises, marrón y blanco no transforman
            }
        }
    }

    /** Color del tinte, incluidos los objetos que en 1.12 eran tintes; null si no es un tinte. */
    private static DyeColor dyeColorOf(ItemStack stack) {
        DyeColor dye = stack.get(DataComponents.DYE);
        if (dye != null) {
            return dye;
        }
        if (stack.is(Items.INK_SAC)) {
            return DyeColor.BLACK;
        }
        if (stack.is(Items.COCOA_BEANS)) {
            return DyeColor.BROWN;
        }
        if (stack.is(Items.LAPIS_LAZULI)) {
            return DyeColor.BLUE;
        }
        if (stack.is(Items.BONE_MEAL)) {
            return DyeColor.WHITE;
        }
        return null;
    }

    private static boolean isZebraRecord(ItemStack stack) {
        return stack.is(Items.MUSIC_DISC_11) || stack.is(Items.MUSIC_DISC_13) || stack.is(Items.MUSIC_DISC_CAT)
                || stack.is(Items.MUSIC_DISC_CHIRP) || stack.is(Items.MUSIC_DISC_FAR) || stack.is(Items.MUSIC_DISC_MALL)
                || stack.is(Items.MUSIC_DISC_MELLOHI) || stack.is(Items.MUSIC_DISC_STAL) || stack.is(Items.MUSIC_DISC_STRAD)
                || stack.is(Items.MUSIC_DISC_WARD);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }
        if (this.getTypeMoC() == 60 && !getIsTamed() && isZebraRunning()) {
            return InteractionResult.PASS;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        final InteractionResult success = InteractionResult.SUCCESS;

        if (!stack.isEmpty() && !getIsRideable() && stack.is(Items.SADDLE)) {
            stack.shrink(1);
            setRideable(true);
            return success;
        }

        if (!stack.isEmpty() && this.getIsTamed() && isArmored()) {
            if (stack.is(Items.IRON_HORSE_ARMOR)) {
                equipArmor(stack, 1);
                return success;
            }
            if (stack.is(Items.GOLDEN_HORSE_ARMOR)) {
                equipArmor(stack, 2);
                return success;
            }
            if (stack.is(Items.DIAMOND_HORSE_ARMOR)) {
                equipArmor(stack, 3);
                return success;
            }
        }

        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.horsearmorcrystal.get()) && isMagicHorse()) {
            equipArmor(stack, 4);
            return success;
        }

        // convierte en no muerto, o cura a un no muerto
        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essenceundead.get())) {
            giveBottle(player, hand, stack);

            if (this.isUndead() || getIsGhost()) {
                this.setHealth(getMaxHealth());
            }

            int type = getTypeMoC();
            if (type == 39 || type == 32 || type == 40) { // pegasos y murciélago
                transform(25);
            } else if (type == 36 || (type > 47 && type < 60)) { // unicornio y hadas
                transform(24);
            } else if (type < 21 || type == 60 || type == 61) { // caballos comunes y cebras
                transform(23);
            }

            drinkingHorse();
            return success;
        }

        // pesadillas
        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essencefire.get())) {
            giveBottle(player, hand, stack);
            healWithEssence(this.isNightmare());
            if (this.getTypeMoC() == 61) {
                transform(38);
            }
            drinkingHorse();
            return success;
        }

        // pegaso negro y murciélago
        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essencedarkness.get())) {
            giveBottle(player, hand, stack);
            healWithEssence(this.getTypeMoC() == 32);
            if (this.getTypeMoC() == 61) {
                transform(32);
            }
            if (this.getTypeMoC() == 39) {
                transform(40);
            }
            drinkingHorse();
            return success;
        }

        if (!stack.isEmpty() && this.getIsTamed() && stack.is(MoCItems.essencelight.get())) {
            giveBottle(player, hand, stack);
            healWithEssence(this.isMagicHorse());

            if (this.isNightmare()) { // unicornio
                transform(36);
            }
            if (this.getTypeMoC() == 32 && this.getY() > 128D) { // murciélago a pegaso
                transform(39);
            }
            // devuelve los no muertos a su estado original
            if (this.isUndead() && this.getIsAdult() && !client) {
                setEdad(10);
                if (this.getTypeMoC() >= 26) {
                    setTypeMoC(getTypeMoC() - 3);
                }
            }
            drinkingHorse();
            return success;
        }

        if (!stack.isEmpty() && this.isAmuletHorse() && this.getIsTamed()) {
            int type = getTypeMoC();
            boolean matches = ((type == 26 || type == 27 || type == 28) && stack.is(MoCItems.amuletbone.get()))
                    || ((type > 47 && type < 60) && stack.is(MoCItems.amuletfairy.get()))
                    || ((type == 39 || type == 40) && stack.is(MoCItems.amuletpegasus.get()))
                    || ((type == 21 || type == 22) && stack.is(MoCItems.amuletghost.get()));
            if (matches) {
                player.setItemInHand(hand, ItemStack.EMPTY);
                vanishHorse();
                return success;
            }
        }

        DyeColor dyeColor = stack.isEmpty() ? null : dyeColorOf(stack);
        if (dyeColor != null && this.getTypeMoC() == 50) {
            transformByDye(dyeColor);
            stack.shrink(1);
            eatingHorse();
            return success;
        }

        // huevo de pascua de la cebra
        if (!stack.isEmpty() && this.getTypeMoC() == 60 && isZebraRecord(stack)) {
            player.setItemInHand(hand, ItemStack.EMPTY);
            if (!client) {
                ItemEntity record = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                        new ItemStack(MoCItems.recordshuffle.get()));
                record.setPickUpDelay(20);
                this.level().addFreshEntity(record);
            }
            eatingHorse();
            return success;
        }

        if (!stack.isEmpty() && !isMagicHorse() && !isUndead()) {
            if (stack.is(Items.WHEAT)) {
                feed(stack, 25, 5, 1);
                return success;
            }
            if (stack.is(MoCItems.sugarlump.get())) {
                feed(stack, 25, 10, 2);
                return success;
            }
            if (stack.is(Items.BREAD)) {
                feed(stack, 100, 20, 3);
                return success;
            }
            if (stack.is(Items.APPLE) || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                stack.shrink(1);
                if (!client) {
                    MoCTools.tameWithName(player, this);
                }
                this.setHealth(getMaxHealth());
                eatingHorse();
                if (!getIsAdult() && (getEdad() < getMaxEdad()) && !client) {
                    setEdad(getEdad() + 1);
                }
                return success;
            }
        }

        if (!stack.isEmpty() && getIsTamed() && stack.is(Items.CHEST) && isBagger()) {
            if (getIsChested()) {
                return InteractionResult.PASS;
            }
            stack.shrink(1);
            setIsChested(true);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            return success;
        }
        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.haystack.get())) {
            stack.shrink(1);
            setSitting(true);
            eatingHorse();
            if (!isMagicHorse() && !isUndead()) {
                this.setHealth(getMaxHealth());
            }
            return success;
        }
        if (getIsChested() && player.isShiftKeyDown()) {
            // la primera vez que se abre hay que crear el cofre
            if (this.localchest == null) {
                this.localchest = new MoCAnimalChest("HorseChest", getInventorySize());
            }
            if (!client) {
                player.openMenu(this.localchest);
            }
            return success;
        }

        if (!stack.isEmpty() && (stack.is(Items.PUMPKIN) || stack.is(Items.CARVED_PUMPKIN) || stack.is(Items.MUSHROOM_STEW)
                || stack.is(Items.CAKE) || stack.is(Items.GOLDEN_CARROT))) {
            if (!getIsAdult() || isMagicHorse() || isUndead()) {
                return InteractionResult.PASS;
            }
            boolean stew = stack.is(Items.MUSHROOM_STEW);
            stack.shrink(1);
            if (stew) {
                if (stack.isEmpty()) {
                    player.setItemInHand(hand, new ItemStack(Items.BOWL));
                } else {
                    player.getInventory().add(new ItemStack(Items.BOWL));
                }
            }
            this.eatenpumpkin = true;
            this.setHealth(getMaxHealth());
            eatingHorse();
            return success;
        }

        if (!stack.isEmpty() && stack.is(MoCItems.whip.get()) && getIsTamed() && !this.isVehicle()) {
            setSitting(!getIsSitting());
            return success;
        }

        if (getIsRideable() && getIsAdult() && !this.isVehicle()) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                setSitting(false);
                this.gestationCounter = 0;
            }
            return success;
        }

        return super.mobInteract(player, hand);
    }

    /** Puede guardarse en un amuleto especial. */
    public boolean isAmuletHorse() {
        int type = this.getTypeMoC();
        return (type >= 48 && type < 60) || type == 40 || type == 39 || type == 21 || type == 22 || type == 26 || type == 27
                || type == 28;
    }

    /** Puede llevar armadura normal. */
    public boolean isArmored() {
        return this.getTypeMoC() < 21;
    }

    /** Puede llevar alforjas. */
    public boolean isBagger() {
        int type = this.getTypeMoC();
        return type == 66 // mula
                || type == 65 // burro
                || type == 67 // cebrasno
                || type == 39 // pegaso
                || type == 40 // pegaso negro
                || type == 25 // pegaso no muerto
                || type == 28 // pegaso esqueleto
                || (type >= 45 && type < 60); // hada
    }

    /** Cae despacio. */
    public boolean isFloater() {
        int type = this.getTypeMoC();
        return type == 36 // unicornio
                || type == 27 // unicornio esqueleto
                || type == 24 // unicornio no muerto
                || type == 22; // fantasma sin alas
    }

    @Override
    public boolean isFlyer() {
        int type = this.getTypeMoC();
        return type == 39 // pegaso
                || type == 40 // pegaso negro
                || (type >= 45 && type < 60) // hada
                || type == 32 // murciélago
                || type == 21 // fantasma alado
                || type == 25 // pegaso no muerto
                || type == 28; // pegaso esqueleto
    }

    @Override
    public boolean getIsGhost() {
        return this.getTypeMoC() == 21 || this.getTypeMoC() == 22;
    }

    /** Puede llevar armadura mágica. */
    public boolean isMagicHorse() {
        int type = this.getTypeMoC();
        return type == 39 || type == 36 || type == 32 || type == 40 || (type >= 45 && type < 60) || type == 21 || type == 22;
    }

    @Override
    public boolean isMovementCeased() {
        return getIsSitting() || this.isVehicle() || this.standCounter != 0 || this.shuffleCounter != 0 || this.getVanishC() != 0;
    }

    public boolean isNightmare() {
        return this.getTypeMoC() == 38;
    }

    /** Raza pura: puede convertirse en pesadilla o murciélago, o dejar un fantasma al morir. */
    public boolean isPureBreed() {
        return this.getTypeMoC() > 10 && this.getTypeMoC() < 21;
    }

    public boolean isUndead() {
        return this.getTypeMoC() >= 23 && this.getTypeMoC() <= 28;
    }

    /** Lleva cuerno (para dibujarlo y derribar entidades). */
    public boolean isUnicorned() {
        int type = this.getTypeMoC();
        return type == 36 || (type >= 45 && type < 60) || type == 27 || type == 24;
    }

    public boolean isZebraRunning() {
        boolean flag = false;
        Player player = this.level().getNearestPlayer(this, 8D);
        if (player != null) {
            flag = true;
            if (player.getVehicle() instanceof MoCEntityHorse mount) {
                int type = mount.getTypeMoC();
                if (type == 16 || type == 17 || type == 60 || type == 61) {
                    flag = false;
                }
            }
        }
        if (flag && !this.level().isClientSide()) {
            MoCTools.runLikeHell(this, player);
        }
        return flag;
    }

    public void LavaFX() {
        if (this.level().isClientSide()) {
            MoCClientFX.LavaFX(this);
        }
    }

    public void MaterializeFX() {
        if (this.level().isClientSide()) {
            MoCClientFX.MaterializeFX(this);
        }
    }

    public void StarFX() {
        if (this.level().isClientSide()) {
            MoCClientFX.StarFX(this);
        }
    }

    public void UndeadFX() {
        if (this.level().isClientSide()) {
            MoCClientFX.UndeadFX(this);
        }
    }

    public void VanishFX() {
        if (this.level().isClientSide()) {
            MoCClientFX.VanishFX(this);
        }
    }

    private void moveTail() {
        this.tailCounter = 1;
    }

    @Override
    public int nameYOffset() {
        if (this.getIsAdult()) {
            return -80;
        }
        return -5 - getEdad();
    }

    private boolean nearMusicBox() {
        // solo funciona en el servidor
        if (this.level().isClientSide()) {
            return false;
        }

        boolean flag = false;
        JukeboxBlockEntity jukebox = MoCTools.nearJukeBoxRecord(this, 6D);
        if (jukebox != null && jukebox.getTheItem().is(MoCItems.recordshuffle.get())) {
            flag = true;
            if (this.shuffleCounter > 1000) {
                this.shuffleCounter = 0;
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 102));
                flag = false;
            }
        }
        return flag;
    }

    public void NightmareEffect() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        if (!MoCTools.mobGriefing(server)) {
            setNightmareInt(getNightmareInt() - 1);
            return;
        }
        BlockPos pos = this.blockPosition();
        BlockState state = server.getBlockState(pos.offset(-1, 0, -1));
        FakePlayer fakePlayer = FakePlayerFactory.get(server, MoCreaturesRevived.MOCFAKEPLAYER);
        BreakBlockEvent event = new BreakBlockEvent(server, pos, state, fakePlayer);
        NeoForge.EVENT_BUS.post(event);
        if (!event.isCanceled()) {
            server.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
            if (this.getFirstPassenger() instanceof Player rider && rider.isOnFire()) {
                rider.clearFire();
            }
            setNightmareInt(getNightmareInt() - 1);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level().isClientSide()) {
            return;
        }
        if ((this.random.nextInt(10) == 0 && this.getTypeMoC() == 23) || this.getTypeMoC() == 24 || this.getTypeMoC() == 25) {
            MoCTools.spawnMaggots(this.level(), this);
        }

        if (getIsTamed() && (isMagicHorse() || isPureBreed()) && !getIsGhost() && this.random.nextInt(4) == 0) {
            spawnGhost();
        }
    }

    private void spawnGhost() {
        MoCEntityHorse ghost = MoCEntityTypes.WILDHORSE.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
        if (ghost == null) {
            return;
        }
        ghost.setPos(this.getX(), this.getY(), this.getZ());
        this.level().addFreshEntity(ghost);
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());

        ghost.setOwnerId(this.getOwnerId());
        ghost.setTamed(true);
        Player player = this.level().getNearestPlayer(this, 24D);
        if (player != null) {
            MoCTools.tameWithName(player, ghost);
        }

        ghost.setAdult(false);
        ghost.setEdad(1);
        ghost.setTypeMoC(this.isFlyer() ? 21 : 22);
    }

    @Override
    public void aiStep() {
        // caída lenta
        if (isFlyer() || isFloater()) {
            Vec3 motion = this.getDeltaMovement();
            if (!this.onGround() && motion.y < 0.0D) {
                this.setDeltaMovement(motion.x, motion.y * 0.6D, motion.z);
            }
        }

        if (this.random.nextInt(200) == 0) {
            moveTail();
        }

        final boolean client = this.level().isClientSide();

        if (client && getTypeMoC() == 38 && this.random.nextInt(50) == 0) {
            LavaFX();
        }

        if (client && getTypeMoC() == 36 && isOnAir()) {
            StarFX();
        }

        if (!client && isFlyer() && isOnAir()) {
            float myFlyingSpeed = MoCTools.getMyMovementSpeed(this);
            int wingFlapFreq = (int) (25 - (myFlyingSpeed * 10));
            if (!this.isVehicle() || wingFlapFreq < 5) {
                wingFlapFreq = 5;
            }
            if (this.random.nextInt(wingFlapFreq) == 0) {
                wingFlap();
            }
        }

        if (isFlyer()) {
            if (this.wingFlapCounter > 0 && ++this.wingFlapCounter > 20) {
                this.wingFlapCounter = 0;
            }
            if (this.wingFlapCounter != 0 && this.wingFlapCounter % 5 == 0 && client) {
                StarFX();
            }
            if (this.wingFlapCounter == 5 && !client) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_WINGFLAP.get());
            }
        }

        if (isUndead() && this.getTypeMoC() < 26 && getIsAdult() && this.random.nextInt(20) == 0) {
            if (!client) {
                if (this.random.nextInt(16) == 0) {
                    setEdad(getEdad() + 1);
                }
                if (getEdad() >= 399) {
                    setTypeMoC(this.getTypeMoC() + 3);
                }
            } else {
                UndeadFX();
            }
        }

        super.aiStep();

        if (!client) {
            serverHorseTick();
        }
    }

    private void serverHorseTick() {
        // baile de la cebra
        if (this.getTypeMoC() == 60 && getIsTamed() && this.random.nextInt(50) == 0 && nearMusicBox() && this.shuffleCounter == 0) {
            this.shuffleCounter = 1;
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 101));
        }

        if (this.random.nextInt(300) == 0 && this.deathTime == 0) {
            this.setHealth(getHealth() + 1);
        }

        if (!getIsSitting() && !getIsTamed() && this.random.nextInt(300) == 0) {
            setSitting(true);
        }

        if (getIsSitting() && ++this.countEating > 50 && !getIsTamed()) {
            this.countEating = 0;
            setSitting(false);
        }

        if (getTypeMoC() == 38 && this.isVehicle() && getNightmareInt() > 0 && this.random.nextInt(2) == 0) {
            NightmareEffect();
        }

        // derriba con el cuerno al galopar
        if (this.sprintCounter > 0 && this.sprintCounter < 150 && isUnicorned() && this.isVehicle()) {
            MoCTools.buckleMobs(this, 2D, this.level());
        }

        if (isFlyer() && !getIsTamed() && this.random.nextInt(100) == 0 && !isMovementCeased() && !getIsSitting()) {
            wingFlap();
        }

        if (ReadyforParenting(this)) {
            tryBreedHorses();
        }
    }

    private void tryBreedHorses() {
        int count = 0;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(8D, 3D, 8D))) {
            if (entity instanceof MoCEntityHorse || entity instanceof Horse) {
                count++;
            }
        }

        if (count > 1) {
            return;
        }
        for (Entity mate : this.level().getEntities(this, this.getBoundingBox().expandTowards(4D, 2D, 4D))) {
            boolean vanilla = mate instanceof Horse;
            if (!(mate instanceof MoCEntityHorse || vanilla) || mate == this) {
                continue;
            }

            if (mate instanceof MoCEntityHorse other && !ReadyforParenting(other)) {
                return;
            }

            if (this.random.nextInt(100) == 0) {
                this.gestationCounter++;
            }

            if (this.gestationCounter % 3 == 0) {
                MoCTools.sendToAllAround(this, new MoCMessageHeart(this.getId()));
            }

            if (this.gestationCounter <= 50) {
                continue;
            }
            MoCEntityHorse baby = MoCEntityTypes.WILDHORSE.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
            if (baby == null) {
                return;
            }
            baby.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(baby);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            this.eatenpumpkin = false;
            this.gestationCounter = 0;

            int mateType;
            if (mate instanceof Horse horse) {
                mateType = translateVanillaHorseType(horse);
            } else {
                MoCEntityHorse other = (MoCEntityHorse) mate;
                mateType = other.getTypeMoC();
                other.eatenpumpkin = false;
                other.gestationCounter = 0;
            }
            int babyType = HorseGenetics(this.getTypeMoC(), mateType);

            if (babyType == 50 || babyType == 54) { // hada
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_MAGIC_APPEAR.get());
                if (mate instanceof MoCEntityHorse other) {
                    other.dissapearHorse();
                }
                this.dissapearHorse();
            }
            baby.setOwnerId(this.getOwnerId());
            baby.setTamed(true);
            baby.setAdult(false);
            Player owner = this.getOwnerId() == null ? null : this.level().getPlayerByUUID(this.getOwnerId());
            if (owner != null) {
                MoCTools.tameWithName(owner, baby);
            }
            baby.setTypeMoC(babyType);
            break;
        }
    }

    /** Variante equivalente de un caballo vanilla, para cruzarlo. */
    private static int translateVanillaHorseType(Horse horse) {
        return switch (horse.getVariant()) {
            case WHITE -> 1;
            case CREAMY -> 2;
            case BLACK -> 5;
            case GRAY -> 9;
            case DARK_BROWN -> 4;
            default -> 3;
        };
    }

    @Override
    public void tick() {
        super.tick();
        final boolean client = this.level().isClientSide();

        if (this.shuffleCounter > 0) {
            ++this.shuffleCounter;
            if (client && this.shuffleCounter % 20 == 0) {
                double speedX = this.random.nextGaussian() * 0.5D;
                double speedY = this.random.nextGaussian() * -0.1D;
                double speedZ = this.random.nextGaussian() * 0.02D;
                float width = this.getBbWidth();
                this.level().addParticle(ParticleTypes.NOTE, this.getX() + this.random.nextFloat() * width * 2.0F - width,
                        this.getY() + 0.5D + this.random.nextFloat() * this.getBbHeight(),
                        this.getZ() + this.random.nextFloat() * width * 2.0F - width, speedX, speedY, speedZ);
            }

            if (!client && !nearMusicBox()) {
                this.shuffleCounter = 0;
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 102));
            }
        }

        if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
            this.mouthCounter = 0;
        }

        if (this.standCounter > 0 && ++this.standCounter > 20) {
            this.standCounter = 0;
        }

        if (this.tailCounter > 0 && ++this.tailCounter > 8) {
            this.tailCounter = 0;
        }

        if (getVanishC() > 0) {
            setVanishC((byte) (getVanishC() + 1));

            if (getVanishC() < 15 && client) {
                VanishFX();
            }

            if (getVanishC() > 100) {
                setVanishC((byte) 101);
                if (!client) {
                    MoCTools.dropHorseAmulet(this);
                    dissapearHorse();
                }
            }

            if (getVanishC() == 70) {
                stand();
            }
        }

        if (this.sprintCounter > 0) {
            ++this.sprintCounter;
            if (this.sprintCounter < 150 && this.sprintCounter % 2 == 0 && client) {
                StarFX();
            }

            if (this.sprintCounter > 300) {
                this.sprintCounter = 0;
            }
        }

        if (this.transformCounter > 0) {
            if (this.transformCounter == 40) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_TRANSFORM.get());
            }

            if (++this.transformCounter > 100) {
                this.transformCounter = 0;
                if (this.transformType != 0 && !client) {
                    dropArmor();
                    setTypeMoC(this.transformType);
                }
            }
        }

        if (!client) {
            if (getIsGhost() && getEdad() < 10 && this.random.nextInt(7) == 0) {
                setEdad(getEdad() + 1);
            }

            if (getIsGhost() && getEdad() == 9) {
                setEdad(100);
                setAdult(true);
            }
        }
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    public boolean ReadyforParenting(MoCEntityHorse horse) {
        int i = horse.getTypeMoC();
        return !horse.isVehicle() && horse.getVehicle() == null && horse.getIsTamed() && horse.eatenpumpkin && horse.getIsAdult()
                && !horse.isUndead() && !horse.getIsGhost() && i != 61 && i < 66;
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    public void selectType() {
        checkSpawningBiome();
        if (getTypeMoC() == 0) {
            if (this.random.nextInt(5) == 0) {
                setAdult(false);
            }
            int roll = this.random.nextInt(100);
            int zebra = MoCConfig.zebraChance;
            if (roll <= (33 - zebra)) {
                setTypeMoC(6);
            } else if (roll <= (66 - zebra)) {
                setTypeMoC(7);
            } else if (roll <= (99 - zebra)) {
                setTypeMoC(8);
            } else {
                setTypeMoC(60); // cebra
            }
        }
    }

    private void stand() {
        if (!this.isVehicle() && !this.isOnAir()) {
            this.standCounter = 1;
        }
    }

    /** Parpadeo de los fantasmas. */
    public float tFloat() {
        if (++this.fCounter > 60) {
            this.fCounter = 0;
            this.transFloat = this.random.nextFloat() * (0.6F - 0.3F) + 0.3F;
        }

        if (getIsGhost() && getEdad() < 10) {
            this.transFloat = 0;
        }
        return this.transFloat;
    }

    public void transform(int tType) {
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), tType));
        }

        this.transformType = tType;
        if (!this.isVehicle() && this.transformType != 0) {
            dropArmor();
            this.transformCounter = 1;
        }
    }

    /** Desaparece dejando su amuleto. */
    public void vanishHorse() {
        this.getNavigation().stop();
        this.setDeltaMovement(0D, this.getDeltaMovement().y, 0D);

        if (this.isBagger()) {
            MoCTools.dropInventory(this, this.localchest);
            dropBags();
        }
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageVanish(this.getId()));
            setVanishC((byte) 1);
        }
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_VANISH.get());
    }

    @Override
    public void dropMyStuff() {
        dropArmor();
        MoCTools.dropSaddle(this, this.level());
        if (this.isBagger()) {
            MoCTools.dropInventory(this, this.localchest);
            dropBags();
        }
    }

    public void wingFlap() {
        if (this.isFlyer() && this.wingFlapCounter == 0) {
            this.wingFlapCounter = 1;
            if (!this.level().isClientSide()) {
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 3));
            }
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", getIsRideable());
        tag.putBoolean("EatingHaystack", getIsSitting());
        tag.putBoolean("ChestedHorse", getIsChested());
        tag.putBoolean("HasReproduced", getHasReproduced());
        tag.putBoolean("Bred", getHasBred());
        tag.putInt("ArmorType", getArmorType());

        if (getIsChested() && this.localchest != null) {
            this.localchest.saveInventoryToNBT(tag, "Items");
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        // fijar la variante reinicia la vida: se recupera la guardada
        tag.read("Health", Codec.FLOAT).ifPresent(this::setHealth);
        setRideable(tag.getBooleanOr("Saddle", false));
        setSitting(tag.getBooleanOr("EatingHaystack", false));
        setBred(tag.getBooleanOr("Bred", false));
        setIsChested(tag.getBooleanOr("ChestedHorse", false));
        setReproduced(tag.getBooleanOr("HasReproduced", false));
        setArmorType(tag.getIntOr("ArmorType", 0));
        if (getIsChested()) {
            this.localchest = new MoCAnimalChest("HorseChest", getInventorySize());
            this.localchest.loadInventoryFromNBT(tag, "Items");
        }
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType >= 23 && animationType < 60) { // transformación
            this.transformType = animationType;
            this.transformCounter = 1;
        }
        if (animationType == 3) { // aleteo
            this.wingFlapCounter = 1;
        }
        if (animationType == 101) { // empieza el baile de la cebra
            this.shuffleCounter = 1;
        }
        if (animationType == 102) { // termina el baile
            this.shuffleCounter = 0;
        }
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return isUndead() || super.isInvertedHealAndHarm();
    }

    @Override
    public boolean canBeTrappedInNet() {
        return getIsTamed() && !isAmuletHorse();
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 4;
    }

    @Override
    public void setTypeMoC(int i) {
        super.setTypeMoC(i);
        if (!this.level().isClientSide()) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
            this.setHealth(getMaxHealth());
        }
    }

    @Override
    public boolean fireImmune() {
        return getTypeMoC() == 38 || getTypeMoC() == 40 || super.fireImmune();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = getSizeFactor() * 0.25D;
        double x = this.getX() + (dist * Math.sin(this.yBodyRot / 57.29578F));
        double z = this.getZ() - (dist * Math.cos(this.yBodyRot / 57.29578F));
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);
    }

    @Override
    public void makeEntityJump() {
        wingFlap();
        super.makeEntityJump();
    }
}
