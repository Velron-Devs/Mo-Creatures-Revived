package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

/** Blockstates, modelos de bloque y modelos de ítem de los bloques. */
public class MoCBlockStateProvider extends BlockStateProvider {

    public MoCBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        cube(MoCBlocks.mocStone, "rock_wyvern_lair");
        cube(MoCBlocks.mocStoneOgre, "rock_ogre_lair");
        cube(MoCBlocks.mocDirt, "dirt_wyvern_lair");
        cube(MoCBlocks.mocDirtOgre, "dirt_ogre_lair");
        cube(MoCBlocks.mocPlank, "wood_planks_wyvern_lair");
        cube(MoCBlocks.mocPlankOgre, "wood_planks_ogre_lair");

        column(MoCBlocks.mocGrass, "grass_side_wyvern_lair", "dirt_wyvern_lair", "grass_top_wyvern_lair");
        column(MoCBlocks.mocGrassOgre, "grass_side_ogre_lair", "dirt_ogre_lair", "grass_top_ogre_lair");
        // como en el original, los troncos tienen tierra por abajo
        column(MoCBlocks.mocLog, "log_side_wyvern_lair", "dirt_wyvern_lair", "log_top_wyvern_lair");
        column(MoCBlocks.mocLogOgre, "log_side_ogre_lair", "dirt_ogre_lair", "log_top_ogre_lair");

        leaves(MoCBlocks.mocLeaf, "leaves_wyvern_lair");
        leaves(MoCBlocks.mocLeafOgre, "leaves_ogre_lair");

        tallGrass(MoCBlocks.mocTallGrass, "tall_grass_wyvern_lair");
        tallGrass(MoCBlocks.mocTallGrassOgre, "tall_grass_ogre_lair");

        // invisible: el modelo solo da la textura de partículas y evita el aviso de modelo ausente
        simpleBlock(MoCBlocks.kittyBedMarker.get(), models().getBuilder(MoCBlocks.kittyBedMarker.getId().getPath())
                .texture("particle", mcLoc("block/white_wool")));
    }

    private ResourceLocation texture(String name) {
        return modLoc("block/" + name);
    }

    private void cube(DeferredBlock<? extends Block> block, String name) {
        withItem(block.get(), models().cubeAll(block.getId().getPath(), texture(name)));
    }

    private void column(DeferredBlock<? extends Block> block, String side, String bottom, String top) {
        withItem(block.get(), models().cubeBottomTop(block.getId().getPath(), texture(side), texture(bottom), texture(top)));
    }

    private void leaves(DeferredBlock<? extends Block> block, String name) {
        withItem(block.get(), models().withExistingParent(block.getId().getPath(), mcLoc("block/leaves"))
                .texture("all", texture(name))
                .renderType("cutout_mipped"));
    }

    /** El ítem de la hierba alta es plano; va en {@link MoCItemModelProvider}. */
    private void tallGrass(DeferredBlock<? extends Block> block, String name) {
        simpleBlock(block.get(), models().cross(block.getId().getPath(), texture(name)).renderType("cutout"));
    }

    private void withItem(Block block, ModelFile model) {
        simpleBlockWithItem(block, model);
    }
}
