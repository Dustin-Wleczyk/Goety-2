package com.Polarice3.Goety.common.blocks;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class VoidSpreadBlock extends MultifaceBlock {
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private final MultifaceSpreader spreader = new MultifaceSpreader(this);

    public VoidSpreadBlock() {
        super(ModBlocks.properties()
                .replaceable()
                .noCollision()
                .strength(0.2F)
                .emissiveRendering(state -> true)
                .pushReaction(PushReaction.POPPED)
                .mapColor(MapColor.COLOR_PURPLE)
                .sound(SoundType.HONEY_BLOCK));
        this.registerDefaultState(this.defaultBlockState().setValue(WATERLOGGED, Boolean.valueOf(false)));
    }

    public BlockState updateShape(BlockState p_153302_, LevelReader p_153305_, ScheduledTickAccess scheduledTicks, BlockPos p_153306_,
            Direction p_153303_, BlockPos p_153307_, BlockState p_153304_, RandomSource shapeRandom) {
        if (p_153302_.getValue(WATERLOGGED)) {
            scheduledTicks.scheduleTick(p_153306_, Fluids.WATER, Fluids.WATER.getTickDelay(p_153305_));
        }

        return super.updateShape(p_153302_, p_153305_, scheduledTicks, p_153306_, p_153303_, p_153307_, p_153304_, shapeRandom);
    }

    public boolean canBeReplaced(BlockState p_153299_, BlockPlaceContext p_153300_) {
        return !p_153300_.getItemInHand().is(itemHolder -> itemHolder.value() instanceof BlockItem blockItem && blockItem.getBlock() == this) || super.canBeReplaced(p_153299_, p_153300_);
    }

    public FluidState getFluidState(BlockState p_153311_) {
        return p_153311_.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(p_153311_);
    }

    public boolean propagatesSkylightDown(BlockState p_181225_, BlockGetter p_181226_, BlockPos p_181227_) {
        return p_181225_.getFluidState().isEmpty();
    }

    public MultifaceSpreader getSpreader() {
        return this.spreader;
    }
}
