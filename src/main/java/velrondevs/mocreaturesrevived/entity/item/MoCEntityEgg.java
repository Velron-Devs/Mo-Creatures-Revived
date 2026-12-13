package velrondevs.mocreaturesrevived.entity.item;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityMediumFish;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntitySmallFish;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import javax.annotation.Nullable;

public class MoCEntityEgg extends Mob {

    private static final EntityDataAccessor<Integer> EGG_TYPE = SynchedEntityData.defineId(MoCEntityEgg.class, EntityDataSerializers.INT);
    private int tCounter;
    private int lCounter;

    public MoCEntityEgg(EntityType<? extends MoCEntityEgg> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D);
    }

    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/egg.png");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EGG_TYPE, 0);
    }

    public int getEggType() {
        return this.entityData.get(EGG_TYPE);
    }

    public void setEggType(int eggType) {
        this.entityData.set(EGG_TYPE, eggType);
    }

    public int getSize() {
        if (getEggType() == 30 || getEggType() == 31) {
            return 170;
        }
        return 100;
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void playerTouch(Player player) {
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        int type = getEggType();
        if (type == 30) {
            type = 31; // huevo de avestruz robado
        }
        if (this.lCounter > 10 && player.getInventory().add(MoCItemEgg.stackOf(type))) {
            this.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                    (((this.random.nextFloat() - this.random.nextFloat()) * 0.7F) + 1.0F) * 2.0F);
            player.take(this, 1);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        if (this.random.nextInt(20) == 0) {
            this.lCounter++;
        }
        if (this.lCounter > 500 && this.level().getNearestPlayer(this, 24D) == null) {
            this.discard();
            return;
        }

        int type = getEggType();
        boolean aquatic = isInWater() && (type < 12 || type > 69);
        boolean land = !isInWater() && type > 20;
        if ((aquatic || land) && this.random.nextInt(20) == 0) {
            this.tCounter++;
            if (this.tCounter % 5 == 0) {
                this.setDeltaMovement(this.getDeltaMovement().add(0D, 0.2D, 0D));
                this.needsSync = true;
            }
            if (this.tCounter == 5) {
                notifyEggHatching();
            }
            if (this.tCounter >= 30) {
                if (aquatic) {
                    hatchAquatic(type);
                } else {
                    hatchLand(type);
                }
                MoCTools.playCustomSound(this, SoundEvents.CHICKEN_EGG);
                this.discard();
            }
        }
    }

    private void hatchAquatic(int type) {
        if (type <= 10) { // fishy
            tameByNearestPlayer(spawnHatchling(MoCEntityTypes.FISHY.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), type, 30));
        } else if (type == 11) { // tiburón
            tameByNearestPlayer(spawnHatchling(MoCEntityTypes.SHARK.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), 0, 30));
        } else if (type == 90) { // piraña
            tameByNearestPlayer(spawnHatchling(MoCEntityTypes.PIRANHA.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), 0, 30));
        } else if (type >= 80 && type < 80 + MoCEntitySmallFish.fishNames.length) {
            tameByNearestPlayer(spawnHatchling(MoCEntitySmallFish.createEntity(this.level(), type - 79), 0, 30));
        } else if (type >= 70 && type < 70 + MoCEntityMediumFish.fishNames.length) {
            tameByNearestPlayer(spawnHatchling(MoCEntityMediumFish.createEntity(this.level(), type - 69), 0, 30));
        }
    }

    private void hatchLand(int type) {
        if (type > 20 && type < 29) { // serpientes
            tameByNearestPlayer(spawnHatchling(MoCEntityTypes.SNAKE.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), type - 20, 50));
        }
        if (type == 30 || type == 31 || type == 32) { // avestruces: 30 salvaje, 31 robado, 32 del Nether
            int variant = 1;
            if (this.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, this.blockPosition()) || type == 32) {
                variant = 5;
            }
            Mob ostrich = spawnHatchling(MoCEntityTypes.OSTRICH.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), variant, 35);
            if (ostrich != null) {
                ostrich.setHealth(ostrich.getMaxHealth());
            }
            if (type == 31) { // solo el huevo robado nace domesticado
                tameByNearestPlayer(ostrich);
            }
        }
        if (type == 33) { // komodo
            tameByNearestPlayer(spawnHatchling(MoCEntityTypes.KOMODO_DRAGON.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), 0, 30));
        }
        if (type > 40 && type < 46) { // escorpiones 41-45
            hatchYoungPet(MoCEntityTypes.PET_SCORPION.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), type - 40, 0);
        }
        if (type > 49 && type < 62) { // wyverns 50-61
            hatchYoungPet(MoCEntityTypes.WYVERN.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), type - 49, 30);
        }
        if (type > 61 && type < 66) { // mantícoras 62-65
            hatchYoungPet(MoCEntityTypes.MANTICORE_PET.get().create(this.level(), EntitySpawnReason.MOB_SUMMONED), type - 61, 30);
        }
    }

    private void hatchYoungPet(@Nullable Mob pet, int variant, int edad) {
        if (pet == null) {
            return;
        }
        if (pet instanceof IMoCEntity creature) {
            creature.setAdult(false);
        }
        spawnHatchling(pet, variant, edad);
        pet.setHealth(pet.getMaxHealth());
        tameByNearestPlayer(pet);
    }

    /** Coloca la cría; variante o edad a 0 significa que no se fijan. */
    @Nullable
    private Mob spawnHatchling(@Nullable Mob mob, int variant, int edad) {
        if (mob == null) {
            return null;
        }
        mob.setPos(this.getX(), this.getY(), this.getZ());
        if (mob instanceof IMoCEntity creature) {
            if (variant > 0) {
                creature.setTypeMoC(variant);
            }
            if (edad > 0) {
                creature.setEdad(edad);
            }
        }
        this.level().addFreshEntity(mob);
        return mob;
    }

    private void tameByNearestPlayer(@Nullable Mob mob) {
        Player player = this.level().getNearestPlayer(this, 24D);
        if (player != null && mob instanceof IMoCTameable tameable) {
            MoCTools.tameWithName(player, tameable);
        }
    }

    private void notifyEggHatching() {
        Player player = this.level().getNearestPlayer(this, 24D);
        if (player != null) {
            player.sendSystemMessage(Component.translatable("msg.mocreaturesrevived.egg_hatching",
                    (int) this.getX(), (int) this.getY(), (int) this.getZ()));
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setEggType(tag.getIntOr("EggType", 0));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("EggType", getEggType());
    }
}
