package velrondevs.mocreaturesrevived.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.block.MoCBlockDirt;
import velrondevs.mocreaturesrevived.block.MoCBlockGrass;
import velrondevs.mocreaturesrevived.block.MoCBlockKittyBedMarker;
import velrondevs.mocreaturesrevived.block.MoCBlockLeaf;
import velrondevs.mocreaturesrevived.block.MoCBlockLog;
import velrondevs.mocreaturesrevived.block.MoCBlockPlanks;
import velrondevs.mocreaturesrevived.block.MoCBlockRock;
import velrondevs.mocreaturesrevived.block.MoCBlockTallGrass;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Cada bloque tiene dos variantes: la del campo sin sufijo es la de Wyvern Lair (la que usaba el
 * estado por defecto del original) y la que termina en Ogre es la de Ogre Lair.
 */
public class MoCBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MoCreaturesRevived.MOD_ID);

    public static final DeferredBlock<MoCBlockRock> mocStone = register("mocstone_wyvern_lair", MoCBlockRock::new, MoCBlocks::stone);
    public static final DeferredBlock<MoCBlockRock> mocStoneOgre = register("mocstone_ogre_lair", MoCBlockRock::new, MoCBlocks::stone);

    public static final DeferredBlock<MoCBlockDirt> mocDirt = register("mocdirt_wyvern_lair", MoCBlockDirt::new, MoCBlocks::dirt);
    public static final DeferredBlock<MoCBlockDirt> mocDirtOgre = register("mocdirt_ogre_lair", MoCBlockDirt::new, MoCBlocks::dirt);

    public static final DeferredBlock<MoCBlockGrass> mocGrass =
            register("mocgrass_wyvern_lair", p -> new MoCBlockGrass(p, MoCBlocks.mocDirt), MoCBlocks::grass);
    public static final DeferredBlock<MoCBlockGrass> mocGrassOgre =
            register("mocgrass_ogre_lair", p -> new MoCBlockGrass(p, MoCBlocks.mocDirtOgre), MoCBlocks::grass);

    public static final DeferredBlock<MoCBlockLeaf> mocLeaf = register("mocleaf_wyvern_lair", MoCBlockLeaf::new, MoCBlocks::leaf, MoCBlocks::compostable);
    public static final DeferredBlock<MoCBlockLeaf> mocLeafOgre = register("mocleaf_ogre_lair", MoCBlockLeaf::new, MoCBlocks::leaf, MoCBlocks::compostable);

    public static final DeferredBlock<MoCBlockLog> mocLog = register("moclog_wyvern_lair", MoCBlockLog::new, MoCBlocks::log);
    public static final DeferredBlock<MoCBlockLog> mocLogOgre = register("moclog_ogre_lair", MoCBlockLog::new, MoCBlocks::log);

    public static final DeferredBlock<MoCBlockTallGrass> mocTallGrass =
            register("moctallgrass_wyvern_lair", MoCBlockTallGrass::new, MoCBlocks::tallGrass, MoCBlocks::compostable);
    public static final DeferredBlock<MoCBlockTallGrass> mocTallGrassOgre =
            register("moctallgrass_ogre_lair", MoCBlockTallGrass::new, MoCBlocks::tallGrass, MoCBlocks::compostable);

    public static final DeferredBlock<MoCBlockPlanks> mocPlank = register("mocplank_wyvern_lair", MoCBlockPlanks::new, MoCBlocks::planks);
    public static final DeferredBlock<MoCBlockPlanks> mocPlankOgre = register("mocplank_ogre_lair", MoCBlockPlanks::new, MoCBlocks::planks);

    /** Sin ítem: lo pone y lo quita la propia cama de gato. */
    public static final DeferredBlock<MoCBlockKittyBedMarker> kittyBedMarker = BLOCKS.registerBlock("kitty_bed_marker",
            MoCBlockKittyBedMarker::new, () -> BlockBehaviour.Properties.of().noCollision().noOcclusion().instabreak()
                    .noLootTable().pushReaction(PushReaction.POPPED));

    private static <B extends Block> DeferredBlock<B> register(
            String name, Function<BlockBehaviour.Properties, B> factory, Supplier<BlockBehaviour.Properties> properties) {
        return register(name, factory, properties, UnaryOperator.identity());
    }

    private static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, B> factory,
            Supplier<BlockBehaviour.Properties> properties, UnaryOperator<Item.Properties> itemProperties) {
        DeferredBlock<B> block = BLOCKS.registerBlock(name, factory, properties);
        MoCItems.ITEMS.registerSimpleBlockItem(block, itemProperties);
        return block;
    }

    /** Hojas y hierba alta: 30 % de probabilidad en la compostera. */
    private static Item.Properties compostable(Item.Properties properties) {
        return properties.compostable(ContextIntProviders.COMPOSTABLE_LOW);
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)
                .strength(1.5F, 10.0F).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties dirt() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).sound(SoundType.GRAVEL).strength(0.6F);
    }

    private static BlockBehaviour.Properties grass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).sound(SoundType.GRASS).strength(0.5F).randomTicks();
    }

    private static BlockBehaviour.Properties leaf() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.GRASS).strength(0.2F)
                .noOcclusion().isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, area) -> false)
                .ignitedByLava().pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties log() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F).ignitedByLava();
    }

    private static BlockBehaviour.Properties planks() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 5.0F).ignitedByLava();
    }

    private static BlockBehaviour.Properties tallGrass() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).sound(SoundType.GRASS).instabreak()
                .noCollision().replaceable().lightLevel(state -> 12).pushReaction(PushReaction.POPPED);
    }
}
