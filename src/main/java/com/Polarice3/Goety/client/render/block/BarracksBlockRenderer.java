package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.BarracksBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class BarracksBlockRenderer<T extends BarracksBlockEntity> extends BlockAreaRenderer<T> {
    public BarracksBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected boolean displaysArea(T blockEntity) {
        return blockEntity.isShowArea();
    }

    @Override
    protected int range(T blockEntity) {
        return blockEntity.getRange();
    }
}
