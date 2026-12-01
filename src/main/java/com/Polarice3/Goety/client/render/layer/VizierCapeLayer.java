package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.model.VizierModel;
import com.Polarice3.Goety.client.render.model.VizierModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class VizierCapeLayer extends RenderLayer<State, VizierModel> {
    private final Model<State> cape;

    public VizierCapeLayer(RenderLayerParent<State, VizierModel> parent, ModelPart cape) {
        super(parent);
        this.cape = new Model<>(cape, RenderTypes::entityCutout) {
            @Override
            public void setupAnim(State state) {
                super.setupAnim(state);
                this.root.yRot = state.deathTime > 0 ? state.ageInTicks * 2.0F : 0.0F;
            }
        };
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
        if (state.showCape) {
            pose.pushPose();
            pose.translate(0.0D, 0.0D, 0.425D);
            pose.rotateDegrees(Axis.XP, 6.0F + state.capeLean / 2.0F + state.capeFlap);
            pose.rotateDegrees(Axis.ZP, state.capeSide / 2.0F);
            pose.rotateDegrees(Axis.YP, 180.0F - state.capeSide / 2.0F);
            collector.submitModel(this.cape, state, pose, this.cape.renderType(state.texture), light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
