package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.SoulAbsorberBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SoulAbsorberRenderer extends SpinningBlockItemsRenderer<SoulAbsorberBlockEntity> {
    public SoulAbsorberRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected List<ItemStack> items(SoulAbsorberBlockEntity blockEntity) {
        return List.of(blockEntity.getItem(0));
    }
}
