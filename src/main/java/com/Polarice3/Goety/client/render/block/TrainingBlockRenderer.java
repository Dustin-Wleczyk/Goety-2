package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.TrainingBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class TrainingBlockRenderer<T extends TrainingBlockEntity> extends BlockAreaRenderer<T> {
    public TrainingBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected boolean displaysArea(T blockEntity) {
        return blockEntity.isShowArea();
    }

    @Override
    protected int range(T blockEntity) {
        return TrainingBlockEntity.RANGE;
    }
}
