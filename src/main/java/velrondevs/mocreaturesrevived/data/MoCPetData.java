package velrondevs.mocreaturesrevived.data;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

import java.util.ArrayList;
import java.util.BitSet;

/** Lista de mascotas de un jugador. */
public class MoCPetData {

    private final CompoundTag ownerData;
    private final ListTag tamedList;
    private final BitSet idMap = new BitSet(Long.SIZE << 4);
    private final ArrayList<Integer> usedPetIds = new ArrayList<>();

    public MoCPetData() {
        this.ownerData = new CompoundTag();
        this.tamedList = new ListTag();
        this.ownerData.put("TamedList", this.tamedList);
    }

    public MoCPetData(CompoundTag nbt) {
        this.ownerData = nbt;
        this.tamedList = nbt.getListOrEmpty("TamedList");
        this.ownerData.put("TamedList", this.tamedList);
        this.loadPetDataMap(nbt.getCompoundOrEmpty("PetIdData"));
    }

    public int addPet(IMoCTameable pet) {
        Entity entity = (Entity) pet;
        CompoundTag petNBT = MoCTools.getEntityData(entity);
        int id = getNextFreePetId();
        petNBT.putInt("PetId", id);
        CompoundTag petData = petNBT.copy();
        petData.putInt("ChunkX", entity.chunkPosition().x());
        petData.putInt("ChunkY", SectionPos.blockToSectionCoord(entity.getBlockY()));
        petData.putInt("ChunkZ", entity.chunkPosition().z());
        petData.putString("Dimension", entity.level().dimension().identifier().toString());
        petData.putString("EntityId", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        this.tamedList.add(petData);
        this.ownerData.put("PetIdData", savePetDataMap());
        return id;
    }

    public boolean removePet(int id) {
        for (int i = 0; i < this.tamedList.size(); i++) {
            CompoundTag nbt = this.tamedList.getCompoundOrEmpty(i);
            if (nbt.contains("PetId") && nbt.getIntOr("PetId", 0) == id) {
                this.tamedList.remove(i);
                this.usedPetIds.remove(Integer.valueOf(id));
                this.idMap.clear(id); // libera el bit para reutilizarlo
                if (this.usedPetIds.isEmpty()) {
                    this.idMap.clear(); // evita que el ID 0 quede inutilizable
                }
                this.ownerData.put("PetIdData", savePetDataMap());
                return true;
            }
        }
        return false;
    }

    public CompoundTag getPetData(int id) {
        for (int i = 0; i < this.tamedList.size(); i++) {
            CompoundTag nbt = this.tamedList.getCompoundOrEmpty(i);
            if (nbt.contains("PetId") && nbt.getIntOr("PetId", 0) == id) {
                return nbt;
            }
        }
        return null;
    }

    public CompoundTag getOwnerRootNBT() {
        return this.ownerData;
    }

    public ListTag getTamedList() {
        return this.tamedList;
    }

    public String getOwner() {
        return this.ownerData.getStringOr("Owner", "");
    }

    public boolean getInAmulet(int petId) {
        CompoundTag petData = getPetData(petId);
        return petData != null && petData.getBooleanOr("InAmulet", false);
    }

    public void setInAmulet(int petId, boolean flag) {
        CompoundTag petData = getPetData(petId);
        if (petData != null) {
            petData.putBoolean("InAmulet", flag);
        }
    }

    /** Siguiente ID de mascota libre. */
    public int getNextFreePetId() {
        int next = 0;
        while (true) {
            next = this.idMap.nextClearBit(next);
            if (this.usedPetIds.contains(next)) {
                this.idMap.set(next);
            } else {
                this.usedPetIds.add(next);
                return next;
            }
        }
    }

    public CompoundTag savePetDataMap() {
        int[] data = new int[(this.idMap.length() + Integer.SIZE - 1) / Integer.SIZE];
        CompoundTag dataMap = new CompoundTag();
        for (int i = 0; i < data.length; i++) {
            int val = 0;
            for (int j = 0; j < Integer.SIZE; j++) {
                val |= this.idMap.get(i * Integer.SIZE + j) ? (1 << j) : 0;
            }
            data[i] = val;
        }
        dataMap.putIntArray("PetIdArray", data);
        return dataMap;
    }

    public void loadPetDataMap(CompoundTag compoundTag) {
        int[] intArray = compoundTag.getIntArray("PetIdArray").orElseGet(() -> new int[0]);
        for (int i = 0; i < intArray.length; i++) {
            for (int j = 0; j < Integer.SIZE; j++) {
                this.idMap.set(i * Integer.SIZE + j, (intArray[i] & (1 << j)) != 0);
            }
        }
        // rellena los IDs usados
        int next = 0;
        while (true) {
            next = this.idMap.nextClearBit(next);
            if (!this.usedPetIds.contains(next)) {
                this.usedPetIds.add(next);
            } else {
                break;
            }
        }
    }
}
