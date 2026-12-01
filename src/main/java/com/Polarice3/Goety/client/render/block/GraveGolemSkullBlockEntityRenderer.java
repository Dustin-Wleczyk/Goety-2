package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GraveGolemSkullModel;
import com.Polarice3.Goety.common.blocks.entities.GraveGolemSkullBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GraveGolemSkullBlockEntityRenderer extends GoetySkullBlockRenderer<GraveGolemSkullBlockEntity> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_golem/grave_golem_skull.png");

    public GraveGolemSkullBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new GraveGolemSkullModel(context.entityModelSet().bakeLayer(ModBlockLayer.GRAVE_GOLEM_SKULL)), TEXTURE);
    }
}
