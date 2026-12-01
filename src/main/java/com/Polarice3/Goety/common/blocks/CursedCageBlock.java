package com.Polarice3.Goety.common.blocks;

import net.minecraft.server.level.ServerLevel;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.utils.TotemFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

import javax.annotation.Nullable;

public class CursedCageBlock extends BaseEntityBlock implements IBlockExtension {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public CursedCageBlock() {
        super(ModBlocks.properties()
                .mapColor(MapColor.METAL)
                .strength(5.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .dynamicShape()
        );
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, Boolean.FALSE));
    }

    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
        if (pLevel.getBlockEntity(pPos) instanceof CursedCageBlockEntity blockEntity && !blockEntity.getItem().isEmpty()) {
            pLevel.setBlock(pPos, pState.setValue(POWERED, true), 2);
        }
    }

    protected InteractionResult useItemOn(ItemStack heldStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pHand == InteractionHand.MAIN_HAND && pPlayer.getMainHandItem().isEmpty()) {
            if (!pState.getValue(POWERED)) {
                if (!TotemFinder.FindTotem(pPlayer).isEmpty() && pState.getBlock() instanceof CursedCageBlock cageBlock) {
                    ItemStack itemStack = TotemFinder.FindTotem(pPlayer);
                    if (!pLevel.isClientSide()) {
                        cageBlock.setItem(pLevel, pPos, pState, itemStack);
                        pLevel.levelEvent(null, 1010, pPos, Item.getId(itemStack.getItem()));
                    }

                    return (pLevel.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                }
            } else {
                this.dropItem(pLevel, pPos, pPlayer);
                pLevel.setBlock(pPos, pState.setValue(POWERED, Boolean.FALSE), 2);
                return (pLevel.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            }
        }
        return InteractionResult.PASS;
    }

    public void setItem(Level pLevel, BlockPos pPos, BlockState pState, ItemStack pStack) {
        BlockEntity tileentity = pLevel.getBlockEntity(pPos);
        if (tileentity instanceof CursedCageBlockEntity cageBlock) {
            cageBlock.setItem(pStack.split(1));
            pLevel.playSound(null, pPos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
            pLevel.setBlock(pPos, pState.setValue(POWERED, Boolean.TRUE), 2);
        }
    }

    public void dropItem(Level pLevel, BlockPos pPos, @Nullable Player player) {
        if (pLevel instanceof ServerLevel && pLevel.getBlockEntity(pPos) instanceof CursedCageBlockEntity cageTileEntity) {
            dropItem(pLevel, pPos, cageTileEntity, player);
        }
    }

    public static void dropItem(Level pLevel, BlockPos pPos, CursedCageBlockEntity cageTileEntity, @Nullable Player player) {
        ItemStack itemstack = cageTileEntity.getItem();
        if (!itemstack.isEmpty()) {
            ItemStack itemstack1 = itemstack.copy();
            pLevel.levelEvent(1010, pPos, 0);
            cageTileEntity.clearContent();
            boolean flag = false;
            if (player != null) {
                if (player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, itemstack1);
                    pLevel.playSound(null, pPos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                } else if (!player.addItem(itemstack1)){
                    flag = true;
                }
            } else {
                flag = true;
            }
            if (flag) {
                float f = 0.7F;
                double d0 = (double)(pLevel.getRandom().nextFloat() * f) + (double)0.15F;
                double d1 = (double)(pLevel.getRandom().nextFloat() * f) + (double)0.060000002F + 0.6D;
                double d2 = (double)(pLevel.getRandom().nextFloat() * f) + (double)0.15F;
                ItemEntity itementity = new ItemEntity(pLevel, (double)pPos.getX() + d0, (double)pPos.getY() + d1, (double)pPos.getZ() + d2, itemstack1);
                itementity.setDefaultPickUpDelay();
                if (pLevel.addFreshEntity(itementity)){
                    pLevel.playSound(null, pPos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }
    }


    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(POWERED);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos p_153215_, BlockState p_153216_) {
        return new CursedCageBlockEntity(p_153215_, p_153216_);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level p_152755_, BlockState p_152756_, BlockEntityType<T> p_152757_) {
        return (world, pos, state, blockEntity) -> {
            if (blockEntity instanceof CursedCageBlockEntity blockEntity1)
                blockEntity1.tick();
        };
    }
}
