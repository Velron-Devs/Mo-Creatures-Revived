package velrondevs.mocreaturesrevived.data;

import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Mascotas de todos los jugadores; se guarda en el overworld. */
public class MoCPetMapData extends SavedData {

    private static final String DATA_NAME = MoCreaturesRevived.MOD_ID;

    private final Map<UUID, MoCPetData> petMap = new HashMap<>();

    /** Datos de mascotas del servidor en marcha, o null si no hay servidor (cliente remoto). */
    public static MoCPetMapData get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : get(server);
    }

    public static MoCPetMapData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(MoCPetMapData::new, MoCPetMapData::load), DATA_NAME);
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
                CompoundTag nbt = tag.getCompound(i);
                if (nbt.getInt("PetId") == id) {
                    // actualiza lo que necesitan los comandos
                    nbt.put("Pos", newDoubleNBTList(entity.getX(), entity.getY(), entity.getZ()));
                    nbt.putInt("ChunkX", entity.chunkPosition().x);
                    nbt.putInt("ChunkY", entity.getBlockY() >> 4);
                    nbt.putInt("ChunkZ", entity.chunkPosition().z);
                    nbt.putString("Dimension", entity.level().dimension().location().toString());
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
                if (tag.getCompound(i).getInt("PetId") == pet.getOwnerPetId()) {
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
            server.overworld().getDataStorage().save();
        }
    }

    public static MoCPetMapData load(CompoundTag compound, HolderLookup.Provider registries) {
        MoCPetMapData data = new MoCPetMapData();
        for (String key : compound.getAllKeys()) {
            if (compound.contains(key, Tag.TAG_COMPOUND)) {
                data.petMap.put(UUID.fromString(key), new MoCPetData(compound.getCompound(key)));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag compound, HolderLookup.Provider registries) {
        for (Map.Entry<UUID, MoCPetData> ownerEntry : this.petMap.entrySet()) {
            compound.put(ownerEntry.getKey().toString(), ownerEntry.getValue().getOwnerRootNBT());
        }
        return compound;
    }
}
