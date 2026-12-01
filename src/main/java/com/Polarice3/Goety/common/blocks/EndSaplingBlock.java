package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.common.world.features.trees.ModTreeGrowers;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

public class EndSaplingBlock extends SaplingBlock {
    public EndSaplingBlock(TreeGrower p_55978_, Properties p_55979_) {
        super(p_55978_, p_55979_);
    }

    public TreeGrower growerAt(BlockGetter world, BlockPos pos) {
        return world.getBlockState(pos.below()).is(ModTags.Blocks.CHORUS_BLOSSOM_GROW)
                ? ModTreeGrowers.CHORUS_BLOSSOM : this.treeGrower;
    }

    @Override
    public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), Block.UPDATE_INVISIBLE);
        } else {
            this.growerAt(level, pos).growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
        }
    }

    protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
        return state.is(ModTags.Blocks.CHORUS_SAPLING_GROW);
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction facing, BlockState plant) {
        return (state.is(ModTags.Blocks.CHORUS_SAPLING_GROW)) ? TriState.TRUE : TriState.FALSE;
    }
}
