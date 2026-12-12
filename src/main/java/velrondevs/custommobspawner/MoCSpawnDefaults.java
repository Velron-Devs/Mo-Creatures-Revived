package velrondevs.custommobspawner;

import net.minecraft.resources.ResourceLocation;
import velrondevs.custommobspawner.biomes.MoCBiomeGroups;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.datamap.MoCSpawnData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.BEACH;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.DEAD;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.FOREST;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.HILLS;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.JUNGLE;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.MESA;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.MOUNTAIN;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.NETHER;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.OCEAN;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.PLAINS;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.RIVER;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.SANDY;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.SNOWY;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.SPOOKY;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.SWAMP;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.WASTELAND;
import static velrondevs.custommobspawner.biomes.MoCBiomeGroups.WATER;

/**
 * Valores de aparición por defecto de cada entidad (copiados de {@code init/MoCEntities} del original).
 * El DataMapProvider del datagen recorre {@link #entries()} y escribe cada {@code id -> data}.
 */
public final class MoCSpawnDefaults {

    /**
     * @param name nombre original ("BlackBear"), usado en comandos y config
     * @param id   id de la entidad
     * @param data valor del data map
     */
    public record Entry(String name, ResourceLocation id, MoCSpawnData data) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        // Ambientales
        ambient("Ant", 4, 7, 1, 4, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        ambient("Bee", 3, 6, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS);
        ambient("ButterFly", 3, 8, 1, 3, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS);
        ambient("Crab", 2, 8, 1, 2, BEACH, WATER);
        ambient("Cricket", 2, 8, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP);
        ambient("DragonFly", 2, 6, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP, BEACH);
        ambient("Firefly", 3, 8, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP);
        ambient("Fly", 2, 8, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        ambient("Maggot", 2, 8, 1, 2, FOREST, JUNGLE, PLAINS, SWAMP);
        ambient("Snail", 2, 7, 1, 2, FOREST, JUNGLE, PLAINS);
        ambient("Roach", 2, 8, 1, 2, FOREST, JUNGLE, PLAINS, SWAMP);

        // Criaturas
        creature("BlackBear", 4, 6, 1, 3, FOREST, HILLS, MESA, MOUNTAIN, PLAINS);
        creature("GrizzlyBear", 4, 6, 1, 2, FOREST, HILLS, MESA, MOUNTAIN, PLAINS);
        creature("WildPolarBear", 4, 6, 1, 2, SNOWY);
        creature("PandaBear", 4, 6, 1, 3, FOREST, HILLS, MESA, PLAINS);
        creature("Bird", 4, 15, 2, 3, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS);
        creature("Boar", 3, 8, 2, 2, FOREST, JUNGLE, PLAINS);
        creature("Bunny", 4, 8, 2, 3, FOREST, JUNGLE, PLAINS, SNOWY);
        creature("Crocodile", 2, 6, 1, 2, SWAMP);
        creature("Deer", 2, 8, 1, 2, FOREST, PLAINS);
        creature("Duck", 3, 8, 1, 2, FOREST, JUNGLE, PLAINS);
        creature("Elephant", 3, 4, 1, 1, SANDY, FOREST, PLAINS, SNOWY);
        creature("Ent", 3, 4, 1, 2, FOREST, JUNGLE, PLAINS);
        creature("Fox", 2, 8, 1, 1, FOREST, JUNGLE, PLAINS, SNOWY);
        creature("Goat", 2, 8, 1, 3, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS);
        creature("Kitty", 3, 8, 1, 2, PLAINS);
        creature("KomodoDragon", 2, 8, 1, 2, SWAMP);
        creature("Leopard", 4, 6, 1, 2, HILLS, JUNGLE, MOUNTAIN, SNOWY);
        creature("Lion", 4, 6, 1, 2, JUNGLE, PLAINS);
        creature("Mole", 3, 7, 1, 2, FOREST, PLAINS);
        creature("Mouse", 2, 7, 1, 2, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS);
        creature("Ostrich", 3, 4, 1, 1, SANDY, PLAINS);
        creature("Panther", 4, 6, 1, 2, FOREST, HILLS, JUNGLE, MOUNTAIN);
        creature("Raccoon", 2, 8, 1, 2, FOREST, HILLS, MESA, MOUNTAIN, PLAINS);
        creature("Snake", 3, 8, 1, 2, SANDY, FOREST, HILLS, JUNGLE, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        creature("Tiger", 4, 6, 1, 2, FOREST, JUNGLE, PLAINS);
        creature("Turkey", 2, 8, 1, 2, PLAINS);
        creature("Turtle", 3, 6, 1, 2, JUNGLE, SWAMP);
        creature("WildHorse", 4, 8, 1, 4, FOREST, HILLS, MESA, MOUNTAIN, PLAINS);
        creature("Wyvern", 3, 8, 1, 3);

        // Acuáticas
        water("Bass", 4, 10, 1, 4, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("Cod", 4, 10, 1, 4, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("Dolphin", 3, 6, 2, 4, BEACH, WATER, OCEAN, RIVER);
        water("Fishy", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("JellyFish", 4, 8, 1, 4, WATER, OCEAN, RIVER);
        water("Salmon", 4, 10, 1, 4, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("Piranha", 4, 4, 1, 3, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("MantaRay", 3, 10, 1, 2, OCEAN);
        water("StingRay", 3, 10, 1, 2, SWAMP, WATER, RIVER);
        water("Shark", 3, 6, 1, 2, WATER, OCEAN, RIVER);
        water("Anchovy", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("AngelFish", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN, RIVER);
        water("Angler", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN);
        water("ClownFish", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN);
        water("GoldFish", 6, 12, 1, 6, BEACH, SWAMP, WATER, RIVER);
        water("HippoTang", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN);
        water("Manderin", 6, 12, 1, 6, BEACH, SWAMP, WATER, OCEAN);

        // Monstruos
        monster("BigGolem", 1, 3, 1, 1, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        monster("FlameWraith", 3, 5, 1, 2, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, NETHER, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("HellRat", 4, 6, 1, 4, NETHER, DEAD, SPOOKY);
        monster("HorseMob", 3, 8, 1, 3, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, NETHER, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("MiniGolem", 2, 6, 1, 3, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        monster("GreenOgre", 3, 8, 1, 2, SANDY, FOREST, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("FireOgre", 3, 6, 1, 2, SANDY, FOREST, JUNGLE, HILLS, MESA, MOUNTAIN, NETHER, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("CaveOgre", 3, 5, 1, 2, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("Rat", 2, 7, 1, 2, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        monster("Scorpion", 3, 6, 1, 3, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, NETHER, PLAINS, SWAMP, WASTELAND);
        monster("SilverSkeleton", 4, 6, 1, 4, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("Werewolf", 3, 8, 1, 4, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        monster("Wraith", 3, 6, 1, 4, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND, DEAD, SPOOKY);
        monster("WWolf", 3, 8, 1, 3, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MESA, MOUNTAIN, PLAINS, SWAMP, WASTELAND);
        monster("Manticore", 3, 8, 1, 3, SANDY, FOREST, SNOWY, JUNGLE, HILLS, MOUNTAIN, PLAINS, SWAMP, WASTELAND, NETHER, DEAD, SPOOKY);
    }

    private MoCSpawnDefaults() {
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    private static void ambient(String name, int maxChunk, int weight, int min, int max, String... groups) {
        add(name, EntitySpawnType.AMBIENT, maxChunk, weight, min, max, groups);
    }

    private static void creature(String name, int maxChunk, int weight, int min, int max, String... groups) {
        add(name, EntitySpawnType.CREATURE, maxChunk, weight, min, max, groups);
    }

    private static void water(String name, int maxChunk, int weight, int min, int max, String... groups) {
        add(name, EntitySpawnType.WATER_CREATURE, maxChunk, weight, min, max, groups);
    }

    private static void monster(String name, int maxChunk, int weight, int min, int max, String... groups) {
        add(name, EntitySpawnType.MONSTER, maxChunk, weight, min, max, groups);
    }

    private static void add(String name, EntitySpawnType type, int maxChunk, int weight, int min, int max, String... groups) {
        String path = name.toLowerCase(Locale.ROOT);
        MoCSpawnData data = new MoCSpawnData(type, weight, min, max, maxChunk, true, MoCBiomeGroups.refs(groups), -1, -1, wyvernLair(path));
        ENTRIES.add(new Entry(name, ResourceLocation.fromNamespaceAndPath(MoCreaturesRevived.MOD_ID, path), data));
    }

    /** Lista de aparición propia del bioma de la guarida de wyverns del original. */
    private static Optional<MoCSpawnData.Weights> wyvernLair(String path) {
        return switch (path) {
            case "bunny" -> Optional.of(new MoCSpawnData.Weights(6, 2, 3));
            case "dragonfly" -> Optional.of(new MoCSpawnData.Weights(8, 2, 3));
            case "snake" -> Optional.of(new MoCSpawnData.Weights(6, 1, 2));
            case "wyvern" -> Optional.of(new MoCSpawnData.Weights(10, 1, 4));
            default -> Optional.empty();
        };
    }
}
