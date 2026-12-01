package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.CursedInfuserBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CursedInfuserRenderer extends SpinningBlockItemsRenderer<CursedInfuserBlockEntity> {
    public CursedInfuserRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected List<ItemStack> items(CursedInfuserBlockEntity blockEntity) {
        return blockEntity.getItems();
    }
}
