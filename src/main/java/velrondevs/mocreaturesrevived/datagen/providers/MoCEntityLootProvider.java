package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Botín de las criaturas. Las que dependen de su estado (tipo, configuración, mascota) sueltan
 * sus objetos desde {@code dropCustomDeathLoot} y aquí llevan una tabla vacía.
 */
public class MoCEntityLootProvider extends EntityLootSubProvider {

    private final Set<EntityType<?>> done = new HashSet<>();

    public MoCEntityLootProvider(HolderLookup.Provider registries) {
        super(FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected Stream<EntityType<?>> getKnownEntityTypes() {
        return MoCEntityTypes.ENTITY_TYPES.getEntries().stream().<EntityType<?>>map(DeferredHolder::get);
    }

    @Override
    public void generate() {
        this.done.clear();
        drop(MoCItems.animalHide.get(), MoCEntityTypes.BEAR.get(), MoCEntityTypes.GRIZZLY_BEAR.get(),
                MoCEntityTypes.POLAR_BEAR.get(), MoCEntityTypes.PANDA_BEAR.get(), MoCEntityTypes.ELEPHANT.get());
        drop(MoCItems.bigcatclaw.get(), MoCEntityTypes.LION.get(), MoCEntityTypes.TIGER.get(),
                MoCEntityTypes.PANTHER.get(), MoCEntityTypes.LEOPARD.get(), MoCEntityTypes.LIGER.get(),
                MoCEntityTypes.LEOGER.get(), MoCEntityTypes.LIARD.get(), MoCEntityTypes.LITHER.get(),
                MoCEntityTypes.PANTHARD.get(), MoCEntityTypes.PANTHGER.get(), MoCEntityTypes.MANTICORE_PET.get());
        drop(Items.FEATHER, MoCEntityTypes.BIRD.get(), MoCEntityTypes.DUCK.get());
        drop(MoCItems.hideCroc.get(), MoCEntityTypes.CROCODILE.get());
        drop(MoCItems.fur.get(), MoCEntityTypes.DEER.get(), MoCEntityTypes.FOX.get(), MoCEntityTypes.MOLE.get(),
                MoCEntityTypes.RACCOON.get(), MoCEntityTypes.WWOLF.get());
        drop(Items.LEATHER, MoCEntityTypes.GOAT.get());
        drop(Items.WHEAT_SEEDS, MoCEntityTypes.MOUSE.get());
        drop(MoCItems.ratRaw.get(), MoCEntityTypes.RAT.get());
        drop(Items.GUNPOWDER, MoCEntityTypes.WRAITH.get());
        drop(Items.REDSTONE, MoCEntityTypes.FLAME_WRAITH.get());
        drop(Items.DIAMOND, MoCEntityTypes.CAVE_OGRE.get());
        drop(Items.OBSIDIAN, MoCEntityTypes.GREEN_OGRE.get());
        drop(MoCItems.crabraw.get(), MoCEntityTypes.CRAB.get());
        drop(Items.SLIME_BALL, MoCEntityTypes.MAGGOT.get(), MoCEntityTypes.SNAIL.get());
        drop(Items.COD, MoCEntityTypes.DOLPHIN.get());

        put(MoCEntityTypes.BOAR.get(), LootTable.lootTable().withPool(pool()
                .add(counted(Items.PORKCHOP))
                .add(counted(MoCItems.animalHide.get()))));
        put(MoCEntityTypes.TURKEY.get(), LootTable.lootTable().withPool(pool()
                .add(counted(MoCItems.rawTurkey.get()))
                .add(counted(Items.FEATHER))));
        put(MoCEntityTypes.SILVER_SKELETON.get(), LootTable.lootTable().withPool(pool()
                .add(counted(MoCItems.silversword.get()).setWeight(1))
                .add(counted(Items.BONE).setWeight(9))));
        put(MoCEntityTypes.JELLYFISH.get(), LootTable.lootTable().withPool(pool()
                .when(LootItemRandomChanceCondition.randomChance(0.5F))
                .add(counted(Items.SLIME_BALL))));

        // el resto: tabla vacía (sin botín o botín por código)
        getKnownEntityTypes()
                .filter(type -> type.getCategory() != MobCategory.MISC && !this.done.contains(type))
                .forEach(type -> put(type, LootTable.lootTable()));
    }

    private static LootPool.Builder pool() {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
    }

    /** De 0 a 2 unidades más el saqueo, como dropFewItems de 1.12. */
    private LootPoolSingletonContainer.Builder<?> counted(ItemLike item) {
        return LootItem.lootTableItem(item)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(0.0F, 2.0F)))
                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)));
    }

    private void drop(ItemLike item, EntityType<?>... types) {
        for (EntityType<?> type : types) {
            put(type, LootTable.lootTable().withPool(pool().add(counted(item))));
        }
    }

    private void put(EntityType<?> type, LootTable.Builder table) {
        this.done.add(type);
        add(type, table);
    }
}
