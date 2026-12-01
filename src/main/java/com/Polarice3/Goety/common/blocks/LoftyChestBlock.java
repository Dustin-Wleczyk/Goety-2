package com.Polarice3.Goety.common.blocks;

import net.minecraft.world.item.ItemStack;
import com.Polarice3.Goety.common.blocks.entities.LoftyChestBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.ModBlockEntities;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

public class LoftyChestBlock extends ModChestBlock {
    public LoftyChestBlock(Properties p_51490_) {
        super(p_51490_, ModBlockEntities.LOFTY_CHEST::get);
    }

    public DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combine(BlockState p_53149_, Level p_53150_, BlockPos p_53151_, boolean p_53152_) {
        return DoubleBlockCombiner.Combiner::acceptNone;
    }

    public BlockState updateShape(BlockState p_51555_, LevelReader p_51558_, ScheduledTickAccess scheduledTicks, BlockPos p_51559_,
            Direction p_51556_, BlockPos p_51560_, BlockState p_51557_, RandomSource shapeRandom) {
        if (p_51555_.getValue(WATERLOGGED)) {
            scheduledTicks.scheduleTick(p_51559_, Fluids.WATER, Fluids.WATER.getTickDelay(p_51558_));
        }

        return super.updateShape(p_51555_, p_51558_, scheduledTicks, p_51559_, p_51556_, p_51560_, p_51557_, shapeRandom);
    }

    public BlockState getStateForPlacement(BlockPlaceContext p_53128_) {
        FluidState fluidstate = p_53128_.getLevel().getFluidState(p_53128_.getClickedPos());
        return this.defaultBlockState().setValue(FACING, p_53128_.getHorizontalDirection().getOpposite()).setValue(WATERLOGGED, Boolean.valueOf(fluidstate.getType() == Fluids.WATER));
    }

    protected InteractionResult useItemOn(ItemStack heldStack, BlockState p_51531_, Level p_51532_, BlockPos p_51533_, Player p_51534_, InteractionHand p_51535_, BlockHitResult p_51536_) {
        if (p_51532_ instanceof ServerLevel serverLevel) {
            BlockEntity blockentity = serverLevel.getBlockEntity(p_51533_);
            if (blockentity instanceof LoftyChestBlockEntity blockEntity) {
                p_51534_.openMenu(blockEntity);
                p_51534_.awardStat(this.getOpenChestStat());
                PiglinAi.angerNearbyPiglins(serverLevel, p_51534_, true);
            }

            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    public BlockState mirror(BlockState p_53154_, Mirror p_53155_) {
        return p_53154_.rotate(p_53155_.getRotation(p_53154_.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p_153064_, BlockState p_153065_) {
        return new LoftyChestBlockEntity(p_153064_, p_153065_);
    }
}
