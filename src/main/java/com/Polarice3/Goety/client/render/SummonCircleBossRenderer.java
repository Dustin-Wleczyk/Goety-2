package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SummonCircleBossModel;
import com.Polarice3.Goety.common.entities.util.SummonCircleBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SummonCircleBossRenderer extends EntityRenderer<SummonCircleBoss, SummonCircleBossRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/boss_summon.png");
    private final SummonCircleBossModel model;

    public SummonCircleBossRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SummonCircleBossModel(context.bakeLayer(ModModelLayer.SUMMON_CIRCLE_BOSS));
    }

    public static final class State extends EntityRenderState {
        int overlay;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SummonCircleBoss circle, State state, float partialTick) {
        super.extractRenderState(circle, state, partialTick);
        float swelling = circle.getSwelling(partialTick);
        float flash = (int)(swelling * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swelling, 0.5F, 1.0F);
        state.overlay = OverlayTexture.pack(OverlayTexture.u(flash), OverlayTexture.v(false));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        SummonCircleRenderer.submitCircle(this.model, state, pose, collector, TEXTURE, state.lightCoords, state.overlay);
        super.submit(state, pose, collector, camera);
    }
}
