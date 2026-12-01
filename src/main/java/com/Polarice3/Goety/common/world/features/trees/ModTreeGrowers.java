package com.Polarice3.Goety.common.world.features.trees;

import com.Polarice3.Goety.common.world.features.ConfiguredFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

public final class ModTreeGrowers {
    public static final TreeGrower HAUNTED = grower("haunted", WeightedList.of(), WeightedList.of(ConfiguredFeatures.SAPLING_HAUNTED_TREE));
    public static final TreeGrower ROTTEN = grower("rotten", WeightedList.of(),
            choices(ConfiguredFeatures.SAPLING_ROTTEN_TREE, 9, ConfiguredFeatures.SAPLING_FANCY_ROTTEN_TREE));
    public static final TreeGrower MARSH = grower("marsh", WeightedList.of(),
            choices(ConfiguredFeatures.SAPLING_MARSH_TREE, 9, ConfiguredFeatures.SAPLING_FANCY_MARSH_TREE));
    public static final TreeGrower WINDSWEPT = grower("windswept", WeightedList.of(),
            choices(ConfiguredFeatures.WINDSWEPT_TREE, 4, ConfiguredFeatures.WINDSWEPT_TREE_2));
    public static final TreeGrower PINE = grower("pine", WeightedList.of(ConfiguredFeatures.MEGA_PINE_TREE),
            WeightedList.of(ConfiguredFeatures.PINE_TREE));
    public static final TreeGrower CHORUS = grower("chorus",
            choices(ConfiguredFeatures.MEGA_CHORUS_TREE, 3, ConfiguredFeatures.MEGA_CHORUS_VOID_TREE),
            WeightedList.of(ConfiguredFeatures.CHORUS_TREE));
    public static final TreeGrower CHORUS_BLOSSOM = grower("chorus_blossom",
            choices(ConfiguredFeatures.MEGA_CHORUS_BLOSSOM_TREE, 3, ConfiguredFeatures.MEGA_CHORUS_BLOSSOM_VOID_TREE),
            WeightedList.of(ConfiguredFeatures.CHORUS_BLOSSOM_TREE));

    private ModTreeGrowers() {
    }

    private static TreeGrower grower(String name, WeightedList<ResourceKey<Feature>> mega, WeightedList<ResourceKey<Feature>> normal) {
        return new TreeGrower("goety:" + name, mega, normal, WeightedList.of(), null);
    }

    private static WeightedList<ResourceKey<Feature>> choices(ResourceKey<Feature> common, int weight, ResourceKey<Feature> rare) {
        return WeightedList.<ResourceKey<Feature>>builder().add(common, weight).add(rare, 1).build();
    }
}
