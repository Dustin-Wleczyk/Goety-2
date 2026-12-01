package com.Polarice3.Goety.common.world.features;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class ConfiguredFeatures {
    public static final ResourceKey<Feature> SAPLING_HAUNTED_TREE = key("haunted_tree_sapling");
    public static final ResourceKey<Feature> SAPLING_ROTTEN_TREE = key("rotten_tree_sapling");
    public static final ResourceKey<Feature> SAPLING_FANCY_ROTTEN_TREE = key("fancy_rotten_tree_sapling");
    public static final ResourceKey<Feature> SAPLING_MARSH_TREE = key("marsh_tree_sapling");
    public static final ResourceKey<Feature> SAPLING_FANCY_MARSH_TREE = key("fancy_marsh_tree_sapling");
    public static final ResourceKey<Feature> WINDSWEPT_TREE = key("windswept_tree");
    public static final ResourceKey<Feature> WINDSWEPT_TREE_2 = key("second_windswept_tree");
    public static final ResourceKey<Feature> PINE_TREE = key("pine_tree");
    public static final ResourceKey<Feature> MEGA_PINE_TREE = key("mega_pine_tree");
    public static final ResourceKey<Feature> RED_MOSS_BONEMEAL = key("red_moss_bonemeal");
    public static final ResourceKey<Feature> CHORUS_TREE = key("chorus_tree");
    public static final ResourceKey<Feature> MEGA_CHORUS_TREE = key("mega_chorus_tree");
    public static final ResourceKey<Feature> CHORUS_BLOSSOM_TREE = key("chorus_blossom_tree");
    public static final ResourceKey<Feature> MEGA_CHORUS_BLOSSOM_TREE = key("mega_chorus_blossom_tree");
    public static final ResourceKey<Feature> MEGA_CHORUS_VOID_TREE = key("mega_chorus_void_tree");
    public static final ResourceKey<Feature> MEGA_CHORUS_BLOSSOM_VOID_TREE = key("mega_chorus_blossom_void_tree");
    public static final ResourceKey<Feature> CHORUS_GRASS_BLOCK_BONEMEAL = key("chorus_grass_block_bonemeal");
    public static final ResourceKey<Feature> END_GROWTH_BLOCK_BONEMEAL = key("end_growth_block_bonemeal");
    public static final ResourceKey<Feature> END_VEGETATION_BONEMEAL = key("end_vegetation_bonemeal");
    public static final ResourceKey<Feature> END_SOIL_BONEMEAL = key("end_soil_bonemeal");

    private ConfiguredFeatures() {
    }

    private static ResourceKey<Feature> key(String path) {
        return ResourceKey.create(Registries.FEATURE, Goety.location(path));
    }
}
