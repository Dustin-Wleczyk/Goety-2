package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.CryptChestBlock;
import com.Polarice3.Goety.common.blocks.entities.CryptChestBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CryptChestRenderer extends LoftyChestRenderer<CryptChestBlockEntity> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/chest/crypt_chest.png");
    private static final Identifier LOCKED = Goety.location("textures/entity/chest/crypt_chest_locked.png");

    public CryptChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Identifier texture(CryptChestBlockEntity chest) {
        return chest.getBlockState().getValue(CryptChestBlock.LOCKED) ? LOCKED : TEXTURE;
    }
}
