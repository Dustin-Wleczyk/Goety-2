package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.InfernoModel;
import com.Polarice3.Goety.client.render.model.InfernoModel.State;
import com.Polarice3.Goety.common.entities.hostile.servants.Inferno;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class InfernoRenderer extends MobRenderer<Inferno, State, InfernoModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/blaze/inferno.png");
    private static final Identifier GRAND = Goety.location("textures/entity/servants/blaze/inferno_grand.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/blaze/inferno_eyes.png"));

    public InfernoRenderer(EntityRendererProvider.Context context) {
        super(context, new InfernoModel(context.bakeLayer(ModModelLayer.INFERNO)), 0.5F);
        this.addLayer(new RenderLayer<State, InfernoModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    protected int getBlockLightLevel(Inferno entity, BlockPos pos) {
        return 15;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.upgraded ? GRAND : TEXTURE;
    }

    @Override
    public void extractRenderState(Inferno entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.charged = entity.isCharged();
        state.upgraded = entity.isUpgraded();
    }
}
