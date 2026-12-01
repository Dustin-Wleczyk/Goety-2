package com.Polarice3.Goety.common.world.features;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.world.features.trees.features.ChorusTreeFeature;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, Goety.MOD_ID);

    static {
        FEATURES.register("chorus_tree", () -> ChorusTreeFeature.CODEC);
        FEATURES.register("chorus_void_tree", () -> ChorusTreeFeature.VOID_CODEC);
        FEATURES.register("red_moss_vegetation", () -> SpreadVegetationFeature.RED_MOSS);
        FEATURES.register("end_vegetation", () -> SpreadVegetationFeature.END_VEGETATION);
        FEATURES.register("end_growth", () -> SpreadVegetationFeature.END_GROWTH);
        FEATURES.register("end_chorus", () -> SpreadVegetationFeature.END_CHORUS);
        FEATURES.register("single_patch", () -> SinglePatchFeature.CODEC);
    }

    private ModFeatures() {
    }
}
