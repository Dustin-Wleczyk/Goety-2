package com.Polarice3.Goety.common.effects.brew.block;

import com.Polarice3.Goety.common.effects.brew.BrewEffect;
import com.Polarice3.Goety.config.BrewConfig;
import com.Polarice3.Goety.utils.BlockFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MossifyBlockEffect extends BrewEffect {
    private static final ResourceKey<Feature> MOSS_PATCH_BONEMEAL =
            ResourceKey.create(Registries.FEATURE, Identifier.withDefaultNamespace("moss_patch_bonemeal"));

    public MossifyBlockEffect() {
        super("mossify", BrewConfig.MossifyCost.get(), MobEffectCategory.NEUTRAL, 0x647233);
    }

    @Override
    public void applyBlockEffect(Level pLevel, BlockPos pPos, LivingEntity pSource, int pAmplifier, int pAreaOfEffect) {
        if (pLevel instanceof ServerLevel serverLevel) {
            for (BlockPos blockPos : this.getCubePos(pPos, pAreaOfEffect + 1)){
                BlockState blockState = serverLevel.getBlockState(blockPos);
                if (blockState.is(BlockTags.MOSS_REPLACEABLE) || blockState.is(Blocks.MOSS_BLOCK)) {
                    if (serverLevel.getBlockState(blockPos.above()).isAir()) {
                        serverLevel.registryAccess().get(MOSS_PATCH_BONEMEAL).ifPresent((p_255669_) -> {
                            p_255669_.value().place(serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), blockPos.above());
                        });
                    }
                } else if (blockState.is(Blocks.COBBLESTONE)){
                    serverLevel.setBlockAndUpdate(blockPos, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                } else if (blockState.is(Blocks.COBBLESTONE_SLAB)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), blockState);
                } else if (blockState.is(Blocks.COBBLESTONE_STAIRS)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_COBBLESTONE_STAIRS.defaultBlockState(), blockState);
                } else if (blockState.is(Blocks.COBBLESTONE_WALL)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(), blockState);
                } else if (blockState.is(Blocks.STONE_BRICKS)){
                    serverLevel.setBlockAndUpdate(blockPos, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                } else if (blockState.is(Blocks.STONE_BRICK_SLAB)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), blockState);
                } else if (blockState.is(Blocks.STONE_BRICK_STAIRS)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_STONE_BRICK_STAIRS.defaultBlockState(), blockState);
                } else if (blockState.is(Blocks.STONE_BRICK_WALL)){
                    BlockFinder.copyValues(serverLevel, blockPos, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState(), blockState);
                }
            }
        }
    }
}
