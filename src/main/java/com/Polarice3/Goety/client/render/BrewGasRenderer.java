package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BlockModel;
import com.Polarice3.Goety.common.entities.util.BrewGas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class BrewGasRenderer extends EntityRenderer<BrewGas, BrewGasRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/brew_gas.png");
    private final BlockModel model;

    public BrewGasRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BlockModel(context.bakeLayer(ModModelLayer.BLOCK));
    }

    public static final class State extends EntityRenderState {
        private float yaw;
        private int color;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BrewGas gas, State state, float partialTick) {
        super.extractRenderState(gas, state, partialTick);
        state.yaw = gas.getYRot();
        state.color = ARGB.color(127, gas.getColor());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0D, -1.5D, 0.0D);
        collector.submitModel(this.model, state, pose, RenderTypes.entityTranslucent(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, state.color);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
