package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.model.RedstoneGolemModel;
import com.Polarice3.Goety.client.render.model.RedstoneGolemModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class RGEmissiveLayer extends RenderLayer<State, RedstoneGolemModel> {
    private final RedstoneGolemModel glowModel;
    private final RenderType glow;

    public RGEmissiveLayer(RenderLayerParent<State, RedstoneGolemModel> parent, RedstoneGolemModel glowModel, Identifier texture) {
        super(parent);
        this.glowModel = glowModel;
        this.glow = RenderTypes.entityTranslucentEmissive(texture);
        glowModel.root().getAllParts().forEach(part -> part.skipDraw = true);
        glowModel.getGlowParts().forEach(part -> part.skipDraw = false);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
        if (!state.isInvisible && state.glow > 0.0F) {
            nodes.order(4).submitModel(this.glowModel, state, pose, this.glow, light,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.white(state.glow), null, state.outlineColor);
        }
    }
}
