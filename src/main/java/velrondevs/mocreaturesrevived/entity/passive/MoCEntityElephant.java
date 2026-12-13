package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowAdult;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/** Variantes: 1 africano, 2 indio, 3 mamut, 4 mamut songhua, 5 indio engalanado. */
public class MoCEntityElephant extends MoCEntityTameableAnimal {

    public int sprintCounter;
    public int sitCounter;
    public MoCAnimalChest localelephantchest;
    public MoCAnimalChest localelephantchest2;
    public MoCAnimalChest localelephantchest3;
    public MoCAnimalChest localelephantchest4;
    public int tailCounter;
    public int trunkCounter;
    public int earCounter;
    private byte tuskUses;
    private byte tameProgress;
    private static final EntityDataAccessor<Integer> TUSK_TYPE = SynchedEntityData.defineId(MoCEntityElephant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STORAGE_TYPE = SynchedEntityData.defineId(MoCEntityElephant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HARNESS_TYPE = SynchedEntityData.defineId(MoCEntityElephant.class, EntityDataSerializers.INT);

    public MoCEntityElephant(EntityType<? extends MoCEntityElephant> type, Level level) {
        super(type, level);
        setAdult(true);
        setTamed(false);
        setEdad(50);

        if (!level.isClientSide()) {
            setAdult(this.random.nextInt(4) != 0);
        }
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
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(2) + 1);
        }
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(calculateMaxHealth());
        this.setHealth(getMaxHealth());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TUSK_TYPE, 0); // colmillos: 0 nada, 1 madera, 2 hierro, 3 diamante
        builder.define(STORAGE_TYPE, 0); // almacenaje: 0 nada, 1 cofre, 2 cofres...
        builder.define(HARNESS_TYPE, 0); // arnés: 0 nada, 1 arnés, 2 engalanado, 3 cabina o plataforma
    }

    public int getTusks() {
        return this.entityData.get(TUSK_TYPE);
    }

    public void setTusks(int i) {
        this.entityData.set(TUSK_TYPE, i);
    }

    @Override
    public int getArmorType() {
        return this.entityData.get(HARNESS_TYPE);
    }

    @Override
    public void setArmorType(int i) {
        this.entityData.set(HARNESS_TYPE, i);
    }

    public int getStorage() {
        return this.entityData.get(STORAGE_TYPE);
    }

    public void setStorage(int i) {
        this.entityData.set(STORAGE_TYPE, i);
    }

    @Override
    public Identifier getTexture() {
        String name = switch (getTypeMoC()) {
            case 2 -> "elephantindian.png";
            case 3 -> "mammoth.png";
            case 4 -> "mammothsonghua.png";
            case 5 -> "elephantindianpretty.png";
            default -> "elephantafrican.png";
        };
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public float calculateMaxHealth() {
        return switch (getTypeMoC()) {
            case 1, 5 -> 40;
            case 3 -> 50;
            case 4 -> 60;
            default -> 30;
        };
    }

    @Override
    public double getCustomSpeed() {
        if (this.sitCounter != 0) {
            return 0D;
        }
        double speed = switch (getTypeMoC()) {
            case 1, 4 -> 0.55D;
            case 2 -> 0.6D;
            default -> 0.5D;
        };

        if (this.sprintCounter > 0 && this.sprintCounter < 150) {
            speed *= 1.5D;
        }
        if (this.sprintCounter > 150) {
            speed *= 0.5D;
        }

        return speed;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide() && this.sprintCounter > 0 && this.sprintCounter < 150 && this.isVehicle()
                && this.random.nextInt(15) == 0) {
            MoCTools.buckleMobsNotPlayers(this, 3D, this.level());
        }

        // en ambos lados: el cliente del jinete calcula la velocidad de la montura
        if (this.sprintCounter > 0 && ++this.sprintCounter > 300) {
            this.sprintCounter = 0;
        }

        if (!this.level().isClientSide()) {
            if (getIsTamed() && !this.isVehicle() && getArmorType() >= 1 && this.random.nextInt(20) == 0) {
                Player player = this.level().getNearestPlayer(this, 3D);
                if (player != null && (!MoCConfig.enableOwnership || player.getUUID().equals(this.getOwnerId()))
                        && player.isShiftKeyDown()) {
                    sit();
                }
            }

            if (MoCConfig.elephantBulldozer && getIsTamed() && this.isVehicle() && getTusks() > 0) {
                int height = getTypeMoC() == 3 || getTypeMoC() == 4 ? 3 : 2;
                int damage = MoCTools.destroyBlocksInFront(this, 2D, this.getTusks(), height);
                checkTusks(damage);
            }
        } else { // contadores de animación, solo cliente
            if (this.tailCounter > 0 && ++this.tailCounter > 8) {
                this.tailCounter = 0;
            }

            if (this.random.nextInt(200) == 0) {
                this.tailCounter = 1;
            }

            if (this.trunkCounter > 0 && ++this.trunkCounter > 38) {
                this.trunkCounter = 0;
            }

            if (this.trunkCounter == 0 && this.random.nextInt(200) == 0) {
                this.trunkCounter = this.random.nextInt(10) + 1;
            }

            if (this.earCounter > 0 && ++this.earCounter > 30) {
                this.earCounter = 0;
            }

            if (this.random.nextInt(200) == 0) {
                this.earCounter = this.random.nextInt(20) + 1;
            }
        }

        if (this.sitCounter != 0 && ++this.sitCounter > 100) {
            this.sitCounter = 0;
        }
    }

    /** Rompe los colmillos gastados (el contador es un byte, como en el original). */
    private void checkTusks(int damage) {
        this.tuskUses += (byte) damage;
        if ((this.getTusks() == 1 && this.tuskUses > 59) || (this.getTusks() == 2 && this.tuskUses > 250)
                || (this.getTusks() == 3 && this.tuskUses > 1000)) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_TURTLE_HURT.get());
            setTusks(0);
        }
    }

    private void sit() {
        this.sitCounter = 1;
        if (!this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
        }
        this.getNavigation().stop();
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 0) { // sentarse
            this.sitCounter = 1;
            this.getNavigation().stop();
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof Player) {
            this.sitCounter = 0;
        }
    }

    private void consume(ItemStack stack, SoundEvent sound) {
        stack.shrink(1);
        MoCTools.playCustomSound(this, sound);
    }

    private void equipTusks(ItemStack stack, int tusks) {
        int damage = stack.getDamageValue();
        consume(stack, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
        dropTusks();
        this.tuskUses = (byte) damage;
        setTusks(tusks);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        final boolean client = this.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);
        final InteractionResult success = InteractionResult.SUCCESS;

        if (!stack.isEmpty() && !getIsTamed() && !getIsAdult() && stack.is(Items.CAKE)) {
            consume(stack, MoCSounds.ENTITY_GENERIC_EATING.get());
            this.tameProgress += 2;
            this.setHealth(getMaxHealth());
            if (!client && this.tameProgress >= 10) {
                MoCTools.tameWithName(player, this);
            }
            return success;
        }

        if (!stack.isEmpty() && !getIsTamed() && !getIsAdult() && stack.is(MoCItems.sugarlump.get())) {
            consume(stack, MoCSounds.ENTITY_GENERIC_EATING.get());
            this.tameProgress += 1;
            this.setHealth(getMaxHealth());
            if (!client && this.tameProgress >= 10) {
                setTamed(true);
                MoCTools.tameWithName(player, this);
            }
            return success;
        }

        if (!stack.isEmpty() && getIsTamed() && getIsAdult()) {
            if (getArmorType() == 0 && stack.is(MoCItems.elephantHarness.get())) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ROPING.get());
                setArmorType(1);
                return success;
            }
            if (getArmorType() >= 1 && (getStorage() == 0 || getStorage() == 1) && stack.is(MoCItems.elephantChest.get())) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ROPING.get());
                setStorage(getStorage() + 1);
                return success;
            }
            // tercer y cuarto cofre de los mamuts pequeños
            if (getTypeMoC() == 3 && getArmorType() >= 1 && (getStorage() == 2 || getStorage() == 3) && stack.is(Items.CHEST)) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ROPING.get());
                setStorage(getStorage() + 1);
                return success;
            }
            // la gualdrapa engalana al elefante indio con arnés
            if (getArmorType() == 1 && getTypeMoC() == 2 && stack.is(MoCItems.elephantGarment.get())) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ROPING.get());
                setArmorType(2);
                setTypeMoC(5);
                return success;
            }
            // el howdah se pone sobre la gualdrapa
            if (getArmorType() == 2 && getTypeMoC() == 5 && stack.is(MoCItems.elephantHowdah.get())) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ROPING.get());
                setArmorType(3);
                return success;
            }
            // plataforma para el mamut songhua con arnés
            if (getArmorType() == 1 && getTypeMoC() == 4 && stack.is(MoCItems.mammothPlatform.get())) {
                consume(stack, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
                setArmorType(3);
                return success;
            }
            if (stack.is(MoCItems.tusksWood.get())) {
                equipTusks(stack, 1);
                return success;
            }
            if (stack.is(MoCItems.tusksIron.get())) {
                equipTusks(stack, 2);
                return success;
            }
            if (stack.is(MoCItems.tusksDiamond.get())) {
                equipTusks(stack, 3);
                return success;
            }
        }

        if (player.isShiftKeyDown()) {
            initChest();
            Container container = storageContainer();
            if (container != null) {
                if (!client) {
                    openStorage(player, container);
                }
                return success;
            }
        }
        if (!stack.isEmpty() && getTusks() > 0 && stack.is(ItemTags.PICKAXES)) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GENERIC_ARMOR_OFF.get());
            dropTusks();
            return success;
        }

        if (getIsTamed() && getIsAdult() && getArmorType() >= 1 && this.sitCounter != 0) {
            if (!client && player.startRiding(this)) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                this.sitCounter = 0;
            }
            return success;
        }

        return super.mobInteract(player, hand);
    }

    private void initChest() {
        if (getStorage() > 0 && this.localelephantchest == null) {
            this.localelephantchest = new MoCAnimalChest("ElephantChest", 18);
        }

        if (getStorage() > 1 && this.localelephantchest2 == null) {
            this.localelephantchest2 = new MoCAnimalChest("ElephantChest", 18);
        }

        if (getStorage() > 2 && this.localelephantchest3 == null) {
            this.localelephantchest3 = new MoCAnimalChest("ElephantChest", 9);
        }

        if (getStorage() > 3 && this.localelephantchest4 == null) {
            this.localelephantchest4 = new MoCAnimalChest("ElephantChest", 9);
        }
    }

    /** Las alforjas unidas en un solo contenedor, o null si no lleva ninguna. */
    private Container storageContainer() {
        return switch (getStorage()) {
            case 1 -> this.localelephantchest;
            case 2 -> new CompoundContainer(this.localelephantchest, this.localelephantchest2);
            case 3 -> new CompoundContainer(new CompoundContainer(this.localelephantchest, this.localelephantchest2),
                    this.localelephantchest3);
            case 4 -> new CompoundContainer(new CompoundContainer(this.localelephantchest, this.localelephantchest2),
                    new CompoundContainer(this.localelephantchest3, this.localelephantchest4));
            default -> null;
        };
    }

    private void openStorage(Player player, Container container) {
        int rows = Math.min(6, Math.max(1, container.getContainerSize() / 9));
        MenuType<ChestMenu> type = switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, opener) -> new ChestMenu(type, id, inventory, container, rows),
                Component.literal("ElephantChest")));
    }

    /** Suelta los colmillos. */
    private void dropTusks() {
        if (this.level().isClientSide()) {
            return;
        }
        Item tusks = switch (getTusks()) {
            case 1 -> MoCItems.tusksWood.get();
            case 2 -> MoCItems.tusksIron.get();
            case 3 -> MoCItems.tusksDiamond.get();
            default -> null;
        };
        if (tusks != null) {
            ItemStack stack = new ItemStack(tusks);
            stack.setDamageValue(Math.max(0, this.tuskUses));
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
        }
        setTusks(0);
        this.tuskUses = 0;
    }

    @Override
    public boolean rideableEntity() {
        return true;
    }

    @Override
    public boolean checkSpawningBiome() {
        Holder<Biome> biome = this.level().getBiome(this.blockPosition());

        if (biome.is(Tags.Biomes.IS_SNOWY)) {
            setTypeMoC(3 + this.random.nextInt(2));
            return true;
        }
        if (biome.is(Tags.Biomes.IS_SANDY)) {
            setTypeMoC(1);
            return true;
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            setTypeMoC(2);
            return true;
        }
        if (biome.is(Tags.Biomes.IS_PLAINS) || biome.is(BiomeTags.IS_FOREST)) {
            setTypeMoC(1 + this.random.nextInt(2));
            return true;
        }
        return false;
    }

    @Override
    public float getSizeFactor() {
        float size = 1.25F;

        switch (getTypeMoC()) {
            case 4 -> size *= 1.2F;
            case 2, 5 -> size *= 0.80F;
            default -> {
            }
        }

        if (!getIsAdult()) {
            size = size * (getEdad() * 0.01F);
        }
        return size;
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setTusks(tag.getIntOr("Tusks", 0));
        setArmorType(tag.getIntOr("Harness", 0));
        setStorage(tag.getIntOr("Storage", 0));
        this.tuskUses = tag.getByteOr("TuskUses", (byte) 0);
        initChest();
        if (getStorage() > 0) {
            loadChest(this.localelephantchest, tag, "Items");
        }
        if (getStorage() >= 2) {
            loadChest(this.localelephantchest2, tag, "Items2");
        }
        if (getStorage() >= 3) {
            loadChest(this.localelephantchest3, tag, "Items3");
        }
        if (getStorage() >= 4) {
            loadChest(this.localelephantchest4, tag, "Items4");
        }
    }

    private void loadChest(MoCAnimalChest chest, ValueInput tag, String key) {
        chest.loadInventoryFromNBT(tag, key);
    }

    private void saveChest(MoCAnimalChest chest, ValueOutput tag, String key) {
        if (chest != null) {
            chest.saveInventoryToNBT(tag, key);
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tusks", getTusks());
        tag.putInt("Harness", getArmorType());
        tag.putInt("Storage", getStorage());
        tag.putByte("TuskUses", this.tuskUses);

        if (getStorage() > 0) {
            saveChest(this.localelephantchest, tag, "Items");
        }
        if (getStorage() >= 2) {
            saveChest(this.localelephantchest2, tag, "Items2");
        }
        if (getStorage() >= 3) {
            saveChest(this.localelephantchest3, tag, "Items3");
        }
        if (getStorage() >= 4) {
            saveChest(this.localelephantchest4, tag, "Items4");
        }
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(Items.BAKED_POTATO) || stack.is(Items.BREAD) || stack.is(MoCItems.haystack.get()));
    }

    @Override
    public boolean isMovementCeased() {
        return this.isVehicle() || this.sitCounter != 0;
    }

    @Override
    public void Riding() {
        if (this.isVehicle() && this.getVehicle() instanceof Player player) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(1.0D, 0.0D, 1.0D))) {
                if (!entity.isRemoved()) {
                    entity.playerTouch(player);
                }
            }
            if (player.isShiftKeyDown() && !this.level().isClientSide()) {
                if (this.sitCounter == 0) {
                    sit();
                }
                if (this.sitCounter >= 50) {
                    player.stopRiding();
                }
            }
        }
    }

    @Override
    public boolean isPushable() {
        return !this.isVehicle() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !this.isVehicle() && super.isPickable();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        double dist = switch (getTypeMoC()) {
            case 1, 3 -> 0.8D;
            case 2, 5 -> 0.1D;
            case 4 -> 1.2D;
            default -> 1.0D;
        };
        double angle = MoCTools.realAngle(this.yBodyRot - 90F) / 57.29578F;
        double x = this.getX() - (dist * Math.cos(angle));
        double z = this.getZ() - (dist * Math.sin(angle));
        double y = this.getY() + getMountedYOffset() + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(this).y;
        callback.accept(passenger, x, y, z);
    }

    @Override
    public double getMountedYOffset() {
        boolean sit = this.sitCounter != 0;
        double yOff = switch (getTypeMoC()) {
            case 1, 3 -> sit ? -0.05D : 0.55D;
            case 2, 5 -> sit ? -0.5D : -0.17D;
            case 4 -> sit ? 0.45D : 1.2D;
            default -> 0D;
        };
        return yOff + (this.getBbHeight() * 0.75D);
    }

    /** Evita daño por asfixia a causa de las cajas de colisión. */
    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_ELEPHANT_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_ELEPHANT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (!getIsAdult() && getEdad() < 80) {
            return MoCSounds.ENTITY_ELEPHANT_AMBIENT_BABY.get();
        }
        return MoCSounds.ENTITY_ELEPHANT_AMBIENT.get();
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return getCanSpawnHereCreature(level) && getCanSpawnHereLiving(level);
    }

    @Override
    public void dropMyStuff() {
        if (this.level().isClientSide()) {
            return;
        }
        dropTusks();
        if (getStorage() > 0) {
            MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.elephantChest.get()));
            MoCTools.dropInventory(this, this.localelephantchest);
            if (getStorage() >= 2) {
                MoCTools.dropInventory(this, this.localelephantchest2);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.elephantChest.get()));
            }
            if (getStorage() >= 3) {
                MoCTools.dropInventory(this, this.localelephantchest3);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(Items.CHEST));
            }
            if (getStorage() >= 4) {
                MoCTools.dropInventory(this, this.localelephantchest4);
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(Items.CHEST));
            }
            setStorage(0);
        }
        dropArmor();
    }

    @Override
    public void dropArmor() {
        if (this.level().isClientSide()) {
            return;
        }
        if (getArmorType() >= 1) {
            MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.elephantHarness.get()));
        }
        if (getTypeMoC() == 5 && getArmorType() >= 2) {
            MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.elephantGarment.get()));
            if (getArmorType() == 3) {
                MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.elephantHowdah.get()));
            }
            setTypeMoC(2);
        }
        if (getTypeMoC() == 4 && getArmorType() == 3) {
            MoCTools.dropCustomItem(this, this.level(), new ItemStack(MoCItems.mammothPlatform.get()));
        }
        setArmorType(0);
    }

    @Override
    public int nameYOffset() {
        int yOff = (int) ((100 / Math.max(1, getEdad())) * (getSizeFactor() * -110));
        if (getIsAdult()) {
            yOff = (int) (getSizeFactor() * -110);
        }
        if (this.sitCounter != 0) {
            yOff += 25;
        }
        return yOff;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (!super.hurtServer(serverLevel, source, amount)) {
            return false;
        }
        Entity entity = source.getEntity();
        if (!(entity instanceof LivingEntity living) || (getIsTamed() && entity instanceof Player)) {
            return false;
        }
        if (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this)) {
            return true;
        }
        if (entity != this && super.shouldAttackPlayers()) {
            setTarget(living);
        }
        return true;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        int damage = (int) Math.ceil(distance - 3F);
        if (damage <= 0) {
            return false;
        }
        damage /= 2;
        if (damage > 0) {
            this.hurt(source, damage);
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
        return damage > 0;
    }

    @Override
    public boolean isNotScared() {
        return getIsAdult() || getEdad() > 80 || getIsTamed();
    }
}
