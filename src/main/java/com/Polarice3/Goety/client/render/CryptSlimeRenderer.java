package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.hostile.CryptSlime;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class CryptSlimeRenderer extends GoetySlimeRenderer<CryptSlime, SlimeModel> {
    static final Identifier TEXTURE = Goety.location("textures/entity/crypt_slime.png");

    public CryptSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addEyes();
        this.addOuterLayer(new SlimeModel(context.bakeLayer(ModelLayers.SLIME_OUTER)));
    }

    @Override
    public void extractRenderState(CryptSlime entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        state.texture = TEXTURE;
    }
}
