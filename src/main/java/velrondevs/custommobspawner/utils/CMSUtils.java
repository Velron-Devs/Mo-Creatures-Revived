package velrondevs.custommobspawner.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.TagValueOutput;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CMSUtils {

    private CMSUtils() {
    }

    /** Domesticada o con dueño (vanilla, Mo' Creatures u otros mods con las claves NBT Owner/Tamed). */
    public static boolean isTamed(Entity entity) {
        if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        if (entity instanceof AbstractHorse horse && horse.isTamed()) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null) {
            return true;
        }
        if (entity instanceof IMoCEntity moc && moc.getIsTamed()) {
            return true;
        }
        CompoundTag tag = saveData(entity);
        if (!tag.getStringOr("Owner", "").isEmpty() || tag.read("Owner", UUIDUtil.CODEC).isPresent()) {
            return true;
        }
        return tag.getBooleanOr("Tamed", false);
    }

    /** El dueño coincide con el nombre de jugador dado. */
    public static boolean isOwnedBy(ServerLevel level, Entity entity, String playerName) {
        CompoundTag tag = saveData(entity);
        if (tag.getStringOr("Owner", "").equalsIgnoreCase(playerName)) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null) {
            return level.getServer().services().nameToIdCache().get(ownable.getOwnerReference().getUUID())
                    .map(profile -> profile.name().equalsIgnoreCase(playerName))
                    .orElse(false);
        }
        return false;
    }

    private static CompoundTag saveData(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    /** Luz de bloque (sin contar el cielo), como el original. */
    public static boolean isValidDespawnLightLevel(Entity entity, int minLight, int maxLight) {
        int light = entity.level().getBrightness(LightLayer.BLOCK, entity.blockPosition());
        if (maxLight == -1) {
            return true;
        }
        return light >= minLight && light <= maxLight;
    }

    /** Comprobación de oscuridad de las criaturas subterráneas. */
    public static boolean isValidUndergroundLightLevel(ServerLevelAccessor level, BlockPos pos, RandomSource random) {
        if (level.getBrightness(LightLayer.SKY, pos) > random.nextInt(32)) {
            return false;
        }
        int light = level.getLevel().isThundering() ? level.getMaxLocalRawBrightness(pos, 10) : level.getMaxLocalRawBrightness(pos);
        return light <= random.nextInt(8);
    }

    /** Ordena por valor de mayor a menor. */
    public static Map<String, Integer> sortByValue(Map<String, Integer> map) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue().reversed());
        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }
}
