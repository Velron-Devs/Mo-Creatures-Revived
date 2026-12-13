package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.MoCItemSword;
import velrondevs.mocreaturesrevived.item.MoCItemWeapon;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.Set;

/** Blockstates, modelos y definiciones de modelo de ítem ({@code assets/<ns>/items}). */
public class MoCModelProvider extends ModelProvider {

    public MoCModelProvider(PackOutput output) {
        super(output, MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        blocks(blockModels, itemModels);
        items(itemModels);
        spawnEggs(itemModels);
    }

    // ---- bloques

    private void blocks(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        cube(blockModels, MoCBlocks.mocStone, "rock_wyvern_lair");
        cube(blockModels, MoCBlocks.mocStoneOgre, "rock_ogre_lair");
        cube(blockModels, MoCBlocks.mocDirt, "dirt_wyvern_lair");
        cube(blockModels, MoCBlocks.mocDirtOgre, "dirt_ogre_lair");
        cube(blockModels, MoCBlocks.mocPlank, "wood_planks_wyvern_lair");
        cube(blockModels, MoCBlocks.mocPlankOgre, "wood_planks_ogre_lair");

        column(blockModels, MoCBlocks.mocGrass, "grass_side_wyvern_lair", "dirt_wyvern_lair", "grass_top_wyvern_lair");
        column(blockModels, MoCBlocks.mocGrassOgre, "grass_side_ogre_lair", "dirt_ogre_lair", "grass_top_ogre_lair");
        // como en el original, los troncos tienen tierra por abajo
        column(blockModels, MoCBlocks.mocLog, "log_side_wyvern_lair", "dirt_wyvern_lair", "log_top_wyvern_lair");
        column(blockModels, MoCBlocks.mocLogOgre, "log_side_ogre_lair", "dirt_ogre_lair", "log_top_ogre_lair");

        leaves(blockModels, MoCBlocks.mocLeaf, "leaves_wyvern_lair");
        leaves(blockModels, MoCBlocks.mocLeafOgre, "leaves_ogre_lair");

        tallGrass(blockModels, itemModels, MoCBlocks.mocTallGrass, "tall_grass_wyvern_lair");
        tallGrass(blockModels, itemModels, MoCBlocks.mocTallGrassOgre, "tall_grass_ogre_lair");

        // invisible: el modelo solo da la textura de partículas y evita el aviso de modelo ausente
        blockModels.createAirLikeBlock(MoCBlocks.kittyBedMarker.get(),
                new Material(Identifier.withDefaultNamespace("block/white_wool")));
    }

    private static Material blockTexture(String name) {
        return new Material(MoCreaturesRevived.id("block/" + name));
    }

    private void cube(BlockModelGenerators blockModels, DeferredBlock<? extends Block> block, String name) {
        single(blockModels, block.get(), ModelTemplates.CUBE_ALL.create(block.get(),
                TextureMapping.cube(blockTexture(name)), blockModels.modelOutput));
    }

    private void column(BlockModelGenerators blockModels, DeferredBlock<? extends Block> block, String side,
            String bottom, String top) {
        TextureMapping textures = TextureMapping.cubeBottomTop(block.get());
        textures.put(TextureSlot.SIDE, blockTexture(side));
        textures.put(TextureSlot.BOTTOM, blockTexture(bottom));
        textures.put(TextureSlot.TOP, blockTexture(top));
        single(blockModels, block.get(), ModelTemplates.CUBE_BOTTOM_TOP.create(block.get(), textures, blockModels.modelOutput));
    }

    private void leaves(BlockModelGenerators blockModels, DeferredBlock<? extends Block> block, String name) {
        single(blockModels, block.get(), ModelTemplates.LEAVES.create(block.get(),
                TextureMapping.cube(blockTexture(name)), blockModels.modelOutput));
    }

    private void single(BlockModelGenerators blockModels, Block block, Identifier model) {
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
        blockModels.registerSimpleItemModel(block, model);
    }

    /** La hierba alta es una cruz; su ítem es plano con la misma textura. */
    private void tallGrass(BlockModelGenerators blockModels, ItemModelGenerators itemModels,
            DeferredBlock<? extends Block> block, String name) {
        Material texture = blockTexture(name);
        Identifier model = ModelTemplates.CROSS.create(block.get(), TextureMapping.cross(texture), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block.get(), BlockModelGenerators.plainVariant(model)));
        flat(itemModels, block.get().asItem(), ModelTemplates.FLAT_ITEM, texture);
    }

    // ---- ítems

    private void items(ItemModelGenerators itemModels) {
        Set<Item> handheld = Set.of(MoCItems.whip.get(), MoCItems.staffPortal.get(), MoCItems.staffTeleport.get(),
                MoCItems.builderHammer.get());
        for (DeferredHolder<Item, ? extends Item> entry : MoCItems.ITEMS.getEntries()) {
            Item item = entry.get();
            if (item instanceof SpawnEggItem
                    || MoCBlocks.BLOCKS.getEntries().stream().anyMatch(block -> block.getId().equals(entry.getId()))) {
                continue;
            }
            boolean tool = item instanceof MoCItemSword || item instanceof MoCItemWeapon || handheld.contains(item);
            flat(itemModels, item, tool ? ModelTemplates.FLAT_HANDHELD_ITEM : ModelTemplates.FLAT_ITEM,
                    new Material(MoCreaturesRevived.id("item/" + entry.getId().getPath())));
        }
    }

    private void flat(ItemModelGenerators itemModels, Item item, ModelTemplate template, Material texture) {
        Identifier model = template.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(texture),
                itemModels.modelOutput);
        itemModels.itemModelOutput.accept(item, ItemModelUtils.plainModel(model));
    }

    /** Cada huevo tiene su propia textura, como en vanilla 26. */
    private void spawnEggs(ItemModelGenerators itemModels) {
        for (DeferredItem<SpawnEggItem> egg : MoCItems.SPAWN_EGG_INFO.keySet()) {
            flat(itemModels, egg.get(), ModelTemplates.FLAT_ITEM,
                    new Material(MoCreaturesRevived.id("item/" + egg.getId().getPath())));
        }
    }
}
