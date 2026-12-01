package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GraveMonstrosityHeadModel;
import com.Polarice3.Goety.common.blocks.entities.GraveMonstrosityHeadBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GraveMonstrosityHeadBlockEntityRenderer extends GoetySkullBlockRenderer<GraveMonstrosityHeadBlockEntity> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_monstrosity/grave_monstrosity.png");

    public GraveMonstrosityHeadBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new GraveMonstrosityHeadModel(context.entityModelSet().bakeLayer(ModBlockLayer.GRAVE_MONSTROSITY_HEAD)), TEXTURE);
    }
}
