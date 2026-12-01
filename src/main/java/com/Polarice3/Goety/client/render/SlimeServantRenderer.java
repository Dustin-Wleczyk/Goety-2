package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.SlimeServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SlimeServantRenderer extends GoetySlimeRenderer<SlimeServant, SlimeModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/slime/slime_servant.png");
    static final Identifier SECRET = Goety.location("textures/entity/servants/slime/slime_servant_secret.png");

    public SlimeServantRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addDetails(new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addOuterLayer(new SlimeModel(context.bakeLayer(ModelLayers.SLIME_OUTER)));
    }

    @Override
    public void extractRenderState(SlimeServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.size = entity.getSize();
        state.squish = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        state.secretTexture = entity.isInterested() ? SECRET : null;
        state.texture = entity.isHostile() || !MobsConfig.SlimeServantTexture.get() ? SlimeRenderer.SLIME_LOCATION : TEXTURE;
    }
}
