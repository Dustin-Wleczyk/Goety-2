package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import com.Polarice3.Goety.client.render.model.RedstoneCubeModel;
import com.Polarice3.Goety.client.render.model.RedstoneCubeModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.GraveCube;

public class GraveCubeRenderer extends MobRenderer<GraveCube, State, RedstoneCubeModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_monstrosity/grave_cube.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/grave_monstrosity/grave_cube_eyes.png"));
    public GraveCubeRenderer(EntityRendererProvider.Context context) {
        super(context, new RedstoneCubeModel(context.bakeLayer(ModModelLayer.REDSTONE_CUBE)), 0.5F);
        this.addLayer(new RenderLayer<State, RedstoneCubeModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(GraveCube entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.moving = entity.canAnimateMove();
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
    }
}
