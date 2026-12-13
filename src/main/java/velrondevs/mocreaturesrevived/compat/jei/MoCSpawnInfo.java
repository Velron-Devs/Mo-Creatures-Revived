package velrondevs.mocreaturesrevived.compat.jei;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import velrondevs.custommobspawner.MoCSpawnSettings;
import velrondevs.custommobspawner.biomes.MoCBiomeGroups;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.MoCEntityAmbient;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityCaveOgre;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHorseMob;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityScorpion;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWWolf;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityElephant;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKomodo;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityMouse;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityOstrich;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntitySnake;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Construye las páginas de aparición. Los biomas, pesos y límites salen de los datos efectivos del CustomSpawner
 * (data map y config); la luz y el terreno, de la regla {@code checkSpawnRules} que hereda cada clase.
 */
final class MoCSpawnInfo {

    private static final String PREFIX = "jei." + MoCreaturesRevived.MOD_ID + ".";
    /** Dimensiones que controla la integración opcional: sus biomas no se listan como aparición normal. */
    private static final Set<String> INTEGRATION_NAMESPACES = Set.of("twilightforest", "allthemodium");

    /** Regla de luz, terreno y momento. */
    private enum Rule {
        WATER, MONSTER, GOLEM, SKY_MONSTER, CAVE_OGRE, OPEN, MOUSE, INSECT, AMBIENT, ANIMAL;

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private MoCSpawnInfo() {
    }

    static List<MoCSpawnRecipe> recipes(ClientLevel level) {
        List<MoCSpawnRecipe> list = new ArrayList<>();
        for (EntityType<?> type : MoCJeiEggs.creatures()) {
            Entity entity = createEntity(level, type);
            list.add(new MoCSpawnRecipe(BuiltInRegistries.ENTITY_TYPE.getKey(type), type.getDescription(),
                    entity instanceof LivingEntity living ? living : null, MoCJeiEggs.spawnEgg(type),
                    MoCJeiEggs.hatchEggs(type), text(level, type, entity)));
        }
        return list;
    }

    /** Criatura adulta para dibujarla. */
    @Nullable
    private static Entity createEntity(ClientLevel level, EntityType<?> type) {
        Entity entity = type.create(level, EntitySpawnReason.LOAD);
        if (entity instanceof IMoCEntity creature) {
            creature.selectType();
            creature.setAdult(true);
        }
        if (entity instanceof LivingEntity living) {
            // girada tres cuartos hacia el jugador
            living.setYRot(215.0F);
            living.yRotO = 215.0F;
            living.yBodyRot = 215.0F;
            living.yBodyRotO = 215.0F;
            living.yHeadRot = 215.0F;
            living.yHeadRotO = 215.0F;
        }
        return entity;
    }

    // ------------------------------------------------------------------ texto

    private static List<FormattedText> text(ClientLevel level, EntityType<?> type, @Nullable Entity entity) {
        List<FormattedText> lines = new ArrayList<>();
        EntityData data = MoCSpawnSettings.get(EnvironmentSettings.OVERWORLD, type);
        EntityData lair = MoCSpawnSettings.get(EnvironmentSettings.WYVERN_LAIR, type);
        boolean inLair = lair != null && lair.everywhere() && lair.isEnabled();
        boolean natural = data != null && data.hasOwnBiomes();

        if (!natural && !inLair) {
            noNaturalSpawn(lines, type);
            return lines;
        }

        List<Holder<Biome>> biomes = new ArrayList<>();
        if (natural && data.isEnabled()) {
            level.registryAccess().lookupOrThrow(Registries.BIOME).listElements().forEach(biome -> {
                if (data.matchesBiome(biome) && !biome.is(MoCreaturesRevived.WYVERN_LAIR_BIOME) && !isIntegration(biome)) {
                    biomes.add(biome);
                }
            });
        }
        if (natural && !data.isEnabled()) {
            lines.add(warning("disabled"));
        }

        // dimensión
        Set<String> dimensions = new LinkedHashSet<>();
        for (Holder<Biome> biome : biomes) {
            dimensions.add(biome.is(BiomeTags.IS_NETHER) ? "nether" : biome.is(BiomeTags.IS_END) ? "end" : "overworld");
        }
        if (inLair) {
            dimensions.add("lair");
        }
        if (!dimensions.isEmpty()) {
            lines.add(labelled("dimension", join(dimensions.stream().map(name -> translate("dim." + name)).toList())));
        }

        // grupos de biomas
        if (natural && !data.biomes().isEmpty()) {
            lines.add(labelled("biomes", join(data.biomes().stream().map(MoCSpawnInfo::groupName).toList())));
        }

        Rule rule = ruleOf(entity);
        lines.add(labelled("time", translate("time." + rule.key())));
        lines.add(labelled("light", translate("light." + rule.key())));

        EntityData shown = natural ? data : lair;
        if (shown.type() == EntitySpawnType.CREATURE && (shown.minLightLevel() != -1 || shown.maxLightLevel() != -1)) {
            lines.add(translate("note.config_light", Math.max(0, shown.minLightLevel()),
                    shown.maxLightLevel() == -1 ? 15 : shown.maxLightLevel()));
        }
        if (natural && data.minSpawnHeight() != EntityData.NO_HEIGHT) {
            lines.add(translate("note.min_height", data.minSpawnHeight()));
        }
        if (natural && data.maxSpawnHeight() != EntityData.NO_HEIGHT) {
            lines.add(translate("note.max_height", data.maxSpawnHeight()));
        }
        if (natural) {
            lines.add(labelled("frequency", translate("frequency", data.frequency(), data.minSpawn(), data.maxSpawn())));
        }
        if (inLair) {
            lines.add(labelled("lair", translate("frequency", lair.frequency(), lair.minSpawn(), lair.maxSpawn())));
        }

        notes(lines, type, entity, rule, natural, inLair);

        if (!biomes.isEmpty()) {
            lines.add(labelled("biome_list", join(biomes.stream().map(MoCSpawnInfo::biomeName).toList())));
        }
        return lines;
    }

    private static void noNaturalSpawn(List<FormattedText> lines, EntityType<?> type) {
        lines.add(warning("no_natural"));
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        boolean known = type == MoCEntityTypes.LEOGER.get() || type == MoCEntityTypes.LIGER.get()
                || type == MoCEntityTypes.LIARD.get() || type == MoCEntityTypes.LITHER.get()
                || type == MoCEntityTypes.PANTHARD.get() || type == MoCEntityTypes.PANTHGER.get()
                || type == MoCEntityTypes.PET_SCORPION.get() || type == MoCEntityTypes.MANTICORE_PET.get();
        lines.add(translate("source." + (known ? path : "egg")));
    }

    private static void notes(List<FormattedText> lines, EntityType<?> type, @Nullable Entity entity, Rule rule,
                              boolean natural, boolean inLair) {
        if (entity instanceof MoCEntityMob) {
            lines.add(translate("note.peaceful"));
        }
        if (entity instanceof MoCEntityGolem) {
            lines.add(translate("note.golem"));
        }
        if (entity instanceof MoCEntityHorseMob) {
            lines.add(translate("note.horsemob"));
        }
        if (entity instanceof MoCEntityScorpion) {
            lines.add(translate("note.scorpion"));
        }
        if (entity instanceof MoCEntityElephant) {
            lines.add(translate("note.elephant"));
        }
        if (type == MoCEntityTypes.WYVERN.get()) {
            lines.add(translate("note.wyvern"));
        }
        if (inLair) {
            // dentro de la guarida las reglas cambian según la clase
            if (rule == Rule.ANIMAL) {
                lines.add(translate("note.lair_animal"));
            } else if (rule == Rule.INSECT) {
                lines.add(translate("note.lair_insect"));
            } else if (rule == Rule.OPEN) {
                lines.add(translate("note.lair_open"));
            }
        }
        if (!MoCJeiEggs.hatchEggs(type).isEmpty()) {
            lines.add(translate("note.hatch"));
        }
        if (natural) {
            lines.add(translate("note.integration"));
        }
    }

    /** El orden importa: las clases más concretas primero. */
    private static Rule ruleOf(@Nullable Entity entity) {
        if (entity instanceof MoCEntityAquatic) {
            return Rule.WATER;
        } else if (entity instanceof MoCEntityGolem) {
            return Rule.GOLEM;
        } else if (entity instanceof MoCEntityCaveOgre) {
            return Rule.CAVE_OGRE;
        } else if (entity instanceof MoCEntityWWolf) {
            return Rule.SKY_MONSTER;
        } else if (entity instanceof MoCEntityMob) {
            return Rule.MONSTER;
        } else if (entity instanceof MoCEntityElephant || entity instanceof MoCEntityKomodo
                || entity instanceof MoCEntityOstrich || entity instanceof MoCEntitySnake) {
            return Rule.OPEN;
        } else if (entity instanceof MoCEntityMouse) {
            return Rule.MOUSE;
        } else if (entity instanceof MoCEntityInsect) {
            return Rule.INSECT;
        } else if (entity instanceof MoCEntityAmbient) {
            return Rule.AMBIENT;
        }
        return Rule.ANIMAL;
    }

    private static boolean isIntegration(Holder<Biome> biome) {
        return biome.unwrapKey().map(key -> INTEGRATION_NAMESPACES.contains(key.identifier().getNamespace())).orElse(false);
    }

    private static Component groupName(ExtraCodecs.TagOrElementLocation ref) {
        Identifier id = ref.id();
        if (ref.tag()) {
            return id.getNamespace().equals(MoCreaturesRevived.MOD_ID) && id.getPath().startsWith(MoCBiomeGroups.PREFIX)
                    ? translate("group." + id.getPath().substring(MoCBiomeGroups.PREFIX.length()))
                    : Component.literal("#" + id);
        }
        return Component.translatable("biome." + id.getNamespace() + "." + id.getPath().replace('/', '.'));
    }

    private static Component biomeName(Holder<Biome> biome) {
        Identifier id = biome.unwrapKey().map(key -> key.identifier()).orElseThrow();
        return Component.translatable("biome." + id.getNamespace() + "." + id.getPath().replace('/', '.'));
    }

    private static MutableComponent translate(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    private static Component warning(String key) {
        return translate(key).withStyle(ChatFormatting.DARK_RED);
    }

    private static Component labelled(String label, Component value) {
        return Component.empty()
                .append(translate("label." + label).withStyle(ChatFormatting.DARK_BLUE))
                .append(" ")
                .append(value);
    }

    private static Component join(List<? extends Component> parts) {
        MutableComponent result = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(parts.get(i));
        }
        return result;
    }
}
