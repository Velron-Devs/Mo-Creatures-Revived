package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/** Variantes: 1 polluelo, 2 hembra, 3 macho, 4 albino, 5 del Nether, 6 wyvern, 7 no muerto, 8 unicornio. */
public class MoCEntityOstrich extends MoCEntityTameableAnimal {

    /** Lanas en el orden de los metadatos de 1.12 (el 0, blanca, se guarda como color 16). */
    private static final Item[] WOOLS = {Items.WOOL.white(), Items.WOOL.orange(), Items.WOOL.magenta(), Items.WOOL.lightBlue(),
            Items.WOOL.yellow(), Items.WOOL.lime(), Items.WOOL.pink(), Items.WOOL.gray(), Items.WOOL.lightGray(), Items.WOOL.cyan(),
            Items.WOOL.purple(), Items.WOOL.blue(), Items.WOOL.brown(), Items.WOOL.green(), Items.WOOL.red(), Items.WOOL.black()};

    private int eggCounter;
    private int hidingCounter;
    public int mouthCounter;
    public int wingCounter;
    public int sprintCounter;
    public int jumpCounter;
    public int transformCounter;
    public int transformType;
    public boolean canLayEggs;

    public MoCAnimalChest localchest;
    private static final EntityDataAccessor<Boolean> RIDEABLE = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EGG_WATCH = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_HIDING = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> HELMET_TYPE = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLAG_COLOR = SynchedEntityData.defineId(MoCEntityOstrich.class, EntityDataSerializers.INT);

    public MoCEntityOstrich(EntityType<? extends MoCEntityOstrich> type, Level level) {
        super(type, level);
        setEdad(35);
        this.eggCounter = this.random.nextInt(1000) + 1000;
        this.canLayEggs = false;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(4, new EntityAIFollowAdult(this, 1.0D));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EGG_WATCH, false);
        builder.define(CHESTED, false);
        builder.define(RIDEABLE, false);
        builder.define(IS_HIDING, false);
        builder.define(HELMET_TYPE, 0);
        builder.define(FLAG_COLOR, 0);
    }

    @Override
    public boolean getIsRideable() {
        return this.entityData.get(RIDEABLE);
    }

    @Override
    public void setRideable(boolean flag) {
        this.entityData.set(RIDEABLE, flag);
    }

    public boolean getEggWatching() {
        return this.entityData.get(EGG_WATCH);
    }

    public void setEggWatching(boolean flag) {
        this.entityData.set(EGG_WATCH, flag);
    }

    public boolean getHiding() {
        return this.entityData.get(IS_HIDING);
    }

    public void setHiding(boolean flag) {
        this.entityData.set(IS_HIDING, flag);
    }

    public int getHelmet() {
        return this.entityData.get(HELMET_TYPE);
    }

    public void setHelmet(int i) {
        this.entityData.set(HELMET_TYPE, i);
    }

    public int getFlagColor() {
        return this.entityData.get(FLAG_COLOR);
    }

    public void setFlagColor(int i) {
        this.entityData.set(FLAG_COLOR, i);
    }

    public boolean getIsChested() {
        return this.entityData.get(CHESTED);
    }

    public void setIsChested(boolean flag) {
        this.entityData.set(CHESTED, flag);
    }

    @Override
    public boolean isMovementCeased() {
        return getHiding() || this.isVehicle();
    }

    @Override
    public boolean isNotScared() {
        return (getTypeMoC() == 2 && getTarget() != null) || getTypeMoC() > 2;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        // el casco reduce el daño
        if (getIsTamed() && getHelmet() != 0) {
            int reduction = switch (getHelmet()) {
                case 1 -> 1;
                case 2, 5, 6 -> 2;
                case 3, 7 -> 3;
                case 4, 9, 10, 11, 12 -> 4;
                default -> 0;
            };
            amount -= reduction;
            if (amount <= 0) {
                amount = 1;
            }
        }

        if (!super.hurtServer(serverLevel, source, amount)) {
            return false;
        }
        Entity entity = source.getEntity();

        if (!(entity instanceof LivingEntity living) || (this.isVehicle() && entity == this.getFirstPassenger())
                || (entity instanceof Player && getIsTamed())) {
            return false;
        }

        if (entity != this && super.shouldAttackPlayers() && getTypeMoC() > 2) {
            setTarget(living);
            flapWings();
        }
        return true;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if (target instanceof Player && !shouldAttackPlayers()) {
            return false;
        }
        openMouth();
        flapWings();
        return super.doHurtTarget(serverLevel, target);
    }

    public float calculateMaxHealth() {
        return switch (getTypeMoC()) {
            case 1 -> 10;
            case 3, 4 -> 25;
            case 5, 6 -> 35;
            default -> 20;
        };
    }

    @Override
    public boolean isPickable() {
        return !this.isVehicle() && super.isPickable();
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            int j = this.random.nextInt(100);
            if (j <= 20) {
                setTypeMoC(1);
            } else if (j <= 65) {
                setTypeMoC(2);
            } else if (j <= 95) {
                setTypeMoC(3);
            } else {
                setTypeMoC(4);
            }
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
        this.setHealth(getMaxHealth());
    }

    @Override
    public Identifier getTexture() {
        if (this.transformCounter != 0 && this.transformType > 4) {
            String newText = switch (this.transformType) {
                case 5 -> "ostriche.png";
                case 6 -> "ostrichf.png";
                case 7 -> "ostrichg.png";
                case 8 -> "ostrichh.png";
                default -> "ostricha.png";
            };

            if (this.transformCounter % 5 == 0
                    || (this.transformCounter > 50 && this.transformCounter % 3 == 0)
                    || (this.transformCounter > 75 && this.transformCounter % 4 == 0)) {
                return MoCreaturesRevived.id("textures/models/" + newText);
            }
        }

        String name = switch (getTypeMoC()) {
            case 1 -> "ostrichc.png"; // polluelo
            case 2 -> "ostrichb.png"; // hembra
            case 4 -> "ostrichd.png"; // albino
            case 5 -> "ostriche.png"; // Nether
            case 6 -> "ostrichf.png"; // wyvern negro
            case 7 -> "ostrichg.png"; // no muerto
            case 8 -> "ostrichh.png"; // unicornio
            default -> "ostricha.png"; // macho
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public double getCustomSpeed() {
        double speed = switch (getTypeMoC()) {
            case 3 -> 1.1D;
            case 4 -> 1.3D;
            case 5 -> 1.4D;
            default -> 0.8D;
        };
        if (this.sprintCounter > 0 && this.sprintCounter < 200) {
            speed *= 1.5D;
        }
        if (this.sprintCounter > 200) {
            speed *= 0.5D;
        }
        return speed;
    }

    @Override
    public boolean fireImmune() {
        return getTypeMoC() == 5 || super.fireImmune();
    }

    @Override
    public boolean isInvertedHealAndHarm() {
        return getTypeMoC() == 7 || super.isInvertedHealAndHarm();
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (getHiding()) {
            this.setYRot(this.yRotO);
            this.yBodyRot = this.getYRot();
            this.yBodyRotO = this.yBodyRot;
        }

        if (this.mouthCounter > 0 && ++this.mouthCounter > 20) {
            this.mouthCounter = 0;
        }

        if (this.wingCounter > 0 && ++this.wingCounter > 80) {
            this.wingCounter = 0;
        }

        if (this.jumpCounter > 0 && ++this.jumpCounter > 8) {
            this.jumpCounter = 0;
        }

        if (this.sprintCounter > 0 && ++this.sprintCounter > 300) {
            this.sprintCounter = 0;
        }

        if (this.transformCounter > 0) {
            if (this.transformCounter == 40) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_TRANSFORM.get());
            }

            if (++this.transformCounter > 100) {
                this.transformCounter = 0;
                if (this.transformType != 0) {
                    dropArmor();
                    setTypeMoC(this.transformType);
                    selectType();
                }
            }
        }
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

    @Override
    public void performAnimation(int animationType) {
        if (animationType >= 5 && animationType < 9) { // transformaciones 5 - 8
            this.transformType = animationType;
            this.transformCounter = 1;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide()) {
            return;
        }

        if (getIsTamed() && this.random.nextInt(300) == 0 && getHealth() <= getMaxHealth() && this.deathTime == 0) {
            this.setHealth(getHealth() + 1);
        }

        // el avestruz unicornio embiste
        if (getTypeMoC() == 8 && this.sprintCounter > 0 && this.sprintCounter < 150 && this.isVehicle()
                && this.random.nextInt(15) == 0) {
            MoCTools.buckleMobs(this, 2D, this.level());
        }

        // los salvajes esconden la cabeza un rato; los domados hasta que se vuelve a usar el látigo
        if (getHiding() && ++this.hidingCounter > 500 && !getIsTamed()) {
            setHiding(false);
            this.hidingCounter = 0;
        }

        // el polluelo cambia de tipo al hacerse adulto
        if (getTypeMoC() == 1 && this.random.nextInt(200) == 0) {
            setEdad(getEdad() + 1);
            if (getEdad() >= 100) {
                setAdult(true);
                setTypeMoC(0);
                selectType();
            }
        }

        // puesta de huevos
        if (this.canLayEggs && getTypeMoC() == 2 && !getEggWatching() && --this.eggCounter <= 0 && this.random.nextInt(5) == 0) {
            layEgg();
        }

        // protección del huevo
        if (getEggWatching()) {
            LivingEntity myEgg = getBoogey(8D);
            if (myEgg != null && MoCTools.getSqDistanceTo(myEgg, this.getX(), this.getY(), this.getZ()) > 4D) {
                Path path = this.getNavigation().createPath(myEgg.blockPosition(), 0);
                this.getNavigation().moveTo(path, 16F);
            }
            if (myEgg == null) { // no encontró el huevo
                setEggWatching(false);

                Player eggStealer = this.level().getNearestPlayer(this, 10D);
                if (eggStealer != null && !getIsTamed() && this.level().getDifficulty() != Difficulty.PEACEFUL) {
                    setTarget(eggStealer);
                    flapWings();
                }
            }
        }
    }

    private void layEgg() {
        Player player = this.level().getNearestPlayer(this, 12D);
        if (player == null || MoCTools.getSqDistanceTo(player, this.getX(), this.getY(), this.getZ()) >= 10D) {
            return;
        }
        MoCEntityOstrich male = getClosestMaleOstrich(this, 8D);
        if (male == null || this.random.nextInt(100) >= MoCConfig.ostrichEggDropChance) {
            return;
        }
        MoCEntityEgg egg = MoCEntityTypes.EGG.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED);
        if (egg == null) {
            return;
        }
        egg.setEggType(30);
        egg.setPos(this.getX(), this.getY(), this.getZ());
        this.level().addFreshEntity(egg);

        if (!this.getIsTamed()) {
            setEggWatching(true);
            male.setEggWatching(true);
            openMouth();
        }

        MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
        this.eggCounter = this.random.nextInt(2000) + 2000;
        this.canLayEggs = false;
    }

    protected MoCEntityOstrich getClosestMaleOstrich(Entity entity, double d) {
        double best = -1D;
        MoCEntityOstrich result = null;
        for (Entity other : this.level().getEntities(entity, entity.getBoundingBox().expandTowards(d, d, d))) {
            if (!(other instanceof MoCEntityOstrich ostrich) || ostrich.getTypeMoC() < 3) {
                continue;
            }
            double dist = other.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
            if ((d < 0.0D || dist < d * d) && (best == -1D || dist < best)) {
                best = dist;
                result = ostrich;
            }
        }
        return result;
    }

    @Override
    public boolean entitiesToInclude(Entity entity) {
        return entity instanceof MoCEntityEgg egg && egg.getEggType() == 30;
    }

    private void takeEssence(Player player, InteractionHand hand, int newType) {
        ItemStack stack = player.getItemInHand(hand);
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
        } else {
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
        if (getTypeMoC() == newType) {
            this.setHealth(getMaxHealth());
        } else {
            transform(newType);
        }
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_DRINKING.get());
    }

    private int essenceType(ItemStack stack) {
        if (stack.is(MoCItems.essencedarkness.get())) {
            return 6;
        }
        if (stack.is(MoCItems.essenceundead.get())) {
            return 7;
        }
        if (stack.is(MoCItems.essencelight.get())) {
            return 8;
        }
        if (stack.is(MoCItems.essencefire.get())) {
            return 5;
        }
        return 0;
    }

    private int helmetTypeFor(Item item) {
        if (item == Items.LEATHER_HELMET) {
            return 1;
        }
        if (item == Items.IRON_HELMET) {
            return 2;
        }
        if (item == Items.GOLDEN_HELMET) {
            return 3;
        }
        if (item == Items.DIAMOND_HELMET) {
            return 4;
        }
        if (item == MoCItems.helmetHide.get()) {
            return 5;
        }
        if (item == MoCItems.helmetFur.get()) {
            return 6;
        }
        if (item == MoCItems.helmetCroc.get()) {
            return 7;
        }
        if (item == MoCItems.scorpHelmetDirt.get()) {
            return 9;
        }
        if (item == MoCItems.scorpHelmetFrost.get()) {
            return 10;
        }
        if (item == MoCItems.scorpHelmetCave.get()) {
            return 11;
        }
        if (item == MoCItems.scorpHelmetNether.get()) {
            return 12;
        }
        return 0;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        if (getIsTamed() && getTypeMoC() > 1 && !stack.isEmpty() && !getIsRideable()
                && (stack.is(MoCItems.horsesaddle.get()) || stack.is(Items.SADDLE))) {
            stack.shrink(1);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            setRideable(true);
            return InteractionResult.SUCCESS;
        }

        if (!getIsTamed() && !stack.isEmpty() && getTypeMoC() == 2 && stack.is(Items.MELON_SEEDS)) {
            stack.shrink(1);
            openMouth();
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_EATING.get());
            this.canLayEggs = true;
            return InteractionResult.SUCCESS;
        }

        // con el látigo se queda escondiendo la cabeza
        if (!stack.isEmpty() && stack.is(MoCItems.whip.get()) && getIsTamed() && !this.isVehicle()) {
            setHiding(!getHiding());
            return InteractionResult.SUCCESS;
        }

        int essence = essenceType(stack);
        if (essence != 0 && this.getIsTamed() && getTypeMoC() > 1) {
            takeEssence(player, hand, essence);
            return InteractionResult.SUCCESS;
        }

        if (getIsTamed() && getIsChested() && getTypeMoC() > 1 && !stack.isEmpty() && stack.is(ItemTags.WOOL)) {
            int color = 0;
            for (int i = 0; i < WOOLS.length; i++) {
                if (stack.is(WOOLS[i])) {
                    color = i;
                }
            }
            if (color == 0) {
                color = 16;
            }
            stack.shrink(1);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            dropFlag();
            setFlagColor(color);
            return InteractionResult.SUCCESS;
        }

        if (!stack.isEmpty() && getTypeMoC() > 1 && getIsTamed() && !getIsChested() && stack.is(Items.CHEST)) {
            stack.shrink(1);
            setIsChested(true);
            MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown() && getIsChested()) {
            if (this.localchest == null) {
                this.localchest = new MoCAnimalChest("OstrichChest", 9);
            }
            if (!client) {
                player.openMenu(this.localchest);
            }
            return InteractionResult.SUCCESS;
        }

        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (getIsTamed() && getTypeMoC() > 1 && !stack.isEmpty() && equippable != null
                && equippable.slot() == EquipmentSlot.HEAD) {
            int helmetType = helmetTypeFor(stack.getItem());
            if (helmetType != 0) {
                ItemStack helmet = stack.copy();
                player.setItemInHand(hand, ItemStack.EMPTY);
                dropArmor();
                this.setItemSlot(EquipmentSlot.HEAD, helmet);
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
                setHelmet(helmetType);
                return InteractionResult.SUCCESS;
            }
        }

        if (this.getIsRideable() && this.getIsAdult() && (!this.getIsChested() || !player.isShiftKeyDown()) && !this.isVehicle()) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                setHiding(false);
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /** Suelta el bloque de lana del color de la bandera, si lleva una. */
    private void dropFlag() {
        if (!this.level().isClientSide() && getFlagColor() != 0) {
            int color = getFlagColor() == 16 ? 0 : getFlagColor();
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(WOOLS[color & 15]));
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
            setFlagColor(0);
        }
    }

    private void openMouth() {
        this.mouthCounter = 1;
    }

    private void flapWings() {
        this.wingCounter = 1;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        openMouth();
        return MoCSounds.ENTITY_OSTRICH_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        openMouth();
        if (getTypeMoC() == 1) {
            return MoCSounds.ENTITY_OSTRICH_AMBIENT_BABY.get();
        }
        return MoCSounds.ENTITY_OSTRICH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        openMouth();
        return MoCSounds.ENTITY_OSTRICH_DEATH.get();
    }

    private Item dropItemByType() {
        boolean rare = this.random.nextInt(100) < MoCConfig.rareItemDropChance;
        int type = getTypeMoC();
        if (rare && type == 8) { // unicornio
            return MoCItems.unicornhorn.get();
        }
        if (type == 5 && rare) {
            return MoCItems.heartfire.get();
        }
        if (type == 6 && rare) {
            return MoCItems.heartdarkness.get();
        }
        if (type == 7) {
            return rare ? MoCItems.heartundead.get() : Items.ROTTEN_FLESH;
        }
        return MoCItems.ostrichraw.get();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        MoCPassiveDrops.dropFewItems(this, level, source, dropItemByType());
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setRideable(tag.getBooleanOr("Saddle", false));
        setEggWatching(tag.getBooleanOr("EggWatch", false));
        setHiding(tag.getBooleanOr("Hiding", false));
        setHelmet(tag.getIntOr("Helmet", 0));
        setFlagColor(tag.getIntOr("FlagColor", 0));
        setIsChested(tag.getBooleanOr("Bagged", false));
        if (getIsChested()) {
            this.localchest = new MoCAnimalChest("OstrichChest", 18);
            this.localchest.loadInventoryFromNBT(tag, "Items");
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddle", getIsRideable());
        tag.putBoolean("EggWatch", getEggWatching());
        tag.putBoolean("Hiding", getHiding());
        tag.putInt("Helmet", getHelmet());
        tag.putInt("FlagColor", getFlagColor());
        tag.putBoolean("Bagged", getIsChested());
        if (getIsChested() && this.localchest != null) {
            this.localchest.saveInventoryToNBT(tag, "Items");
        }
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        // desiertos y llanuras
        return getCanSpawnHereCreature(level) && getCanSpawnHereLiving(level);
    }

    @Override
    public int nameYOffset() {
        if (getTypeMoC() > 1) {
            return -105;
        }
        return -5 - getEdad();
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return MoCTools.isItemEdible(stack);
    }

    @Override
    public void dropMyStuff() {
        if (!this.level().isClientSide()) {
            dropArmor();
            MoCTools.dropSaddle(this, this.level());

            if (getIsChested()) {
                MoCTools.dropInventory(this, this.localchest);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(Items.CHEST));
                setIsChested(false);
            }
        }
    }

    /** Suelta el casco (y vacía el hueco para que no se duplique). */
    @Override
    public void dropArmor() {
        if (!this.level().isClientSide()) {
            ItemStack stack = this.getItemBySlot(EquipmentSlot.HEAD);
            if (!stack.isEmpty() && stack.has(DataComponents.EQUIPPABLE)) {
                ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack.copy());
                item.setPickUpDelay(10);
                this.level().addFreshEntity(item);
                this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            }
            setHelmet(0);
        }
    }

    @Override
    public boolean isFlyer() {
        return this.isVehicle() && (getTypeMoC() == 5 || getTypeMoC() == 6);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        if (isFlyer()) {
            return false;
        }
        return super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    protected double myFallSpeed() {
        return 0.89D;
    }

    @Override
    protected double flyerThrust() {
        return 0.8D;
    }

    @Override
    protected float flyerFriction() {
        return 0.96F;
    }

    @Override
    protected boolean selfPropelledFlyer() {
        return getTypeMoC() == 6;
    }

    @Override
    public void makeEntityJump() {
        if (this.jumpCounter > 5) {
            this.jumpCounter = 1;
        }
        if (this.jumpCounter == 0) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_WINGFLAP.get());
            this.jumpPending = true;
            this.jumpCounter = 1;
        }
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public int getMaxEdad() {
        return 20;
    }
}
