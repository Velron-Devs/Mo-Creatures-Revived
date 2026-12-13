package velrondevs.mocreaturesrevived.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mascotas de todos los jugadores; se guarda en los datos globales del mundo
 * ({@code data/mocreaturesrevived/pets.dat}, con las mismas claves que en 1.21.1).
 */
public class MoCPetMapData extends SavedData {

    /** Archivo de 1.21.1, en {@code data/}: se lee una vez si todavía no existe el nuevo. */
    private static final String LEGACY_FILE = MoCreaturesRevived.MOD_ID + ".dat";

    public static final SavedDataType<MoCPetMapData> TYPE = new SavedDataType<>(MoCreaturesRevived.id("pets"),
            MoCPetMapData::new, CompoundTag.CODEC.xmap(MoCPetMapData::load, MoCPetMapData::save));

    private final Map<UUID, MoCPetData> petMap = new HashMap<>();

    /** Datos de mascotas del servidor en marcha, o null si no hay servidor (cliente remoto). */
    public static MoCPetMapData get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : get(server);
    }

    public static MoCPetMapData get(MinecraftServer server) {
        SavedDataStorage storage = server.getDataStorage();
        MoCPetMapData data = storage.get(TYPE);
        if (data == null) {
            data = loadLegacy(server);
            storage.set(TYPE, data);
        }
        return data;
    }

    private static MoCPetMapData loadLegacy(MinecraftServer server) {
        Path file = server.getWorldPath(LevelResource.DATA).resolve(LEGACY_FILE);
        if (Files.exists(file)) {
            try {
                return load(NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data"));
            } catch (IOException e) {
                MoCreaturesRevived.LOGGER.error("No se pudieron leer las mascotas guardadas en {}", file, e);
            }
        }
        return new MoCPetMapData();
    }

    public MoCPetData getPetData(UUID ownerUniqueId) {
        return this.petMap.get(ownerUniqueId);
    }

    public Map<UUID, MoCPetData> getPetMap() {
        return this.petMap;
    }

    public boolean removeOwnerPet(IMoCTameable pet, int petId) {
        MoCPetData petData = this.petMap.get(pet.getOwnerId());
        if (petData != null && petData.removePet(petId)) {
            this.setDirty();
            pet.setOwnerPetId(-1);
            return true;
        }
        return false;
    }

    public void updateOwnerPet(IMoCTameable pet) {
        UUID owner = pet.getOwnerId();
        if (owner == null) {
            return;
        }
        this.setDirty();
        if (pet.getOwnerPetId() == -1 || this.petMap.get(owner) == null) {
            MoCPetData petData = this.petMap.computeIfAbsent(owner, key -> new MoCPetData());
            pet.setOwnerPetId(petData.addPet(pet));
        } else {
            MoCPetData petData = this.petMap.get(owner);
            ListTag tag = petData.getTamedList();
            int id = pet.getOwnerPetId();
            Entity entity = (Entity) pet;
            for (int i = 0; i < tag.size(); i++) {
                CompoundTag nbt = tag.getCompoundOrEmpty(i);
                if (nbt.getIntOr("PetId", 0) == id) {
                    // actualiza lo que necesitan los comandos
                    nbt.put("Pos", newDoubleNBTList(entity.getX(), entity.getY(), entity.getZ()));
                    nbt.putInt("ChunkX", entity.chunkPosition().x());
                    nbt.putInt("ChunkY", entity.getBlockY() >> 4);
                    nbt.putInt("ChunkZ", entity.chunkPosition().z());
                    nbt.putString("Dimension", entity.level().dimension().identifier().toString());
                    nbt.putInt("PetId", id);
                }
            }
        }
    }

    protected ListTag newDoubleNBTList(double... values) {
        ListTag list = new ListTag();
        for (double value : values) {
            list.add(DoubleTag.valueOf(value));
        }
        return list;
    }

    public boolean isExistingPet(UUID owner, IMoCTameable pet) {
        MoCPetData petData = getPetData(owner);
        if (petData != null) {
            ListTag tag = petData.getTamedList();
            for (int i = 0; i < tag.size(); i++) {
                if (tag.getCompoundOrEmpty(i).getIntOr("PetId", 0) == pet.getOwnerPetId()) {
                    return true;
                }
            }
        }
        return false;
    }

    public void forceSave() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            this.setDirty();
            server.getDataStorage().saveAndJoin();
        }
    }

    private static MoCPetMapData load(CompoundTag compound) {
        MoCPetMapData data = new MoCPetMapData();
        for (String key : compound.keySet()) {
            compound.getCompound(key)
                    .ifPresent(owner -> data.petMap.put(UUID.fromString(key), new MoCPetData(owner)));
        }
        return data;
    }

    private CompoundTag save() {
        CompoundTag compound = new CompoundTag();
        for (Map.Entry<UUID, MoCPetData> ownerEntry : this.petMap.entrySet()) {
            compound.put(ownerEntry.getKey().toString(), ownerEntry.getValue().getOwnerRootNBT());
        }
        return compound;
    }
}
