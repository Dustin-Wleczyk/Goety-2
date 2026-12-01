package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;

public class ModBlockStateProvider extends ModelProvider {
    private final Set<Block> generatedBlocks = new LinkedHashSet<>();

    public ModBlockStateProvider(PackOutput output) {
        super(output, Goety.MOD_ID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return this.generatedBlocks.stream().map(Block::builtInRegistryHolder);
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        this.generatedBlocks.clear();
        var generator = new BlockModelGenerators(definition -> {
            this.generatedBlocks.add(definition.block());
            blocks.blockStateOutput.accept(definition);
        }, blocks.itemModelOutput, blocks.modelOutput);
        new Models(generator).generate();
    }

    @Override
    public String getName() {
        return "Goety block states and models";
    }

    private record Models(BlockModelGenerators generator) {
        void generate() {
            builtinEntity(ModBlocks.HAUNTED_HANGING_SIGN.get(), "goety:block/stripped_haunted_log");
            builtinEntity(ModBlocks.HAUNTED_WALL_HANGING_SIGN.get(), "goety:block/stripped_haunted_log");
            builtinEntity(ModBlocks.ROTTEN_HANGING_SIGN.get(), "goety:block/stripped_rotten_log");
            builtinEntity(ModBlocks.ROTTEN_WALL_HANGING_SIGN.get(), "goety:block/stripped_rotten_log");
            builtinEntity(ModBlocks.MARSH_HANGING_SIGN.get(), "goety:block/stripped_marsh_log");
            builtinEntity(ModBlocks.MARSH_WALL_HANGING_SIGN.get(), "goety:block/stripped_marsh_log");
            builtinEntity(ModBlocks.WINDSWEPT_HANGING_SIGN.get(), "goety:block/stripped_windswept_log");
            builtinEntity(ModBlocks.WINDSWEPT_WALL_HANGING_SIGN.get(), "goety:block/stripped_windswept_log");
            builtinEntity(ModBlocks.PINE_HANGING_SIGN.get(), "goety:block/stripped_pine_log");
            builtinEntity(ModBlocks.PINE_WALL_HANGING_SIGN.get(), "goety:block/stripped_pine_log");
            builtinEntity(ModBlocks.CHORUS_HANGING_SIGN.get(), "goety:block/chorus_log");
            builtinEntity(ModBlocks.CHORUS_WALL_HANGING_SIGN.get(), "goety:block/chorus_log");
            builtinEntity(ModBlocks.CORRUPT_CHORUS_HANGING_SIGN.get(), "goety:block/corrupt_chorus_log");
            builtinEntity(ModBlocks.CORRUPT_CHORUS_WALL_HANGING_SIGN.get(), "goety:block/corrupt_chorus_log");

            sarcophagus(ModBlocks.SHADE_SARCOPHAGUS.get(), "goety:block/shade_stone_polished");
            sarcophagus(ModBlocks.STONE_SARCOPHAGUS.get(), "minecraft:block/stone_bricks");
            sarcophagus(ModBlocks.DEEPSLATE_SARCOPHAGUS.get(), "minecraft:block/deepslate_bricks");
            sarcophagus(ModBlocks.SANDSTONE_SARCOPHAGUS.get(), "minecraft:block/sandstone");
            sarcophagus(ModBlocks.OMINOUS_SARCOPHAGUS.get(), "goety:block/ominous_stone_bricks");
            sarcophagus(ModBlocks.CRYPT_SARCOPHAGUS.get(), "goety:block/crypt_stone_polished");

            plushie(ModBlocks.PLUSHIE.get());
            plushie(ModBlocks.PLUSHIE_1.get());
            plushie(ModBlocks.PLUSHIE_2.get());
            plushie(ModBlocks.PLUSHIE_3.get());
            plushie(ModBlocks.PLUSHIE_4.get());
            plushie(ModBlocks.PLUSHIE_5.get());
            plushie(ModBlocks.PLUSHIE_6.get());
            plushie(ModBlocks.PLUSHIE_7.get());
            plushie(ModBlocks.PLUSHIE_8.get());
            plushie(ModBlocks.PLUSHIE_9.get());
            plushie(ModBlocks.PLUSHIE_10.get());
            plushie(ModBlocks.PLUSHIE_11.get());
            plushie(ModBlocks.PLUSHIE_12.get());
            plushie(ModBlocks.PLUSHIE_13.get());
            plushie(ModBlocks.PLUSHIE_14.get());
            plushie(ModBlocks.PLUSHIE_15.get());
            plushie(ModBlocks.PLUSHIE_16.get());

            sculpturedStatue(ModBlocks.SCULPTURED_STATUE.get());
            sculpturedStatue(ModBlocks.STATUE_1.get());
            sculpturedStatue(ModBlocks.STATUE_2.get());
            sculpturedStatue(ModBlocks.STATUE_3.get());
            sculpturedStatue(ModBlocks.STATUE_4.get());
            sculpturedStatue(ModBlocks.STATUE_5.get());
            sculpturedStatue(ModBlocks.STATUE_6.get());
            sculpturedStatue(ModBlocks.STATUE_7.get());
            sculpturedStatue(ModBlocks.STATUE_8.get());

            simpleBlockWithItem(ModBlocks.DIAMOND_MOLD_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DARK_MOLD_BLOCK.get());

            simpleBlockWithItem(ModBlocks.MONSTROUS_CORE.get());

            simpleBlockWithItem(ModBlocks.COBBLED_DIRT.get());
            simpleBlockWithItem(ModBlocks.SNOWY_DIRT.get());
            simpleBlockWithItem(ModBlocks.DARK_DIRT.get());
            simpleBlockWithItem(ModBlocks.COBBLED_DARK_DIRT.get());
            simpleBlockWithItem(ModBlocks.SNOWY_DARK_DIRT.get());
            simpleBlockWithItem(ModBlocks.GRAVE_SOIL.get());
            simpleBlockWithItem(ModBlocks.DETRITUS.get());

            simpleBlockWithItem(ModBlocks.MARSH_PLANKS.get());
            simpleBlockWithItem(ModBlocks.WEATHERING_OAK_PLANKS.get());
            simpleBlockWithItem(ModBlocks.WEATHERED_OAK_PLANKS.get());
            simpleBlockWithItem(ModBlocks.WEATHERING_DARK_OAK_PLANKS.get());
            simpleBlockWithItem(ModBlocks.WEATHERED_DARK_OAK_PLANKS.get());

            simpleBlockWithItem(ModBlocks.SOILED_SPRUCE_PLANKS.get());
            simpleBlockWithItem(ModBlocks.SOILED_SPRUCE_PLANKS_HEAVY.get());

            simpleBlockWithItem(ModBlocks.CRAGROCKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CRAG_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_CRAG_TILES_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_CRAG_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CRAG_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SNOWY_CRAG_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SILT_STUDDED_CRAG_TILES_BLOCK.get());

            simpleBlockWithItem(ModBlocks.SMOOTH_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.COBBLED_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MOSSY_COBBLED_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_COBBLED_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SILTSTONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SILTSTONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SILTSTONE_PAVEMENT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_SILTSTONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK.get());

            simpleBlockWithItem(ModBlocks.SILT_HIGHROCK_BLOCK.get());

            simpleBlockWithItem(ModBlocks.OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.POLISHED_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CRACKED_POLISHED_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_POLISHED_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_POLISHED_OMINOUS_STONE_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.OMINOUS_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CRACKED_OMINOUS_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_BRICKS_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_BRICKS_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.OMINOUS_STONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_TILES_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_TILES_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_PAVEMENT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.DIRTY_OMINOUS_STONE_PAVEMENT_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_OMINOUS_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_OMINOUS_STONE_BRICKS_BLOCK.get());

            simpleBlockWithItem(ModBlocks.END_BASALT_BRICKS.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_BASALT_BRICKS.get());
            simpleBlockWithItem(ModBlocks.SMOOTH_END_BASALT_BRICKS.get());

            simpleBlockWithItem(ModBlocks.END_ROCK_CHISELED.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_ROCK_CHISELED.get());

            simpleBlockWithItem(ModBlocks.END_LIMESTONE.get());

            simpleBlockWithItem(ModBlocks.END_DIRT.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_DIRT.get());

            simpleBlockWithItem(ModBlocks.BIG_END_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.MESSY_END_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_END_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.CHISELED_END_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_STONE_BRICKS_SLIGHT_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_STONE_BRICKS_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.GRASSY_END_STONE_BRICKS_BLOCK.get());
            simpleBlockWithItem(ModBlocks.GRASSY_END_STONE_BRICKS_HEAVY_BLOCK.get());
            simpleBlockWithItem(ModBlocks.END_STONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SOILED_END_STONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.GRASSY_END_STONE_TILES_BLOCK.get());
            simpleBlockWithItem(ModBlocks.SMOOTH_END_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.COBBLED_END_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.GRASSY_COBBLED_END_STONE_BLOCK.get());
            simpleBlockWithItem(ModBlocks.END_ROD_BLOCK.get());
            simpleBlockWithItem(ModBlocks.END_LAMP_BLOCK.get());

            simpleBlockWithItem(ModBlocks.SOILED_PURPUR_BLOCK.get());
            simpleBlockWithItem(ModBlocks.GRASSY_PURPUR_BLOCK.get());

            crossBlockWithItem(ModBlocks.SIENNA_GRASS.get());
            crossBlockWithItem(ModBlocks.SIENNA_FERN.get());
            crossBlockWithItem(ModBlocks.WINDSWEPT_DEAD_BUSH.get());

            crossBlockWithItem(ModBlocks.CHORUS_SPROUT.get());
            crossBlockWithItem(ModBlocks.CHORUS_STALK.get());

            crossBlockWithItem(ModBlocks.END_GRASS_SPROUT.get());
            crossBlockWithItem(ModBlocks.END_GRASS.get());

            crossBlockWithItem(ModBlocks.CHORUS_TALL_GRASS.get());
            crossBlockWithItem(ModBlocks.CHORUS_FERN_SPROUT.get());

            crossBlockWithItem(ModBlocks.MARSH_SAPLING.get());

            buttonBlockWithItem(ModBlocks.HAUNTED_BUTTON.get(), Goety.location("block/haunted_planks"));
            buttonBlockWithItem(ModBlocks.ROTTEN_BUTTON.get(), Goety.location("block/rotten_planks"));
            buttonBlockWithItem(ModBlocks.MARSH_BUTTON.get(), Goety.location("block/marsh_planks"));
            buttonBlockWithItem(ModBlocks.WINDSWEPT_BUTTON.get(), Goety.location("block/windswept_planks"));
            buttonBlockWithItem(ModBlocks.PINE_BUTTON.get(), Goety.location("block/pine_planks"));
            buttonBlockWithItem(ModBlocks.STEEP_BUTTON.get(), Goety.location("block/steep_planks"));
            buttonBlockWithItem(ModBlocks.CHORUS_BUTTON.get(), Goety.location("block/chorus_planks"));
            buttonBlockWithItem(ModBlocks.CORRUPT_CHORUS_BUTTON.get(), Goety.location("block/corrupt_chorus_planks"));

            doorBlock(ModBlocks.HAUNTED_DOOR.get());
            doorBlock(ModBlocks.ROTTEN_DOOR.get());
            doorBlock(ModBlocks.MARSH_DOOR.get());
            doorBlock(ModBlocks.WINDSWEPT_DOOR.get());
            doorBlock(ModBlocks.PINE_DOOR.get());
            doorBlock(ModBlocks.CHORUS_DOOR.get());
            doorBlock(ModBlocks.CORRUPT_CHORUS_DOOR.get());

            fenceGateWithItem(ModBlocks.HAUNTED_FENCE_GATE.get(), Goety.location("block/haunted_planks"));
            fenceGateWithItem(ModBlocks.ROTTEN_FENCE_GATE.get(), Goety.location("block/rotten_planks"));
            fenceGateWithItem(ModBlocks.MARSH_FENCE_GATE.get(), Goety.location("block/marsh_planks"));
            fenceGateWithItem(ModBlocks.WINDSWEPT_FENCE_GATE.get(), Goety.location("block/windswept_planks"));
            fenceGateWithItem(ModBlocks.PINE_FENCE_GATE.get(), Goety.location("block/pine_planks"));
            fenceGateWithItem(ModBlocks.STEEP_FENCE_GATE.get(), Goety.location("block/steep_planks"));
            fenceGateWithItem(ModBlocks.CHORUS_FENCE_GATE.get(), Goety.location("block/chorus_planks"));
            fenceGateWithItem(ModBlocks.CORRUPT_CHORUS_FENCE_GATE.get(), Goety.location("block/corrupt_chorus_planks"));

            fenceBlockWithItem(ModBlocks.HAUNTED_FENCE.get(), Goety.location("block/haunted_planks"));
            fenceBlockWithItem(ModBlocks.ROTTEN_FENCE.get(), Goety.location("block/rotten_planks"));
            fenceBlockWithItem(ModBlocks.MARSH_FENCE.get(), Goety.location("block/marsh_planks"));
            fenceBlockWithItem(ModBlocks.WEATHERED_OAK_FENCE.get(), Goety.location("block/weathered_oak_planks"));
            fenceBlockWithItem(ModBlocks.WEATHERED_DARK_OAK_FENCE.get(), Goety.location("block/weathered_dark_oak_planks"));
            fenceBlockWithItem(ModBlocks.WINDSWEPT_FENCE.get(), Goety.location("block/windswept_planks"));
            fenceBlockWithItem(ModBlocks.PINE_FENCE.get(), Goety.location("block/pine_planks"));
            fenceBlockWithItem(ModBlocks.STEEP_FENCE.get(), Goety.location("block/steep_planks"));
            fenceBlockWithItem(ModBlocks.CHORUS_FENCE.get(), Goety.location("block/chorus_planks"));
            fenceBlockWithItem(ModBlocks.CORRUPT_CHORUS_FENCE.get(), Goety.location("block/corrupt_chorus_planks"));
            fenceBlockWithItem(ModBlocks.CRAGROCKS_FENCE.get(), Goety.location("block/cragrocks"));

            fenceBlockWithItem(ModBlocks.END_ROCK_BRICK_FENCE.get(), Goety.location("block/end_rock_bricks"));
            fenceBlockWithItem(ModBlocks.SMOOTH_END_STONE_FENCE.get(), Goety.location("block/smooth_end_stone"));

            cubeColumn(ModBlocks.MARSH_BOOKSHELF.get(), Goety.location("block/marsh_bookshelf"), Goety.location("block/marsh_planks"));

            sideBottomTopBlock(ModBlocks.CHISELED_POLISHED_OMINOUS_STONE_BLOCK.get(), Goety.location("block/chiseled_polished_ominous_stone_top"), Goety.location("block/chiseled_polished_ominous_stone"), Goety.location("block/chiseled_polished_ominous_stone_top"));
            sideBottomTopBlock(ModBlocks.TOP_SOILED_END_BASALT.get(), Goety.location("block/end_soil"), Goety.location("block/top_soiled_end_basalt"), Goety.location("block/end_basalt_top"));
            sideBottomTopBlock(ModBlocks.BOTTOM_SOILED_END_BASALT.get(), Goety.location("block/end_basalt_top"), Goety.location("block/bottom_soiled_end_basalt"), Goety.location("block/end_soil"));
            sideBottomTopBlock(ModBlocks.TOP_DIRTY_END_BASALT.get(), Goety.location("block/end_dirt"), Goety.location("block/top_dirty_end_basalt"), Goety.location("block/end_basalt_top"));
            sideBottomTopBlock(ModBlocks.BOTTOM_DIRTY_END_BASALT.get(), Goety.location("block/end_basalt_top"), Goety.location("block/bottom_dirty_end_basalt"), Goety.location("block/end_dirt"));
            sideBottomTopBlock(ModBlocks.END_ROCK_SLATE.get(), Goety.location("block/end_rock_top"), Goety.location("block/end_rock_slate"), Goety.location("block/end_stone_slate_top"));
            sideBottomTopBlock(ModBlocks.END_STONE_SLATE_ROCK.get(), Goety.location("block/end_stone_slate_top"), Goety.location("block/end_stone_slate_rock"), Goety.location("block/end_rock_top"));

            logBlockWithItem(ModBlocks.HAUNTED_LOG.get());
            logBlockWithItem(ModBlocks.ROTTEN_LOG.get());
            logBlockWithItem(ModBlocks.MARSH_LOG.get());
            logBlockWithItem(ModBlocks.WINDSWEPT_LOG.get());
            logBlockWithItem(ModBlocks.PINE_LOG.get());
            logBlockWithItem(ModBlocks.CHORUS_LOG.get());
            logBlockWithItem(ModBlocks.CORRUPT_CHORUS_LOG.get());

            logBlockWithItem(ModBlocks.STRIPPED_HAUNTED_LOG.get());
            logBlockWithItem(ModBlocks.STRIPPED_ROTTEN_LOG.get());
            logBlockWithItem(ModBlocks.STRIPPED_MARSH_LOG.get());
            logBlockWithItem(ModBlocks.STRIPPED_WINDSWEPT_LOG.get());
            logBlockWithItem(ModBlocks.STRIPPED_PINE_LOG.get());

            logBlockWithItem(ModBlocks.RED_SILTSTONE_PILLAR_BLOCK.get());
            logBlockWithItem(ModBlocks.BLUE_SILTSTONE_PILLAR_BLOCK.get());
            logBlockWithItem(ModBlocks.GREEN_SILTSTONE_PILLAR_BLOCK.get());
            logBlockWithItem(ModBlocks.OMINOUS_STONE_PILLAR_BLOCK.get());

            logBlockWithItem(ModBlocks.END_BASALT.get());
            logBlockWithItem(ModBlocks.END_STONE_SLATE_BLOCK.get());
            logBlockWithItem(ModBlocks.END_STONE_PILLAR_BLOCK.get());
            logBlockWithItem(ModBlocks.CHORUS_END_STONE_PILLAR_BLOCK.get());
            logBlockWithItem(ModBlocks.INFUSED_END_STONE_PILLAR_BLOCK.get());

            columnBlockWithItem(ModBlocks.HAUNTED_WOOD.get(), Goety.location("block/haunted_log"));
            columnBlockWithItem(ModBlocks.ROTTEN_WOOD.get(), Goety.location("block/rotten_log"));
            columnBlockWithItem(ModBlocks.MARSH_WOOD.get(), Goety.location("block/marsh_log"));
            columnBlockWithItem(ModBlocks.WINDSWEPT_WOOD.get(), Goety.location("block/windswept_log"));
            columnBlockWithItem(ModBlocks.PINE_WOOD.get(), Goety.location("block/pine_log"));
            columnBlockWithItem(ModBlocks.STEEP_WOOD.get(), Goety.location("block/steep_log"));
            columnBlockWithItem(ModBlocks.CHORUS_WOOD.get(), Goety.location("block/chorus_log"));
            columnBlockWithItem(ModBlocks.BLOSSOMING_CHORUS_WOOD.get(), Goety.location("block/blossoming_chorus_wood"));
            columnBlockWithItem(ModBlocks.BLOOMING_CHORUS_WOOD.get(), Goety.location("block/blooming_chorus_wood"));
            columnBlockWithItem(ModBlocks.CORRUPT_CHORUS_WOOD.get(), Goety.location("block/corrupt_chorus_log"));

            columnBlockWithItem(ModBlocks.STRIPPED_HAUNTED_WOOD.get(), Goety.location("block/stripped_haunted_log"));
            columnBlockWithItem(ModBlocks.STRIPPED_ROTTEN_WOOD.get(), Goety.location("block/stripped_rotten_log"));
            columnBlockWithItem(ModBlocks.STRIPPED_MARSH_WOOD.get(), Goety.location("block/stripped_marsh_log"));
            columnBlockWithItem(ModBlocks.STRIPPED_WINDSWEPT_WOOD.get(), Goety.location("block/stripped_windswept_log"));
            columnBlockWithItem(ModBlocks.STRIPPED_PINE_WOOD.get(), Goety.location("block/stripped_pine_log"));

            columnBlockWithItem(ModBlocks.END_ROCK_BRICKS.get(), Goety.location("block/end_rock_bricks"));
            columnBlockWithItem(ModBlocks.SOILED_END_ROCK_BRICKS.get(), Goety.location("block/soiled_end_rock_bricks"));
            columnBlockWithItem(ModBlocks.GRASSY_END_ROCK_BRICKS.get(), Goety.location("block/grassy_end_rock_bricks"));

            pressurePlateWithItem(ModBlocks.HAUNTED_PRESSURE_PLATE.get(), Goety.location("block/haunted_planks"));
            pressurePlateWithItem(ModBlocks.ROTTEN_PRESSURE_PLATE.get(), Goety.location("block/rotten_planks"));
            pressurePlateWithItem(ModBlocks.MARSH_PRESSURE_PLATE.get(), Goety.location("block/marsh_planks"));
            pressurePlateWithItem(ModBlocks.WINDSWEPT_PRESSURE_PLATE.get(), Goety.location("block/windswept_planks"));
            pressurePlateWithItem(ModBlocks.PINE_PRESSURE_PLATE.get(), Goety.location("block/pine_planks"));
            pressurePlateWithItem(ModBlocks.STEEP_PRESSURE_PLATE.get(), Goety.location("block/steep_planks"));
            pressurePlateWithItem(ModBlocks.CHORUS_PRESSURE_PLATE.get(), Goety.location("block/chorus_planks"));
            pressurePlateWithItem(ModBlocks.CORRUPT_CHORUS_PRESSURE_PLATE.get(), Goety.location("block/corrupt_chorus_planks"));

            slabBlockWithItem(ModBlocks.HAUNTED_SLAB.get(), Goety.location("block/haunted_planks"));
            slabBlockWithItem(ModBlocks.ROTTEN_SLAB.get(), Goety.location("block/rotten_planks"));
            slabBlockWithItem(ModBlocks.MARSH_SLAB.get(), Goety.location("block/marsh_planks"));
            slabBlockWithItem(ModBlocks.WEATHERED_OAK_SLAB.get(), Goety.location("block/weathered_oak_planks"));
            slabBlockWithItem(ModBlocks.WEATHERED_DARK_OAK_SLAB.get(), Goety.location("block/weathered_dark_oak_planks"));
            slabBlockWithItem(ModBlocks.WINDSWEPT_SLAB.get(), Goety.location("block/windswept_planks"));
            slabBlockWithItem(ModBlocks.PINE_SLAB.get(), Goety.location("block/pine_planks"));
            slabBlockWithItem(ModBlocks.COMPACTED_WINDSWEPT_SLAB.get(), Goety.location("block/compacted_windswept_planks"));
            slabBlockWithItem(ModBlocks.COMPACTED_PINE_SLAB.get(), Goety.location("block/compacted_pine_planks"));
            slabBlockWithItem(ModBlocks.STEEP_SLAB.get(), Goety.location("block/steep_planks"));
            slabBlockWithItem(ModBlocks.STEEP_WOOD_SLAB.get(), Goety.location("block/steep_wood"), Goety.location("block/steep_log"));
            slabBlockWithItem(ModBlocks.SKY_WOOD_SLAB.get(), Goety.location("block/sky_wood_planks"));
            slabBlockWithItem(ModBlocks.CHORUS_SLAB.get(), Goety.location("block/chorus_planks"));
            slabBlockWithItem(ModBlocks.CHORUS_WOOD_SLAB.get(), Goety.location("block/chorus_wood"), Goety.location("block/chorus_log"), Goety.location("block/chorus_log"));
            slabBlockWithItem(ModBlocks.CORRUPT_CHORUS_SLAB.get(), Goety.location("block/corrupt_chorus_planks"));

            slabBlockWithItem(ModBlocks.CRACKED_MARBLE_SLAB.get(), Goety.location("block/cracked_marble"));
            slabBlockWithItem(ModBlocks.SMOOTH_MARBLE_SLAB.get(), Goety.location("block/marble"));
            slabBlockWithItem(ModBlocks.SLATE_MARBLE_SLAB.get(), Goety.location("block/slate_marble"));

            slabBlockWithItem(ModBlocks.CRAGROCKS_SLAB.get(), Goety.location("block/cragrocks"));
            slabBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_SLIGHT_SLAB.get(), Goety.location("block/mossy_cragrocks_slight"));
            slabBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_SLAB.get(), Goety.location("block/mossy_cragrocks"));
            slabBlockWithItem(ModBlocks.MOSSY_CRAGROCKS_HEAVY_SLAB.get(), Goety.location("block/mossy_cragrocks_heavy"));
            slabBlockWithItem(ModBlocks.CRAG_TILE_SLAB.get(), Goety.location("block/crag_tiles"));
            slabBlockWithItem(ModBlocks.CRAG_BRICK_SLAB.get(), Goety.location("block/crag_bricks"));
            slabBlockWithItem(ModBlocks.SNOWY_CRAG_BRICK_SLAB.get(), Goety.location("block/snowy_crag_bricks"));

            slabBlockWithItem(ModBlocks.HIGHROCK_SLAB.get(), Goety.location("block/highrock"));
            slabBlockWithItem(ModBlocks.POLISHED_HIGHROCK_SLAB.get(), Goety.location("block/polished_highrock"));
            slabBlockWithItem(ModBlocks.HIGHROCK_BRICK_SLAB.get(), Goety.location("block/highrock_bricks"));
            slabBlockWithItem(ModBlocks.SILT_HIGHROCK_SLAB.get(), Goety.location("block/silt_highrock"));

            slabBlockWithItem(ModBlocks.SILTSTONE_SLAB.get(), Goety.location("block/siltstone"));
            slabBlockWithItem(ModBlocks.SMOOTH_SILTSTONE_SLAB.get(), Goety.location("block/smooth_siltstone"));
            slabBlockWithItem(ModBlocks.COBBLED_SILTSTONE_SLAB.get(), Goety.location("block/cobbled_siltstone"));
            slabBlockWithItem(ModBlocks.SNOWY_COBBLED_SILTSTONE_SLAB.get(), Goety.location("block/snowy_cobbled_siltstone"));
            slabBlockWithItem(ModBlocks.SILTSTONE_BRICK_SLAB.get(), Goety.location("block/siltstone_bricks"));
            slabBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_SLAB.get(), Goety.location("block/snowy_siltstone_bricks_slight"));
            slabBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_SLAB.get(), Goety.location("block/snowy_siltstone_bricks"));
            slabBlockWithItem(ModBlocks.SILTSTONE_TILE_SLAB.get(), Goety.location("block/siltstone_tiles"));
            slabBlockWithItem(ModBlocks.SILTSTONE_PAVEMENT_SLAB.get(), Goety.location("block/siltstone_pavement"));

            slabBlockWithItem(ModBlocks.OMINOUS_STONE_SLAB.get(), Goety.location("block/ominous_stone"));
            slabBlockWithItem(ModBlocks.COBBLED_OMINOUS_STONE_SLAB.get(), Goety.location("block/cobbled_ominous_stone"));
            slabBlockWithItem(ModBlocks.POLISHED_OMINOUS_STONE_SLAB.get(), Goety.location("block/polished_ominous_stone"));
            slabBlockWithItem(ModBlocks.POLISHED_DARK_OMINOUS_STONE_SLAB.get(), Goety.location("block/polished_dark_ominous_stone"));
            slabBlockWithItem(ModBlocks.OMINOUS_STONE_BRICK_SLAB.get(), Goety.location("block/ominous_stone_bricks"));
            slabBlockWithItem(ModBlocks.OMINOUS_STONE_TILE_SLAB.get(), Goety.location("block/ominous_stone_tiles"));
            slabBlockWithItem(ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB.get(), Goety.location("block/ominous_stone_pavement"));
            slabBlockWithItem(ModBlocks.OMINOUS_STONE_PILLAR_SLAB.get(), Goety.location("block/ominous_stone_pillar"), Goety.location("block/ominous_stone_pillar"), Goety.location("block/ominous_stone_pillar_top"));

            slabBlockWithItem(ModBlocks.DARK_DIRT_SLAB.get(), Goety.location("block/dark_dirt"));

            slabBlockWithItem(ModBlocks.SNOW_BRICK_SLAB.get(), Goety.location("block/snow_bricks"));

            slabBlockWithItem(ModBlocks.END_MUD_SLAB.get(), Goety.location("block/end_mud"));

            slabBlockWithItem(ModBlocks.END_DIRT_SLAB.get(), Goety.location("block/end_dirt"));

            slabBlockWithItem(ModBlocks.END_BASALT_SLAB.get(), Goety.location("block/end_basalt"), Goety.location("block/end_basalt"), Goety.location("block/end_basalt_top"));

            slabBlockWithItem(ModBlocks.END_BASALT_BRICK_SLAB.get(), Goety.location("block/end_basalt_bricks"));

            slabBlockWithItem(ModBlocks.END_ROCK_SLAB.get(), Goety.location("block/end_rock"), Goety.location("block/end_rock"), Goety.location("block/end_rock_top"));
            slabBlockWithItem(ModBlocks.END_ROCK_BRICK_SLAB.get(), Goety.location("block/end_rock_bricks"));

            slabBlockWithItem(ModBlocks.END_LIMESTONE_SLAB.get(), Goety.location("block/end_limestone"));

            slabBlockWithItem(ModBlocks.END_STONE_SLAB.get(), Identifier.parse("block/end_stone"));
            slabBlockWithItem(ModBlocks.END_STONE_TILE_SLAB.get(), Goety.location("block/end_stone_tiles"));
            slabBlockWithItem(ModBlocks.SMOOTH_END_STONE_SLAB.get(), Goety.location("block/smooth_end_stone"));
            slabBlockWithItem(ModBlocks.COBBLED_END_STONE_SLAB.get(), Goety.location("block/cobbled_end_stone"));

            stairsBlockWithItem(ModBlocks.HAUNTED_STAIRS.get(), Goety.location("block/haunted_planks"));
            stairsBlockWithItem(ModBlocks.ROTTEN_STAIRS.get(), Goety.location("block/rotten_planks"));
            stairsBlockWithItem(ModBlocks.MARSH_STAIRS.get(), Goety.location("block/marsh_planks"));
            stairsBlockWithItem(ModBlocks.WEATHERED_OAK_STAIRS.get(), Goety.location("block/weathered_oak_planks"));
            stairsBlockWithItem(ModBlocks.WEATHERED_DARK_OAK_STAIRS.get(), Goety.location("block/weathered_dark_oak_planks"));
            stairsBlockWithItem(ModBlocks.WINDSWEPT_STAIRS.get(), Goety.location("block/windswept_planks"));
            stairsBlockWithItem(ModBlocks.PINE_STAIRS.get(), Goety.location("block/pine_planks"));
            stairsBlockWithItem(ModBlocks.STEEP_STAIRS.get(), Goety.location("block/steep_planks"));
            stairsBlockWithItem(ModBlocks.SKY_WOOD_STAIRS.get(), Goety.location("block/sky_wood_planks"));
            stairsBlockWithItem(ModBlocks.CHORUS_STAIRS.get(), Goety.location("block/chorus_planks"));
            stairsBlockWithItem(ModBlocks.CHORUS_WOOD_STAIRS.get(), Goety.location("block/chorus_log"));
            stairsBlockWithItem(ModBlocks.CORRUPT_CHORUS_STAIRS.get(), Goety.location("block/corrupt_chorus_planks"));

            stairsBlockWithItem(ModBlocks.MARBLE_STAIRS_BLOCK.get(), Goety.location("block/marble"));
            stairsBlockWithItem(ModBlocks.SLATE_MARBLE_STAIRS_BLOCK.get(), Goety.location("block/slate_marble"));

            stairsBlockWithItem(ModBlocks.CRAGROCKS_STAIRS.get(), Goety.location("block/cragrocks"));
            stairsBlockWithItem(ModBlocks.CRAG_TILE_STAIRS.get(), Goety.location("block/crag_tiles"));
            stairsBlockWithItem(ModBlocks.CRAG_BRICK_STAIRS.get(), Goety.location("block/crag_bricks"));
            stairsBlockWithItem(ModBlocks.SNOWY_CRAG_BRICK_STAIRS.get(), Goety.location("block/snowy_crag_bricks"));

            stairsBlockWithItem(ModBlocks.HIGHROCK_STAIRS.get(), Goety.location("block/highrock"));
            stairsBlockWithItem(ModBlocks.POLISHED_HIGHROCK_STAIRS.get(), Goety.location("block/polished_highrock"));
            stairsBlockWithItem(ModBlocks.HIGHROCK_BRICK_STAIRS.get(), Goety.location("block/highrock_bricks"));

            stairsBlockWithItem(ModBlocks.SILTSTONE_STAIRS.get(), Goety.location("block/siltstone"));
            stairsBlockWithItem(ModBlocks.SMOOTH_SILTSTONE_STAIRS.get(), Goety.location("block/smooth_siltstone"));
            stairsBlockWithItem(ModBlocks.COBBLED_SILTSTONE_STAIRS.get(), Goety.location("block/cobbled_siltstone"));
            stairsBlockWithItem(ModBlocks.SNOWY_COBBLED_SILTSTONE_STAIRS.get(), Goety.location("block/snowy_cobbled_siltstone"));
            stairsBlockWithItem(ModBlocks.SILTSTONE_BRICK_STAIRS.get(), Goety.location("block/siltstone_bricks"));
            stairsBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_STAIRS.get(), Goety.location("block/snowy_siltstone_bricks_slight"));
            stairsBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_STAIRS.get(), Goety.location("block/snowy_siltstone_bricks"));
            stairsBlockWithItem(ModBlocks.SILTSTONE_TILE_STAIRS.get(), Goety.location("block/siltstone_tiles"));
            stairsBlockWithItem(ModBlocks.SILTSTONE_PAVEMENT_STAIRS.get(), Goety.location("block/siltstone_pavement"));

            stairsBlockWithItem(ModBlocks.OMINOUS_STONE_STAIRS.get(), Goety.location("block/ominous_stone"));
            stairsBlockWithItem(ModBlocks.COBBLED_OMINOUS_STONE_STAIRS.get(), Goety.location("block/cobbled_ominous_stone"));
            stairsBlockWithItem(ModBlocks.POLISHED_OMINOUS_STONE_STAIRS.get(), Goety.location("block/polished_ominous_stone"));
            stairsBlockWithItem(ModBlocks.POLISHED_DARK_OMINOUS_STONE_STAIRS.get(), Goety.location("block/polished_dark_ominous_stone"));
            stairsBlockWithItem(ModBlocks.OMINOUS_STONE_BRICK_STAIRS.get(), Goety.location("block/ominous_stone_bricks"));
            stairsBlockWithItem(ModBlocks.OMINOUS_STONE_TILE_STAIRS.get(), Goety.location("block/ominous_stone_tiles"));
            stairsBlockWithItem(ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS.get(), Goety.location("block/ominous_stone_pavement"));

            stairsBlockWithItem(ModBlocks.SNOW_BRICK_STAIRS_BLOCK.get(), Goety.location("block/snow_bricks"));

            stairsBlockWithItem(ModBlocks.END_BASALT_STAIRS.get(), Goety.location("block/end_basalt"));

            stairsBlockWithItem(ModBlocks.END_BASALT_BRICK_STAIRS.get(), Goety.location("block/end_basalt_bricks"));
            stairsBlockWithItem(ModBlocks.END_ROCK_STAIRS.get(), Goety.location("block/end_rock"), Goety.location("block/end_rock_top"), Goety.location("block/end_rock_top"));
            stairsBlockWithItem(ModBlocks.END_ROCK_BRICK_STAIRS.get(), Goety.location("block/end_rock_bricks"));
            stairsBlockWithItem(ModBlocks.END_LIMESTONE_STAIRS.get(), Goety.location("block/end_limestone"));
            stairsBlockWithItem(ModBlocks.END_STONE_TILE_STAIRS_BLOCK.get(), Goety.location("block/end_stone_tiles"));
            stairsBlockWithItem(ModBlocks.SMOOTH_END_STONE_STAIRS_BLOCK.get(), Goety.location("block/smooth_end_stone"));
            stairsBlockWithItem(ModBlocks.COBBLED_END_STONE_STAIRS_BLOCK.get(), Goety.location("block/cobbled_end_stone"));

            trapdoorBlock(ModBlocks.HAUNTED_TRAPDOOR.get(), true);
            trapdoorBlock(ModBlocks.ROTTEN_TRAPDOOR.get(), true);
            trapdoorBlock(ModBlocks.MARSH_TRAPDOOR.get(), true);
            trapdoorBlock(ModBlocks.WINDSWEPT_TRAPDOOR.get(), false);
            trapdoorBlock(ModBlocks.PINE_TRAPDOOR.get(), false);
            trapdoorBlock(ModBlocks.CHORUS_TRAPDOOR.get(), false);
            trapdoorBlock(ModBlocks.CORRUPT_CHORUS_TRAPDOOR.get(), false);

            wallBlockWithItem(ModBlocks.CRAGROCKS_WALL_BLOCK.get(), Goety.location("block/cragrocks"));
            wallBlockWithItem(ModBlocks.CRAG_TILE_WALL_BLOCK.get(), Goety.location("block/crag_tiles"));
            wallBlockWithItem(ModBlocks.CRAG_BRICK_WALL_BLOCK.get(), Goety.location("block/crag_bricks"));
            wallBlockWithItem(ModBlocks.SNOWY_CRAG_BRICK_WALL_BLOCK.get(), Goety.location("block/snowy_crag_bricks"));

            wallBlockWithItem(ModBlocks.HIGHROCK_WALL_BLOCK.get(), Goety.location("block/highrock"));
            wallBlockWithItem(ModBlocks.POLISHED_HIGHROCK_WALL_BLOCK.get(), Goety.location("block/polished_highrock"));
            wallBlockWithItem(ModBlocks.HIGHROCK_BRICK_WALL_BLOCK.get(), Goety.location("block/highrock_bricks"));

            wallBlockWithItem(ModBlocks.SILTSTONE_WALL_BLOCK.get(), Goety.location("block/siltstone"));
            wallBlockWithItem(ModBlocks.SMOOTH_SILTSTONE_WALL_BLOCK.get(), Goety.location("block/smooth_siltstone"));
            wallBlockWithItem(ModBlocks.COBBLED_SILTSTONE_WALL_BLOCK.get(), Goety.location("block/cobbled_siltstone"));
            wallBlockWithItem(ModBlocks.SNOWY_COBBLED_SILTSTONE_WALL_BLOCK.get(), Goety.location("block/snowy_cobbled_siltstone"));
            wallBlockWithItem(ModBlocks.SILTSTONE_TILE_WALL_BLOCK.get(), Goety.location("block/siltstone_tiles"));
            wallBlockWithItem(ModBlocks.SILTSTONE_BRICK_WALL_BLOCK.get(), Goety.location("block/siltstone_bricks"));
            wallBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_WALL_BLOCK.get(), Goety.location("block/snowy_siltstone_bricks_slight"));
            wallBlockWithItem(ModBlocks.SNOWY_SILTSTONE_BRICK_WALL_BLOCK.get(), Goety.location("block/snowy_siltstone_bricks"));
            wallBlockWithItem(ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK.get(), Goety.location("block/siltstone_pavement"));

            wallBlockWithItem(ModBlocks.INDENTED_GOLD_WALL_BLOCK.get(), Goety.location("block/indented_gold"));

            wallBlockWithItem(ModBlocks.COBBLED_OMINOUS_STONE_WALL_BLOCK.get(), Goety.location("block/cobbled_ominous_stone"));
            wallBlockWithItem(ModBlocks.POLISHED_OMINOUS_STONE_WALL_BLOCK.get(), Goety.location("block/polished_ominous_stone"));
            wallBlockWithItem(ModBlocks.POLISHED_DARK_OMINOUS_STONE_WALL_BLOCK.get(), Goety.location("block/polished_dark_ominous_stone"));
            wallBlockWithItem(ModBlocks.OMINOUS_STONE_BRICK_WALL_BLOCK.get(), Goety.location("block/ominous_stone_bricks"));
            wallBlockWithItem(ModBlocks.OMINOUS_STONE_TILE_WALL_BLOCK.get(), Goety.location("block/ominous_stone_tiles"));

            wallBlockWithItem(ModBlocks.SNOW_BRICK_WALL_BLOCK.get(), Goety.location("block/snow_bricks"));

            wallBlockWithItem(ModBlocks.END_ROCK_BRICK_WALL_BLOCK.get(), Goety.location("block/end_rock_bricks"));
            wallBlockWithItem(ModBlocks.SMOOTH_END_STONE_WALL_BLOCK.get(), Goety.location("block/smooth_end_stone"));
            wallBlockWithItem(ModBlocks.COBBLED_END_STONE_WALL_BLOCK.get(), Goety.location("block/cobbled_end_stone"));

            wallBlockWithItem(ModBlocks.PURPUR_WALL.get(), Identifier.parse("block/purpur_block"));

            wallBlockWithItem(ModBlocks.WINDSWEPT_PLANK_WALL_BLOCK.get(), Goety.location("block/windswept_plank_wall"));
            wallBlockWithItem(ModBlocks.SNOWY_WINDSWEPT_PLANK_WALL_BLOCK.get(), Goety.location("block/snowy_windswept_plank_wall"));

            wallBlockWithItem(ModBlocks.STEEP_WALL_BLOCK.get(), Goety.location("block/steep_log"));
            wallBlockWithItem(ModBlocks.STUDDED_STEEP_WALL_BLOCK.get(), Goety.location("block/studded_steep_log"));
            wallBlockWithItem(ModBlocks.LINED_STEEP_WALL_BLOCK.get(), Goety.location("block/lined_steep_log"));
            wallBlockWithItem(ModBlocks.RIMMED_STEEP_WALL_BLOCK.get(), Goety.location("block/rimmed_steep_log"));
        }

        private void simpleBlockWithItem(Block block) {
            this.generator.createTrivialCube(block);
        }

        private void slabBlockWithItem(Block block, Identifier texture) {
            slabBlockWithItem(block, texture, texture, texture);
        }

        private void slabBlockWithItem(Block block, Identifier doubleSlab, Identifier texture) {
            slabBlockWithItem(block, doubleSlab, texture, texture);
        }

        private void slabBlockWithItem(Block block, Identifier doubleSlab, Identifier side, Identifier top) {
            TextureMapping textures = topBottom(side, top, top);
            MultiVariant bottom = variant(ModelTemplates.SLAB_BOTTOM, block, textures);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createSlab(block, bottom,
                    variant(ModelTemplates.SLAB_TOP, block, textures), BlockModelGenerators.plainVariant(doubleSlab)));
            item(block, modelId(block));
        }

        private void stairsBlockWithItem(Block block, Identifier texture) {
            stairsBlockWithItem(block, texture, texture, texture);
        }

        private void stairsBlockWithItem(Block block, Identifier side, Identifier bottom, Identifier top) {
            TextureMapping textures = topBottom(side, bottom, top);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createStairs(block,
                    variant(ModelTemplates.STAIRS_INNER, block, textures), variant(ModelTemplates.STAIRS_STRAIGHT, block, textures),
                    variant(ModelTemplates.STAIRS_OUTER, block, textures)));
            item(block, modelId(block));
        }

        private void buttonBlockWithItem(Block block, Identifier texture) {
            TextureMapping mapping = texture(texture);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createButton(block,
                    variant(ModelTemplates.BUTTON, block, mapping), variant(ModelTemplates.BUTTON_PRESSED, block, mapping)));
            item(block, ModelTemplates.BUTTON_INVENTORY.create(block, mapping, this.generator.modelOutput));
        }

        private void sideBottomTopBlock(Block block, Identifier top, Identifier side, Identifier bottom) {
            this.generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                    variant(ModelTemplates.CUBE_BOTTOM_TOP, block, topBottom(side, bottom, top))));
            item(block, modelId(block));
        }

        private void cubeColumn(Block block, Identifier side, Identifier end) {
            TextureMapping textures = TextureMapping.column(new Material(side), new Material(end));
            this.generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                    variant(ModelTemplates.CUBE_COLUMN, block, textures)));
            item(block, modelId(block));
        }

        private void logBlockWithItem(Block block) {
            TextureMapping textures = TextureMapping.logColumn(block);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createRotatedPillarWithHorizontalVariant(block,
                    variant(ModelTemplates.CUBE_COLUMN, block, textures),
                    variant(ModelTemplates.CUBE_COLUMN_HORIZONTAL, block, textures)));
            item(block, modelId(block));
        }

        private void columnBlockWithItem(Block block, Identifier texture) {
            TextureMapping textures = TextureMapping.column(new Material(texture), new Material(texture));
            this.generator.blockStateOutput.accept(BlockModelGenerators.createAxisAlignedPillarBlock(block,
                    variant(ModelTemplates.CUBE_COLUMN, block, textures)));
            item(block, modelId(block));
        }

        private void fenceGateWithItem(Block block, Identifier texture) {
            TextureMapping mapping = texture(texture);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createFenceGate(block,
                    variant(ModelTemplates.FENCE_GATE_CLOSED, block, mapping), variant(ModelTemplates.FENCE_GATE_OPEN, block, mapping),
                    variant(ModelTemplates.FENCE_GATE_WALL_CLOSED, block, mapping),
                    variant(ModelTemplates.FENCE_GATE_WALL_OPEN, block, mapping), true));
            item(block, modelId(block));
        }

        private void fenceBlockWithItem(Block block, Identifier texture) {
            TextureMapping mapping = texture(texture);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createFence(block,
                    variant(ModelTemplates.FENCE_POST, block, mapping), variant(ModelTemplates.FENCE_SIDE, block, mapping)));
            item(block, ModelTemplates.FENCE_INVENTORY.create(block, mapping, this.generator.modelOutput));
        }

        private void pressurePlateWithItem(Block block, Identifier texture) {
            TextureMapping mapping = texture(texture);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createPressurePlate(block,
                    variant(ModelTemplates.PRESSURE_PLATE_UP, block, mapping),
                    variant(ModelTemplates.PRESSURE_PLATE_DOWN, block, mapping)));
            item(block, modelId(block));
        }

        private void wallBlockWithItem(Block block, Identifier texture) {
            TextureMapping mapping = texture(texture);
            this.generator.blockStateOutput.accept(BlockModelGenerators.createWall(block,
                    variant(ModelTemplates.WALL_POST, block, mapping), variant(ModelTemplates.WALL_LOW_SIDE, block, mapping),
                    variant(ModelTemplates.WALL_TALL_SIDE, block, mapping)));
            item(block, ModelTemplates.WALL_INVENTORY.create(block, mapping, this.generator.modelOutput));
        }

        private void doorBlock(Block block) {
            this.generator.createDoor(block);
        }

        private void trapdoorBlock(Block block, boolean orientable) {
            if (orientable) {
                this.generator.createOrientableTrapdoor(block);
            } else {
                this.generator.createTrapdoor(block);
            }
        }

        private void builtinEntity(Block block, String particle) {
            this.generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                    variant(ModelTemplates.PARTICLE_ONLY, block,
                            TextureMapping.particle(new Material(Identifier.parse(particle))))));
        }

        private void sarcophagus(Block block, String particle) {
            builtinEntity(block, particle);
            JsonObject model = specialItem(null);
            JsonObject display = new JsonObject();
            transform(display, "head", triple(0, 180, 0), triple(0, 10, -8), 1);
            transform(display, "fixed", triple(270, 0, 0), triple(0, 4, -2), 0.5F);
            transform(display, "gui", triple(30, -20, 0), triple(0, -2, 0), 0.475F);
            transform(display, "ground", triple(0, 0, 0), triple(0, 1, 2), 0.25F);
            transform(display, "thirdperson_righthand", triple(30, -20, 0), triple(0, 2, 1), 0.23F);
            transform(display, "firstperson_righthand", triple(30, -20, 0), triple(0, 0, 2), 0.375F);
            model.add("display", display);
            this.generator.modelOutput.accept(itemModelId(block), () -> model);
        }

        private void plushie(Block block) {
            String particle = "minecraft:block/white_wool";
            builtinEntity(block, particle);
            JsonObject model = specialItem(particle);
            JsonObject display = new JsonObject();
            transform(display, "head", triple(180, 0, 180), triple(0, 30, 0), 3);
            transform(display, "fixed", triple(0, 180, 0), triple(0, 4, 0), 1);
            transform(display, "ground", triple(0, 0, 0), triple(0, 3, 0), 0.5F);
            transform(display, "thirdperson_righthand", triple(45, 45, 0), triple(0, 3, 0), 0.5F);
            transform(display, "firstperson_righthand", triple(0, 180, 0), triple(0, 0, 0), 1);
            model.add("display", display);
            this.generator.modelOutput.accept(itemModelId(block), () -> model);
        }

        private void sculpturedStatue(Block block) {
            String particle = "minecraft:block/stone_bricks";
            builtinEntity(block, particle);
            this.generator.modelOutput.accept(itemModelId(block), () -> specialItem(particle));
        }

        private static JsonObject specialItem(String particle) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:builtin/entity");
            if (particle != null) {
                JsonObject textures = new JsonObject();
                textures.addProperty("particle", particle);
                model.add("textures", textures);
            }
            return model;
        }

        private static void transform(JsonObject display, String context, JsonArray rotation, JsonArray translation, float scale) {
            JsonObject transform = new JsonObject();
            transform.add("rotation", rotation);
            transform.add("translation", translation);
            transform.add("scale", triple(scale, scale, scale));
            display.add(context, transform);
        }

        private static JsonArray triple(float x, float y, float z) {
            JsonArray values = new JsonArray();
            values.add(x);
            values.add(y);
            values.add(z);
            return values;
        }

        private void crossBlockWithItem(Block block) {
            this.generator.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                    variant(ModelTemplates.CROSS, block, TextureMapping.cross(block))));
            if (block.asItem() != Items.AIR) {
                Identifier model = ModelTemplates.FLAT_ITEM.create(block.asItem(), TextureMapping.layer0(block),
                        this.generator.modelOutput);
                item(block, model);
            }
        }

        private MultiVariant variant(ModelTemplate template, Block block, TextureMapping textures) {
            return BlockModelGenerators.plainVariant(template.create(block, textures, this.generator.modelOutput));
        }

        private void item(Block block, Identifier model) {
            if (block.asItem() != Items.AIR) {
                this.generator.itemModelOutput.accept(block.asItem(), ItemModelUtils.plainModel(model));
            }
        }

        private static TextureMapping texture(Identifier id) {
            Material material = new Material(id);
            return TextureMapping.defaultTexture(material).put(TextureSlot.WALL, material);
        }

        private static TextureMapping topBottom(Identifier side, Identifier bottom, Identifier top) {
            return new TextureMapping().put(TextureSlot.SIDE, new Material(side))
                    .put(TextureSlot.BOTTOM, new Material(bottom)).put(TextureSlot.TOP, new Material(top));
        }

        private static Identifier modelId(Block block) {
            return block.builtInRegistryHolder().key().identifier().withPrefix("block/");
        }

        private static Identifier itemModelId(Block block) {
            return block.builtInRegistryHolder().key().identifier().withPrefix("item/");
        }
    }
}
