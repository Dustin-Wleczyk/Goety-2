package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RedstoneGolemSkullModel;
import com.Polarice3.Goety.common.blocks.entities.RedstoneGolemSkullBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RedstoneGolemSkullBlockEntityRenderer extends GoetySkullBlockRenderer<RedstoneGolemSkullBlockEntity> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/servants/redstone_golem/redstone_golem_skull.png");

    public RedstoneGolemSkullBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new RedstoneGolemSkullModel(context.entityModelSet().bakeLayer(ModBlockLayer.REDSTONE_GOLEM_SKULL)), TEXTURE);
    }
}
