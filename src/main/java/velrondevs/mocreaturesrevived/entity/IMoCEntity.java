package velrondevs.mocreaturesrevived.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Contrato común de las criaturas de Mo' Creatures. La variante (antes getType/setType)
 * se llama getTypeMoC/setTypeMoC para no chocar con {@link Entity#getType()}.
 */
public interface IMoCEntity {

    void selectType();

    String getPetName();

    void setPetName(String name);

    int getOwnerPetId();

    void setOwnerPetId(int petId);

    @Nullable
    UUID getOwnerId();

    boolean getIsTamed();

    boolean getIsAdult();

    void setAdult(boolean flag);

    int getTypeMoC();

    void setTypeMoC(int i);

    int getEdad();

    void setEdad(int i);

    ResourceLocation getTexture();

    boolean renderName();

    int nameYOffset();

    boolean canAttackTarget(LivingEntity entity);

    /** Criatura implacable que ataca a otras (lo usa la IA). */
    boolean isNotScared();

    /** Para desactivar el pathfinding y el deambular. */
    boolean isMovementCeased();

    boolean shouldAttackPlayers();

    int maxFlyingHeight();

    int minFlyingHeight();

    default boolean getIsGhost() {
        return false;
    }

    default boolean checkSpawningBiome() {
        return true;
    }

    /** Sincroniza animaciones entre servidor y cliente. */
    default void performAnimation(int i) {
    }

    default void makeEntityJump() {
    }

    default void makeEntityDive() {
    }

    default void forceEntityJump() {
    }

    default float getSizeFactor() {
        return 1.0F;
    }

    default float getAdjustedYOffset() {
        return 0F;
    }

    default float getAdjustedXOffset() {
        return 0F;
    }

    default float getAdjustedZOffset() {
        return 0F;
    }

    default float rollRotationOffset() {
        return 0F;
    }

    default float pitchRotationOffset() {
        return 0F;
    }

    default float yawRotationOffset() {
        return 0F;
    }

    default void setArmorType(int i) {
    }

    /** Sentado, para animaciones e IA. */
    default boolean getIsSitting() {
        return false;
    }

    default double getDivingDepth() {
        return 0D;
    }

    default boolean isDiving() {
        return false;
    }

    default boolean isFlyer() {
        return false;
    }

    default boolean getIsFlying() {
        return false;
    }

    default String getClazzString() {
        return EntityType.getKey(((Entity) this).getType()).toString();
    }
}
