package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.GrimInfuserBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class GrimInfuserRenderer extends SpinningBlockItemsRenderer<GrimInfuserBlockEntity> {
    public GrimInfuserRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected List<ItemStack> items(GrimInfuserBlockEntity blockEntity) {
        return blockEntity.getItems();
    }
}
