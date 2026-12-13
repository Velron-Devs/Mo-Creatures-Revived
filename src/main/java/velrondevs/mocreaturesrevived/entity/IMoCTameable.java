package velrondevs.mocreaturesrevived.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import velrondevs.mocreaturesrevived.data.MoCPetData;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHeart;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * Criatura domesticable. La lógica que las tres bases domesticables repetían en 1.12.2
 * (propiedad, NBT de mascota, cría, partículas) vive aquí como métodos por defecto.
 */
public interface IMoCTameable extends IMoCEntity, OwnableEntity {

    boolean isRiderDisconnecting();

    void setRiderDisconnecting(boolean flag);

    void setTamed(boolean flag);

    void setOwnerId(@Nullable UUID uuid);

    /** Descarta la criatura (no hace nada si está domesticada y viva). */
    void setDead();

    /** Retira la criatura saltándose la protección de mascotas (antes "isDead = true"). */
    void discardForcedMoC();

    void setHasEaten(boolean flag);

    boolean getHasEaten();

    void setGestationTime(int time);

    int getGestationTime();

    void dropMyStuff();

    boolean isMyHealFood(ItemStack stack);

    boolean canBeTrappedInNet();

    /**
     * Interacciones comunes de mascota. Devuelve null si la subclase debe seguir
     * con sus propias interacciones.
     */
    @Nullable
    InteractionResult processTameInteract(Player player, InteractionHand hand);

    @Override
    @Nullable
    default EntityReference<LivingEntity> getOwnerReference() {
        UUID owner = getOwnerId();
        return owner == null ? null : EntityReference.of(owner);
    }

    default float getPetHealth() {
        return ((Mob) this).getHealth();
    }

    default String getOffspringClazz(IMoCTameable mate) {
        return "";
    }

    default int getOffspringTypeInt(IMoCTameable mate) {
        return 0;
    }

    default boolean compatibleMate(Entity mate) {
        return mate instanceof IMoCTameable;
    }

    /** Listo para empezar a criar. */
    default boolean readytoBreed() {
        Mob self = (Mob) this;
        return !self.isVehicle() && self.getVehicle() == null && getIsTamed() && getHasEaten() && getIsAdult();
    }

    /** Efecto de domesticación: corazones o humo. Solo visible en cliente. */
    default void playTameEffect(boolean success) {
        ParticleOptions particle = success ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; ++i) {
            addPetParticleMoC(particle);
        }
    }

    default void spawnHeart() {
        addPetParticleMoC(ParticleTypes.HEART);
    }

    private void addPetParticleMoC(ParticleOptions particle) {
        Mob self = (Mob) this;
        RandomSource rand = self.getRandom();
        double d0 = rand.nextGaussian() * 0.02D;
        double d1 = rand.nextGaussian() * 0.02D;
        double d2 = rand.nextGaussian() * 0.02D;
        float width = self.getBbWidth();
        self.level().addParticle(particle, self.getX() + rand.nextFloat() * width * 2.0F - width,
                self.getY() + 0.5D + rand.nextFloat() * self.getBbHeight(),
                self.getZ() + rand.nextFloat() * width * 2.0F - width, d0, d1, d2);
    }

    /** Falso si el jugador no puede interactuar con la mascota de otro. */
    default boolean checkOwnershipMoC(Player player, InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (!getIsTamed() || MoCTools.isThisPlayerAnOP(player)) {
            return true;
        }

        if (getIsGhost() && !stack.isEmpty() && stack.is(MoCItems.petamulet.get())) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.containerMenu.sendAllDataToRemote();
                player.sendSystemMessage(Component.literal("This pet does not belong to you.").withStyle(ChatFormatting.RED));
            }
            return false;
        }

        if (MoCConfig.enableOwnership && getOwnerId() != null && !player.getUUID().equals(getOwnerId())) {
            player.sendSystemMessage(Component.literal("This pet does not belong to you.").withStyle(ChatFormatting.RED));
            return false;
        }

        return true;
    }

    /**
     * Pergaminos de propietario, libertad y venta, y cambio de nombre. Devuelve null si
     * el objeto no es ninguno de ellos.
     *
     * @param ownerOnly devuelve éxito sin hacer nada si el jugador no es el dueño (bases acuática y ambiental).
     */
    @Nullable
    default InteractionResult processPetItemsMoC(Player player, InteractionHand hand, boolean ownerOnly) {
        final Mob self = (Mob) this;
        final boolean client = self.level().isClientSide();
        final ItemStack stack = player.getItemInHand(hand);

        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.scrollOfOwner.get()) && MoCConfig.enableResetOwnership
                && MoCTools.isThisPlayerAnOP(player)) {
            stack.shrink(1);
            if (!client) {
                removePetRecordMoC();
                setOwnerId(null);
            }
            return InteractionResult.SUCCESS;
        }

        if (ownerOnly && MoCConfig.enableOwnership && getOwnerId() != null && !player.getUUID().equals(getOwnerId())
                && !MoCTools.isThisPlayerAnOP(player)) {
            return InteractionResult.SUCCESS;
        }

        // cambia el nombre
        if (!client && !stack.isEmpty() && getIsTamed()
                && (stack.is(MoCItems.medallion.get()) || stack.is(Items.BOOK) || stack.is(Items.NAME_TAG))) {
            return MoCTools.tameWithName(player, this) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }

        // la libera
        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.scrollFreedom.get())) {
            stack.shrink(1);
            if (!client) {
                removePetRecordMoC();
                setOwnerId(null);
                setPetName("");
                dropMyStuff();
                setTamed(false);
            }
            return InteractionResult.SUCCESS;
        }

        // quita el dueño: cualquiera puede reclamarla poniéndole nombre
        if (!stack.isEmpty() && getIsTamed() && stack.is(MoCItems.scrollOfSale.get())) {
            stack.shrink(1);
            if (!client) {
                removePetRecordMoC();
                setOwnerId(null);
            }
            return InteractionResult.SUCCESS;
        }
        return null;
    }

    private void removePetRecordMoC() {
        MoCPetMapData mapData = MoCTools.getPetMapData();
        if (getOwnerPetId() != -1 && mapData != null) {
            mapData.removeOwnerPet(this, getOwnerPetId());
        }
    }

    default void saveTameDataMoC(ValueOutput tag) {
        tag.putBoolean("Tamed", getIsTamed());
        if (getOwnerId() != null) {
            tag.putString("OwnerUUID", getOwnerId().toString());
        }
        if (getOwnerPetId() != -1) {
            tag.putInt("PetId", getOwnerPetId());
        }
        MoCPetMapData mapData = MoCTools.getPetMapData();
        if (getIsTamed() && mapData != null && !((Mob) this).level().isClientSide()) {
            mapData.updateOwnerPet(this);
        }
    }

    default void loadTameDataMoC(ValueInput tag) {
        setTamed(tag.getBooleanOr("Tamed", false));
        String ownerText = tag.getStringOr("OwnerUUID", "");
        if (!ownerText.isEmpty()) {
            setOwnerId(UUID.fromString(ownerText));
        }
        Optional<Integer> petId = tag.getInt("PetId");
        petId.ifPresent(this::setOwnerPetId);
        MoCPetMapData mapData = MoCTools.getPetMapData();
        if (getIsTamed() && petId.isPresent() && mapData != null) {
            MoCPetData petData = mapData.getPetData(getOwnerId());
            if (petData != null) {
                ListTag list = petData.getOwnerRootNBT().getListOrEmpty("TamedList");
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag nbt = list.getCompoundOrEmpty(i);
                    if (nbt.getIntOr("PetId", 0) == petId.get()) {
                        nbt.putBoolean("InAmulet", false);
                        // si la entidad fue clonada, se elimina
                        if (nbt.contains("Cloned")) {
                            nbt.remove("Cloned");
                            setTamed(false);
                            setDead();
                        }
                    }
                }
            } else { // no hay datos de mascota: se reinicia el PetId
                setOwnerPetId(-1);
            }
        }
    }

    /** Código de cría. */
    default void doBreedingMoC() {
        final Mob self = (Mob) this;
        int i = 0;

        List<Entity> list = self.level().getEntities(self, self.getBoundingBox().expandTowards(8D, 3D, 8D));
        for (Entity entity : list) {
            if (compatibleMate(entity)) {
                i++;
            }
        }

        if (i > 1) {
            return;
        }

        List<Entity> list1 = self.level().getEntities(self, self.getBoundingBox().expandTowards(4D, 2D, 4D));
        for (Entity mate : list1) {
            if (!compatibleMate(mate) || mate == self) {
                continue;
            }

            if (!readytoBreed()) {
                return;
            }

            IMoCTameable other = (IMoCTameable) mate;
            if (!other.readytoBreed()) {
                return;
            }

            setGestationTime(getGestationTime() + 1);
            if (!self.level().isClientSide()) {
                MoCTools.sendToAllAround(self, new MoCMessageHeart(self.getId()));
            }

            if (getGestationTime() <= 50) {
                continue;
            }

            Mob offspring = MoCTools.createMoCEntity(self.level(), getOffspringClazz(other));
            if (offspring instanceof IMoCTameable baby) {
                offspring.setPos(self.getX(), self.getY(), self.getZ());
                self.level().addFreshEntity(offspring);
                baby.setAdult(false);
                baby.setEdad(35);
                baby.setTamed(true);
                baby.setOwnerId(getOwnerId());
                baby.setTypeMoC(getOffspringTypeInt(other));

                Player owner = getOwnerId() == null ? null : self.level().getPlayerByUUID(getOwnerId());
                if (owner != null) {
                    MoCTools.tameWithName(owner, baby);
                }
            }
            MoCTools.playCustomSound(self, SoundEvents.CHICKEN_EGG);

            setHasEaten(false);
            setGestationTime(0);
            other.setHasEaten(false);
            other.setGestationTime(0);
            break;
        }
    }
}
