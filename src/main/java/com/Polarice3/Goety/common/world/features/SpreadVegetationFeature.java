package com.Polarice3.Goety.common.world.features;

import com.Polarice3.Goety.init.ModTags;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

final class SpreadVegetationFeature implements Feature {
    static final MapCodec<SpreadVegetationFeature> RED_MOSS = codec(ModTags.Blocks.RED_MOSS_PLANTABLES, true);
    static final MapCodec<SpreadVegetationFeature> END_VEGETATION = codec(ModTags.Blocks.END_PLANTABLES, false);
    static final MapCodec<SpreadVegetationFeature> END_GROWTH = codec(ModTags.Blocks.END_GROWTH_BLOCKS, false);
    static final MapCodec<SpreadVegetationFeature> END_CHORUS = codec(ModTags.Blocks.CHORUS_GROW, false);

    private final TagKey<Block> substrate;
    private final boolean requireSubstrateAtEachPlant;
    private final Holder<BlockStateProvider> stateProvider;
    private final int spreadWidth;
    private final int spreadHeight;
    private final MapCodec<SpreadVegetationFeature> codec;

    private SpreadVegetationFeature(TagKey<Block> substrate, boolean requireSubstrateAtEachPlant,
                                    Holder<BlockStateProvider> stateProvider, int spreadWidth, int spreadHeight) {
        this.substrate = substrate;
        this.requireSubstrateAtEachPlant = requireSubstrateAtEachPlant;
        this.stateProvider = stateProvider;
        this.spreadWidth = spreadWidth;
        this.spreadHeight = spreadHeight;
        if (requireSubstrateAtEachPlant) {
            this.codec = RED_MOSS;
        } else if (substrate.equals(ModTags.Blocks.END_GROWTH_BLOCKS)) {
            this.codec = END_GROWTH;
        } else if (substrate.equals(ModTags.Blocks.CHORUS_GROW)) {
            this.codec = END_CHORUS;
        } else {
            this.codec = END_VEGETATION;
        }
    }

    private static MapCodec<SpreadVegetationFeature> codec(TagKey<Block> substrate, boolean requireSubstrateAtEachPlant) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(feature -> feature.stateProvider),
                ExtraCodecs.POSITIVE_INT.fieldOf("spread_width").forGetter(feature -> feature.spreadWidth),
                ExtraCodecs.POSITIVE_INT.fieldOf("spread_height").forGetter(feature -> feature.spreadHeight)
        ).apply(instance, (provider, width, height) -> new SpreadVegetationFeature(
                substrate, requireSubstrateAtEachPlant, provider, width, height)));
    }

    @Override
    public MapCodec<SpreadVegetationFeature> codec() {
        return this.codec;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        if (!level.getBlockState(origin.below()).is(this.substrate)
                || origin.getY() < level.getMinY() + 1 || origin.getY() >= level.getMaxY()) {
            return false;
        }
        boolean placed = false;
        for (int i = 0; i < this.spreadWidth * this.spreadWidth; ++i) {
            BlockPos pos = origin.offset(random.nextInt(this.spreadWidth) - random.nextInt(this.spreadWidth),
                    random.nextInt(this.spreadHeight) - random.nextInt(this.spreadHeight),
                    random.nextInt(this.spreadWidth) - random.nextInt(this.spreadWidth));
            BlockState state = this.stateProvider.value().getState(level, random, pos);
            if (!state.isAir() && level.isEmptyBlock(pos) && pos.getY() > level.getMinY()
                    && state.canSurvive(level, pos)
                    && (!this.requireSubstrateAtEachPlant || level.getBlockState(pos.below()).is(this.substrate))) {
                level.setBlock(pos, state, this.requireSubstrateAtEachPlant ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS);
                placed = true;
            }
        }
        return placed;
    }
}
