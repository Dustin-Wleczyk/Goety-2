package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.model.CroneModel;
import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class CroneItemLayer extends RenderLayer<State, CultistModel> {
    public CroneItemLayer(RenderLayerParent<State, CultistModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
        if (state.crossedItem.isEmpty()) {
            return;
        }
        pose.pushPose();
        if (state.holdingPotion && getParentModel() instanceof CroneModel crone) {
            crone.getHead().translateAndRotate(pose);
            crone.getNose().translateAndRotate(pose);
            pose.translate(0.0625D, 0.25D, 0.0D);
            pose.rotateDegrees(Axis.ZP, 180.0F);
            pose.rotateDegrees(Axis.XP, 140.0F);
            pose.rotateDegrees(Axis.ZP, 10.0F);
            pose.translate(0.0D, -0.4F, 0.4F);
        }
        getParentModel().arms.translateAndRotate(pose);
        pose.rotate(Axis.XP, 0.75F);
        pose.scale(1.07F, 1.07F, 1.07F);
        pose.translate(0.0F, 0.13F, -0.34F);
        pose.rotate(Axis.XP, (float) Math.PI);
        state.crossedItem.submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }
}
