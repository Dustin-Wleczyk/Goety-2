package com.Polarice3.Goety.common.blocks;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import com.Polarice3.Goety.api.blocks.IEnchanteableBlock;
import com.Polarice3.Goety.api.blocks.IEnchantedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public abstract class EnchanteableBlock extends BaseEntityBlock implements IEnchanteableBlock {

    protected EnchanteableBlock(Properties p_49224_) {
        super(p_49224_);
    }

    public void playerDestroy(ServerLevel pLevel, ServerPlayer pPlayer, BlockPos pPos, BlockState pState, @Nullable BlockEntity pTe, ItemStack pStack) {
        ItemStack itemStack = new ItemStack(this);
        if (pTe instanceof IEnchantedBlock) {
            this.setEnchantments(itemStack, pTe);
        }
        popResource(pLevel, pPos, itemStack);
        super.playerDestroy(pLevel, pPlayer, pPos, pState, pTe, pStack);
    }

    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
        BlockEntity tileentity = pLevel.getBlockEntity(pPos);
        if (pPlacer instanceof Player){
            if (tileentity instanceof IEnchantedBlock blockEntity){
                blockEntity.captureEnchantments(pStack);
                tileentity.setChanged();
            }
        }
    }
}
