package velrondevs.mocreaturesrevived.registry;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.function.Predicate;

/** Oficio de aldeano "cuidador de mascotas": su puesto de trabajo es cualquier cama de gato. */
public final class MoCVillagers {

    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MoCreaturesRevived.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, MoCreaturesRevived.MOD_ID);

    public static final ResourceKey<PoiType> KITTY_BED_POI_KEY =
            ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, MoCreaturesRevived.id("kitty_bed"));

    /** La cama es una entidad: el POI usa el bloque marcador invisible que ella mantiene. */
    public static final DeferredHolder<PoiType, PoiType> KITTY_BED_POI = POI_TYPES.register("kitty_bed",
            () -> new PoiType(ImmutableSet.copyOf(MoCBlocks.kittyBedMarker.get().getStateDefinition().getPossibleStates()),
                    1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> PET_KEEPER =
            PROFESSIONS.register("pet_keeper", () -> {
                Predicate<Holder<PoiType>> jobSite = poi -> poi.is(KITTY_BED_POI_KEY);
                // sin conjuntos de tratos vanilla: las ofertas salen del registro MoCPetKeeperTrade
                Int2ObjectMap<ResourceKey<TradeSet>> trades = new Int2ObjectOpenHashMap<>();
                return new VillagerProfession(
                        Component.translatable("entity.minecraft.villager." + MoCreaturesRevived.MOD_ID + ".pet_keeper"),
                        jobSite, jobSite, ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_SHEPHERD,
                        trades);
            });

    private MoCVillagers() {
    }
}
