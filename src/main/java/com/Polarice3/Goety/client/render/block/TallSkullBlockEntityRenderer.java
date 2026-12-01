package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TallSkullModel;
import com.Polarice3.Goety.common.blocks.entities.TallSkullBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class TallSkullBlockEntityRenderer extends GoetySkullBlockRenderer<TallSkullBlockEntity> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/skeleton_villager_servant.png");

    public TallSkullBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new TallSkullModel(context.entityModelSet().bakeLayer(ModBlockLayer.TALL_SKULL)), TEXTURE);
    }
}
