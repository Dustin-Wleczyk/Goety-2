package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.CryptSlimeServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class CryptSlimeServantRenderer extends GoetySlimeRenderer<CryptSlimeServant, SlimeModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/slime/crypt_slime_servant.png");

    public CryptSlimeServantRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addEyes();
        this.addDetails(new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addOuterLayer(new SlimeModel(context.bakeLayer(ModelLayers.SLIME_OUTER)));
    }

    @Override
    public void extractRenderState(CryptSlimeServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        state.secretTexture = entity.isInterested() ? SlimeServantRenderer.SECRET : null;
        state.texture = entity.isHostile() || !MobsConfig.CryptSlimeServantTexture.get() ? CryptSlimeRenderer.TEXTURE : TEXTURE;
    }
}
