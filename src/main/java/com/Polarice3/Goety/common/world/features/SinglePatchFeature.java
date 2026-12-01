package com.Polarice3.Goety.common.world.features;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public record SinglePatchFeature(int tries, int xzSpread, int ySpread, Holder<PlacedFeature> feature) implements Feature {
    public static final MapCodec<SinglePatchFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("tries", 128).forGetter(SinglePatchFeature::tries),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xz_spread", 7).forGetter(SinglePatchFeature::xzSpread),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("y_spread", 3).forGetter(SinglePatchFeature::ySpread),
            PlacedFeature.CODEC.fieldOf("feature").forGetter(SinglePatchFeature::feature)
    ).apply(instance, SinglePatchFeature::new));

    @Override
    public MapCodec<SinglePatchFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
        int horizontal = this.xzSpread + 1;
        int vertical = this.ySpread + 1;
        for (int i = 0; i < this.tries; ++i) {
            candidate.setWithOffset(origin, random.nextInt(horizontal) - random.nextInt(horizontal),
                    random.nextInt(vertical) - random.nextInt(vertical), random.nextInt(horizontal) - random.nextInt(horizontal));
            if (this.feature.value().place(level, generator, random, candidate)) {
                return true;
            }
        }
        return false;
    }
}
