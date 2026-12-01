package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TropicalSlimeModel;
import com.Polarice3.Goety.common.entities.ally.TropicalSlimeServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class TropicalSlimeServantRenderer extends GoetySlimeRenderer<TropicalSlimeServant, TropicalSlimeModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/slime/tropical_slime_servant.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/slime/tropical_slime.png");
    private static final Identifier SECRET = Goety.location("textures/entity/servants/slime/tropical_slime_servant_secret.png");

    public TropicalSlimeServantRenderer(EntityRendererProvider.Context context) {
        super(context, new TropicalSlimeModel(context.bakeLayer(ModModelLayer.TROPICAL_SLIME_INNER)));
        this.addDetails(new TropicalSlimeModel(context.bakeLayer(ModModelLayer.TROPICAL_SLIME_INNER)));
        this.addOuterLayer(new TropicalSlimeModel(context.bakeLayer(ModModelLayer.TROPICAL_SLIME_OUTER)));
    }

    @Override
    public void extractRenderState(TropicalSlimeServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        state.secretTexture = entity.isInterested() ? SECRET : null;
        state.fishTexture = entity.getResourceLocation();
        state.texture = entity.isHostile() || !MobsConfig.SlimeServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}
