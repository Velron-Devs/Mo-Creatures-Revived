package velrondevs.custommobspawner.biomes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Grupos de biomas (sustituyen a los tipos de {@code BiomeDictionary}). Cada grupo es un tag de bioma
 * {@code mocreaturesrevived:moc_group/<nombre>} que el datagen debe generar con {@link #defaults()}.
 */
public final class MoCBiomeGroups {

    public static final String PREFIX = "moc_group/";

    public static final String BEACH = "beach";
    public static final String DEAD = "dead";
    public static final String FOREST = "forest";
    public static final String HILLS = "hills";
    public static final String JUNGLE = "jungle";
    public static final String MESA = "mesa";
    public static final String MOUNTAIN = "mountain";
    public static final String NETHER = "nether";
    public static final String OCEAN = "ocean";
    public static final String PLAINS = "plains";
    public static final String RIVER = "river";
    public static final String SANDY = "sandy";
    public static final String SNOWY = "snowy";
    public static final String SPOOKY = "spooky";
    public static final String SWAMP = "swamp";
    public static final String WASTELAND = "wasteland";
    public static final String WATER = "water";

    /** Contenido por defecto de un grupo: tags incluidos y biomas sueltos. */
    public record Group(TagKey<Biome> tag, List<TagKey<Biome>> tags, List<ResourceKey<Biome>> biomes) {
    }

    private static final Map<String, Group> DEFAULTS = new LinkedHashMap<>();

    static {
        add(BEACH, List.of(BiomeTags.IS_BEACH), List.of(Biomes.STONY_SHORE));
        add(DEAD, List.of(Tags.Biomes.IS_DEAD), List.of());
        add(FOREST, List.of(BiomeTags.IS_FOREST, BiomeTags.IS_TAIGA, Tags.Biomes.IS_FOREST), List.of());
        add(HILLS, List.of(BiomeTags.IS_HILL), List.of());
        add(JUNGLE, List.of(BiomeTags.IS_JUNGLE), List.of());
        add(MESA, List.of(BiomeTags.IS_BADLANDS), List.of());
        add(MOUNTAIN, List.of(BiomeTags.IS_MOUNTAIN, Tags.Biomes.IS_MOUNTAIN), List.of(Biomes.WINDSWEPT_HILLS));
        add(NETHER, List.of(BiomeTags.IS_NETHER), List.of());
        add(OCEAN, List.of(BiomeTags.IS_OCEAN), List.of());
        add(PLAINS, List.of(Tags.Biomes.IS_PLAINS, BiomeTags.IS_SAVANNA), List.of());
        add(RIVER, List.of(BiomeTags.IS_RIVER), List.of());
        add(SANDY, List.of(Tags.Biomes.IS_DESERT, BiomeTags.IS_BADLANDS), List.of());
        add(SNOWY, List.of(Tags.Biomes.IS_SNOWY), List.of());
        add(SPOOKY, List.of(Tags.Biomes.IS_SPOOKY), List.of(Biomes.DARK_FOREST));
        add(SWAMP, List.of(Tags.Biomes.IS_SWAMP), List.of());
        add(WASTELAND, List.of(Tags.Biomes.IS_WASTELAND), List.of(Biomes.SNOWY_PLAINS, Biomes.ICE_SPIKES));
        add(WATER, List.of(BiomeTags.IS_OCEAN, BiomeTags.IS_RIVER), List.of());
    }

    private MoCBiomeGroups() {
    }

    private static void add(String name, List<TagKey<Biome>> tags, List<ResourceKey<Biome>> biomes) {
        DEFAULTS.put(name, new Group(tagKey(name), tags, biomes));
    }

    /** Grupos por defecto, en orden estable, para el datagen de tags de bioma. */
    public static Map<String, Group> defaults() {
        return DEFAULTS;
    }

    public static TagKey<Biome> tagKey(String group) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(MoCreaturesRevived.MOD_ID, PREFIX + group));
    }

    /** Referencia "#mocreaturesrevived:moc_group/nombre". */
    public static ExtraCodecs.TagOrElementLocation ref(String group) {
        return new ExtraCodecs.TagOrElementLocation(tagKey(group).location(), true);
    }

    public static List<ExtraCodecs.TagOrElementLocation> refs(String... groups) {
        List<ExtraCodecs.TagOrElementLocation> list = new ArrayList<>(groups.length);
        for (String group : groups) {
            list.add(ref(group));
        }
        return List.copyOf(list);
    }
}
