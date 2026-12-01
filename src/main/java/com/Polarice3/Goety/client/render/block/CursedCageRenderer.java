package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CursedCageRenderer extends SpinningBlockItemsRenderer<CursedCageBlockEntity> {
    public CursedCageRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected List<ItemStack> items(CursedCageBlockEntity blockEntity) {
        return List.of(blockEntity.getItem());
    }

    @Override
    protected float itemHeight() {
        return 0.25F;
    }

    @Override
    protected float rotationSpeed(CursedCageBlockEntity blockEntity) {
        return blockEntity.getSpinning() > 0 ? 12.0F : super.rotationSpeed(blockEntity);
    }
}
