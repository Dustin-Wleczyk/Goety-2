package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.EntityEffectsRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import java.util.List;

/**
 * Based on @TeamTwilight's <a href="https://github.com/TeamTwilight/twilightforest/blob/1.19.x/src/main/java/twilightforest/client/renderer/entity/ShieldLayer.java">shield layer</a>.
 */
public class MagicShieldLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    public static final StandaloneModelKey<BlockStateModelPart> SHIELD = new StandaloneModelKey<>(() -> "goety:magic_shield");

    public MagicShieldLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
        EntityEffectsRenderState effects = state.getRenderData(EntityEffectsRenderState.KEY);
        if (effects == null || effects.shields() <= 0) {
            return;
        }
        BlockStateModelPart model = Minecraft.getInstance().getModelManager().getStandaloneModel(SHIELD);
        if (model == null) {
            return;
        }
        int count = effects.shields();
        float angle = state.ageInTicks * Mth.RAD_TO_DEG / 10.0F;
        List<BlockStateModelPart> parts = List.of(model);
        for (int shield = 0; shield < count; shield++) {
            poses.pushPose();
            poses.translate(-0.5D, 1.0D, -0.5D);
            poses.scale(1.0F, -1.0F, 1.0F);
            poses.translate(0.5D, 0.5D, 0.5D);
            poses.rotateDegrees(Axis.YP, angle + shield * (360.0F / count));
            poses.rotateDegrees(Axis.XP, 15.0F);
            poses.translate(-0.5D, -0.5D, -1.5D);
            collector.submitBlockModel(poses, RenderTypes.translucentMovingBlock(), parts,
                    new int[0], LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            poses.popPose();
        }
    }
}
