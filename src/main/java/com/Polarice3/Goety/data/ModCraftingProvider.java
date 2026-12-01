package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class ModCraftingProvider extends RecipeProvider {
    public ModCraftingProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CRYPT_PILLAR_BLOCK.get(), 2)
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.CRYPT_STONE_POLISHED_BLOCK.get())
                .unlockedBy("has_item", has(ModBlocks.CRYPT_STONE_POLISHED_BLOCK.get()))
                .save(this.output, loc("crypt/crypt_pillar"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CRYPT_STONE_CHISELED_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.CRYPT_STONE_POLISHED_SLAB_BLOCK.get())
                .unlockedBy("has_item", has(ModBlocks.CRYPT_STONE_POLISHED_SLAB_BLOCK.get()))
                .save(this.output, loc("crypt/crypt_stone_chiseled"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CRYPT_PLINTH_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.CRYPT_STONE_SLAB_BLOCK.get())
                .unlockedBy("has_item", has(ModBlocks.CRYPT_STONE_SLAB_BLOCK.get()))
                .save(this.output, loc("crypt/crypt_plinth"));

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SILTSTONE_PILLAR_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.SILTSTONE_TILE_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.SILTSTONE_TILE_SLAB.get()))
                .save(this.output, loc("silt/siltstone_pillar"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_SILTSTONE_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.SILTSTONE_PAVEMENT_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.SILTSTONE_PAVEMENT_SLAB.get()))
                .save(this.output, loc("silt/chiseled_siltstone"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.SILTSTONE_BRICK_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.SILTSTONE_BRICK_SLAB.get()))
                .save(this.output, loc("silt/chiseled_siltstone_bricks"));

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.OMINOUS_STONE_PILLAR_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.OMINOUS_STONE_TILE_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.OMINOUS_STONE_TILE_SLAB.get()))
                .save(this.output, loc("ominous/ominous_stone_pillar"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_OMINOUS_STONE_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.OMINOUS_STONE_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.OMINOUS_STONE_SLAB.get()))
                .save(this.output, loc("ominous/chiseled_ominous_stone"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_POLISHED_OMINOUS_STONE_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.POLISHED_OMINOUS_STONE_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.POLISHED_OMINOUS_STONE_SLAB.get()))
                .save(this.output, loc("ominous/chiseled_polished_ominous_stone"));
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_OMINOUS_STONE_BRICKS_BLOCK.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.OMINOUS_STONE_BRICK_SLAB.get())
                .unlockedBy("has_item", has(ModBlocks.OMINOUS_STONE_BRICK_SLAB.get()))
                .save(this.output, loc("ominous/chiseled_ominous_stone_bricks"));

        smelting("silt/smooth_siltstone", ModBlocks.COBBLED_SILTSTONE_BLOCK.get(), ModBlocks.SMOOTH_SILTSTONE_BLOCK.get());
        smelting("crypt/crypt_stone_polished", ModBlocks.CRYPT_STONE_BLOCK.get(), ModBlocks.CRYPT_STONE_POLISHED_BLOCK.get());
        smelting("ominous/ominous_stone", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get(), ModBlocks.OMINOUS_STONE_BLOCK.get());
        smelting("ominous/cracked_polished_ominous_stone", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK.get(), ModBlocks.CRACKED_POLISHED_OMINOUS_STONE_BLOCK.get());
        smelting("ominous/cracked_ominous_stone_bricks", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK.get(), ModBlocks.CRACKED_OMINOUS_STONE_BRICKS_BLOCK.get());

        twoByTwo("crypt/crypt_bricks", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_BRICKS_BLOCK);
        twoByTwo("crypt/crypt_tiles", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_TILES_BLOCK);

        twoByTwo("silt/smooth_siltstone", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_BLOCK);
        twoByTwo("silt/siltstone_bricks", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICKS_BLOCK);
        twoByTwo("silt/siltstone_tiles", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_TILES_BLOCK);
        twoByTwo("silt/siltstone_pavement", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_BLOCK);

        twoByTwo("ominous/polished_ominous_stone", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_BLOCK);
        twoByTwo("ominous/ominous_stone_bricks", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICKS_BLOCK);
        twoByTwo("ominous/ominous_stone_tiles", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_TILES_BLOCK);
        twoByTwo("ominous/ominous_stone_pavement", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK);

        slabBlock("crypt/crypt_stone", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_STONE_SLAB_BLOCK);
        slabBlock("crypt/crypt_stone_polished", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_SLAB_BLOCK);
        slabBlock("crypt/crypt_bricks", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_SLAB_BLOCK);
        slabBlock("crypt/crypt_tiles", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_SLAB_BLOCK);

        slabBlock("silt/siltstone", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_SLAB);
        slabBlock("silt/smooth_siltstone", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_SLAB);
        slabBlock("silt/cobbled_siltstone", ModBlocks.COBBLED_SILTSTONE_BLOCK, ModBlocks.COBBLED_SILTSTONE_SLAB);
        slabBlock("silt/snowy_cobbled_siltstone", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_SLAB);
        slabBlock("silt/siltstone_bricks", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_SLAB);
        slabBlock("silt/snowy_siltstone_bricks_slight", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_SLAB);
        slabBlock("silt/snowy_siltstone_bricks", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLAB);
        slabBlock("silt/siltstone_tiles", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_SLAB);
        slabBlock("silt/siltstone_pavement", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB);

        slabBlock("ominous/ominous_stone", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_SLAB);
        slabBlock("ominous/cobbled_ominous_stone", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_SLAB);
        slabBlock("ominous/polished_ominous_stone", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_SLAB);
        slabBlock("ominous/polished_dark_ominous_stone", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_SLAB);
        slabBlock("ominous/ominous_stone_bricks", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_SLAB);
        slabBlock("ominous/ominous_stone_tiles", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_TILE_SLAB);
        slabBlock("ominous/ominous_stone_pavement", ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB);
        slabBlock("ominous/ominous_stone_pillar", ModBlocks.OMINOUS_STONE_PILLAR_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB);

        stairsBlock("crypt/crypt_stone", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_STONE_STAIRS_BLOCK);
        stairsBlock("crypt/crypt_stone_polished", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_STAIRS_BLOCK);
        stairsBlock("crypt/crypt_bricks", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_STAIRS_BLOCK);
        stairsBlock("crypt/crypt_tiles", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_STAIRS_BLOCK);

        stairsBlock("silt/siltstone", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_STAIRS);
        stairsBlock("silt/smooth_siltstone", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_STAIRS);
        stairsBlock("silt/cobbled_siltstone", ModBlocks.COBBLED_SILTSTONE_BLOCK, ModBlocks.COBBLED_SILTSTONE_STAIRS);
        stairsBlock("silt/snowy_cobbled_siltstone", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_STAIRS);
        stairsBlock("silt/siltstone_bricks", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_STAIRS);
        stairsBlock("silt/snowy_siltstone_bricks_slight", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_STAIRS);
        stairsBlock("silt/snowy_siltstone_bricks", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_STAIRS);
        stairsBlock("silt/siltstone_tiles", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_STAIRS);
        stairsBlock("silt/siltstone_pavement", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);

        stairsBlock("ominous/ominous_stone", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_STAIRS);
        stairsBlock("ominous/cobbled_ominous_stone", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_STAIRS);
        stairsBlock("ominous/polished_ominous_stone", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_STAIRS);
        stairsBlock("ominous/polished_dark_ominous_stone", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_STAIRS);
        stairsBlock("ominous/ominous_stone_bricks", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_STAIRS);
        stairsBlock("ominous/ominous_stone_tiles", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_TILE_STAIRS);
        stairsBlock("ominous/ominous_stone_pavement", ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS);

        wallBlock("crypt/crypt_stone_polished", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_WALL_BLOCK);
        wallBlock("crypt/crypt_bricks", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_WALL_BLOCK);
        wallBlock("crypt/crypt_tiles", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_WALL_BLOCK);

        wallBlock("silt/siltstone", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_WALL_BLOCK);
        wallBlock("silt/smooth_siltstone", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_WALL_BLOCK);
        wallBlock("silt/cobbled_siltstone", ModBlocks.COBBLED_SILTSTONE_BLOCK, ModBlocks.COBBLED_SILTSTONE_WALL_BLOCK);
        wallBlock("silt/snowy_cobbled_siltstone", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_WALL_BLOCK);
        wallBlock("silt/siltstone_bricks", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_WALL_BLOCK);
        wallBlock("silt/snowy_siltstone_bricks_slight", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_WALL_BLOCK);
        wallBlock("silt/snowy_siltstone_bricks", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_WALL_BLOCK);
        wallBlock("silt/siltstone_tiles", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_WALL_BLOCK);
        wallBlock("silt/siltstone_pavement", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);

        wallBlock("ominous/cobbled_ominous_stone", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_WALL_BLOCK);
        wallBlock("ominous/polished_ominous_stone", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_WALL_BLOCK);
        wallBlock("ominous/polished_dark_ominous_stone", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_WALL_BLOCK);
        wallBlock("ominous/ominous_stone_bricks", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_WALL_BLOCK);
        wallBlock("ominous/ominous_stone_tiles", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_TILE_WALL_BLOCK);

        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_STONE_SLAB_BLOCK, 2);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_TILES_SLAB_BLOCK, 2);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_SLAB_BLOCK, 2);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_BRICKS_SLAB_BLOCK, 2);
        stoneCutting("crypt", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_SLAB_BLOCK, 2);
        stoneCutting("crypt", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_SLAB_BLOCK, 2);

        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_STONE_STAIRS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_TILES_STAIRS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_STAIRS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_BRICKS_STAIRS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_STAIRS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_STAIRS_BLOCK);

        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_TILES_WALL_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_POLISHED_WALL_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_BRICKS_WALL_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_BRICKS_BLOCK, ModBlocks.CRYPT_BRICKS_WALL_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_TILES_BLOCK, ModBlocks.CRYPT_TILES_WALL_BLOCK);

        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_TILES_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_BLOCK, ModBlocks.CRYPT_PLINTH_BLOCK);

        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_BRICKS_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_PILLAR_BLOCK);
        stoneCutting("crypt", ModBlocks.CRYPT_STONE_POLISHED_BLOCK, ModBlocks.CRYPT_STONE_CHISELED_BLOCK);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB, 2);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_SLAB, 2);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_TILE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB, 2);
        stoneCutting("silt", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_SLAB, 2);

        stoneCutting("silt", ModBlocks.COBBLED_SILTSTONE_SLAB, ModBlocks.COBBLED_SILTSTONE_SLAB, 2);

        stoneCutting("silt", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_SLAB, 2);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_SLAB, 2);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLAB, 2);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_STAIRS);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_STAIRS);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_STAIRS);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_TILE_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);
        stoneCutting("silt", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_STAIRS);

        stoneCutting("silt", ModBlocks.COBBLED_SILTSTONE_BLOCK, ModBlocks.COBBLED_SILTSTONE_STAIRS);

        stoneCutting("silt", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_STAIRS);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_STAIRS);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_STAIRS);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SMOOTH_SILTSTONE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_BRICK_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_TILE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_BRICK_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_TILE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_TILE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.SILTSTONE_PAVEMENT_WALL_BLOCK);

        stoneCutting("silt", ModBlocks.COBBLED_SILTSTONE_BLOCK, ModBlocks.COBBLED_SILTSTONE_WALL_BLOCK);

        stoneCutting("silt", ModBlocks.SNOWY_COBBLED_SILTSTONE_BLOCK, ModBlocks.SNOWY_COBBLED_SILTSTONE_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_SLIGHT_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_SLIGHT_WALL_BLOCK);
        stoneCutting("silt", ModBlocks.SNOWY_SILTSTONE_BRICKS_BLOCK, ModBlocks.SNOWY_SILTSTONE_BRICK_WALL_BLOCK);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.CHISELED_SILTSTONE_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.CHISELED_SILTSTONE_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.CHISELED_SILTSTONE_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.CHISELED_SILTSTONE_BLOCK);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_PAVEMENT_BLOCK, ModBlocks.CHISELED_SILTSTONE_BRICKS_BLOCK);

        stoneCutting("silt", ModBlocks.SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PILLAR_BLOCK);
        stoneCutting("silt", ModBlocks.SMOOTH_SILTSTONE_BLOCK, ModBlocks.SILTSTONE_PILLAR_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_BRICKS_BLOCK, ModBlocks.SILTSTONE_PILLAR_BLOCK);
        stoneCutting("silt", ModBlocks.SILTSTONE_TILES_BLOCK, ModBlocks.SILTSTONE_PILLAR_BLOCK);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_TILE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_TILE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_SLAB, 2);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_PILLAR_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_SLAB, 2);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_STAIRS);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_STAIRS);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_STAIRS);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_TILE_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_TILE_STAIRS);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_STAIRS);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILE_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_BRICK_WALL_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_TILE_WALL_BLOCK);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_OMINOUS_STONE_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICKS_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILES_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.CHISELED_OMINOUS_STONE_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.CHISELED_POLISHED_OMINOUS_STONE_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BLOCK, ModBlocks.CHISELED_OMINOUS_STONE_BRICKS_BLOCK);

        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_BRICKS_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_TILES_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.CHISELED_POLISHED_OMINOUS_STONE_BLOCK);
        stoneCutting("ominous", ModBlocks.POLISHED_OMINOUS_STONE_BLOCK, ModBlocks.CHISELED_OMINOUS_STONE_BRICKS_BLOCK);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_TILES_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_BRICKS_BLOCK, ModBlocks.CHISELED_OMINOUS_STONE_BRICKS_BLOCK);

        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PAVEMENT_BLOCK);
        stoneCutting("ominous", ModBlocks.OMINOUS_STONE_TILES_BLOCK, ModBlocks.OMINOUS_STONE_PILLAR_BLOCK);

        stoneCutting("ominous", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_STAIRS);
        stoneCutting("ominous", ModBlocks.COBBLED_OMINOUS_STONE_BLOCK, ModBlocks.COBBLED_OMINOUS_STONE_WALL_BLOCK);

        stoneCutting("ominous", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_SLAB, 2);
        stoneCutting("ominous", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_STAIRS);
        stoneCutting("ominous", ModBlocks.POLISHED_DARK_OMINOUS_STONE_BLOCK, ModBlocks.POLISHED_DARK_OMINOUS_STONE_WALL_BLOCK);
    }

    protected final void twoByTwo(String name, Supplier<? extends Block> input, Supplier<? extends Block> output) {
        twoByTwo( name, input, output, 4);
    }

    protected final void twoByTwo(String name, Supplier<? extends Block> input, Supplier<? extends Block> output, int amount) {
        shaped(RecipeCategory.BUILDING_BLOCKS, output.get(), amount)
                .pattern("##")
                .pattern("##")
                .define('#', input.get())
                .unlockedBy("has_item", has(input.get()))
                .save(this.output, loc(name));
    }

    protected final void stairsBlock(String name, Supplier<? extends Block> input, Supplier<? extends Block> output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, output.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', input.get())
                .unlockedBy("has_item", has(input.get()))
                .save(this.output, loc(name + "_stairs"));
    }

    protected final void slabBlock(String name, Supplier<? extends Block> input, Supplier<? extends Block> output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, output.get(), 6)
                .pattern("###")
                .define('#', input.get())
                .unlockedBy("has_item", has(input.get()))
                .save(this.output, loc(name + "_slab"));
    }

    protected final void wallBlock(String name, Supplier<? extends Block> input, Supplier<? extends Block> output) {
        shaped(RecipeCategory.BUILDING_BLOCKS, output.get(), 6)
                .pattern("###")
                .pattern("###")
                .define('#', input.get())
                .unlockedBy("has_item", has(input.get()))
                .save(this.output, loc(name + "_wall"));
    }

    private static ResourceKey<Recipe<?>> loc(String name) {
        return ResourceKey.create(Registries.RECIPE, Goety.location(name));
    }

    public final void stoneCutting(String folder, Supplier<? extends Block> input, Supplier<? extends Block> output) {
        stoneCutting( folder, input, output, 1);
    }

    public final void stoneCutting(String folder, Supplier<? extends Block> input, Supplier<? extends Block> output, int amount) {
        SingleItemRecipeBuilder
                .stonecutting(Ingredient.of(input.get()), RecipeCategory.BUILDING_BLOCKS, output.get(), amount)
                .unlockedBy("has_item", has(input.get()))
                .save(this.output, loc(folder + "/" + getConversionRecipeName(input.get(), output.get()) + "_stonecutting"));
    }

    public final void smelting(String name, ItemLike input, ItemLike output){
        SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(input), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, output, 0.35F, 200)
                .unlockedBy("has_item", has(input))
                .save(this.output, loc(name + "_smelting"));
    }
}
