package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SummonCircleModel;
import com.Polarice3.Goety.common.entities.ally.undead.GraveGolem;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.util.SummonCircle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class SummonCircleRenderer extends EntityRenderer<SummonCircle, SummonCircleRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/summon_circle.png");
    private static final Identifier TEXTURE_SPIRIT = Goety.location("textures/entity/summon_circle_spirit.png");
    private static final Identifier TEXTURE_APOSTLE = Goety.location("textures/entity/cultist/apostle_summon_circle.png");
    private static final int COLOR = ARGB.colorFromFloat(0.15F, 1.0F, 1.0F, 1.0F);
    private final SummonCircleModel model;

    public SummonCircleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SummonCircleModel(context.bakeLayer(ModModelLayer.SUMMON_CIRCLE));
    }

    public static final class State extends EntityRenderState {
        Identifier texture;
        float rotation;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SummonCircle circle, State state, float partialTick) {
        super.extractRenderState(circle, state, partialTick);
        state.rotation = circle.noSpin ? 0.0F : state.ageInTicks / 20.0F;
        var owner = circle.getTrueOwner();
        state.texture = owner instanceof Apostle ? TEXTURE_APOSTLE : owner instanceof GraveGolem ? TEXTURE_SPIRIT : TEXTURE;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submitCircle(this.model, state.rotation, pose, collector, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY);
        super.submit(state, pose, collector, camera);
    }

    static <S> void submitCircle(Model<S> model, S state, PoseStack pose, SubmitNodeCollector collector, Identifier texture, int light, int overlay) {
        pose.pushPose();
        pose.scale(1.5F, 1.5F, 1.5F);
        pose.translate(0.0D, 1.6D, 0.0D);
        pose.rotateDegrees(Axis.ZP, 180.0F);
        collector.submitModel(model, state, pose, model.renderType(texture), light, overlay, COLOR);
        pose.popPose();
    }
}
