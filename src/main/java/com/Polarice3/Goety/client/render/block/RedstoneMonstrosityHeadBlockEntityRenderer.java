package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RedstoneMonstrosityHeadModel;
import com.Polarice3.Goety.common.blocks.entities.RedstoneMonstrosityHeadBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RedstoneMonstrosityHeadBlockEntityRenderer extends GoetySkullBlockRenderer<RedstoneMonstrosityHeadBlockEntity> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/servants/redstone_monstrosity/redstone_monstrosity.png");

    public RedstoneMonstrosityHeadBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new RedstoneMonstrosityHeadModel(context.entityModelSet().bakeLayer(ModBlockLayer.REDSTONE_MONSTROSITY_HEAD)), TEXTURE);
    }
}
