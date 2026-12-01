package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ScatterMineModel;
import com.Polarice3.Goety.common.entities.projectiles.ScatterMine;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class ScatterMineRenderer extends EntityRenderer<ScatterMine, ScatterMineRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/scatter_mine.png");
    private static final Identifier GLOW = Goety.location("textures/entity/projectiles/scatter_mine_glow.png");
    private static final Identifier GLOW_SPELL = Goety.location("textures/entity/projectiles/scatter_mine_glow_spell.png");
    private static final Identifier EXPLODE = Goety.location("textures/entity/projectiles/scatter_mine_explode.png");
    private final ScatterMineModel model;

    public ScatterMineRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ScatterMineModel(context.bakeLayer(ModModelLayer.SCATTER_MINE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ScatterMine mine, State state, float partialTick) {
        super.extractRenderState(mine, state, partialTick);
        state.heading = mine.getYRot();
        state.growing = mine.growTick > 0;
        state.scale = state.growing || mine.startShrink() ? mine.size : 1.0F;
        state.glow = mine.getGlow;
        state.spell = mine.isSpell();
        state.texture = mine.startGlow() ? TEXTURE : state.spell ? GLOW_SPELL : GLOW;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.heading);
        pose.scale(-state.scale, -state.scale, state.scale);
        pose.translate(0.0F, -1.45F, 0.0F);
        int tint = ARGB.colorFromFloat(state.glow, 1.0F, 1.0F, 1.0F);
        if (state.growing) {
            nodes.submitModel(this.model, state, pose, RenderTypes.entityTranslucentCull(state.spell ? GLOW_SPELL : EXPLODE),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, tint, null, state.outlineColor);
        } else {
            nodes.submitModel(this.model, state, pose, this.model.renderType(state.texture),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0x26FFFFFF, null, state.outlineColor);
            nodes.order(1).submitModel(this.model, state, pose, RenderTypes.entityTranslucentEmissive(state.spell ? GLOW_SPELL : GLOW),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, tint, null, state.outlineColor);
        }
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends ProjectileRotationState {
        private float heading;
        private float scale;
        private float glow;
        private boolean growing;
        private boolean spell;
    }
}
