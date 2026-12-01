package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.IceChunkModel;
import com.Polarice3.Goety.client.render.model.IceChunkModel.State;
import com.Polarice3.Goety.common.entities.projectiles.IceChunk;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class IceChunkRenderer extends EntityRenderer<IceChunk, State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/ice_chunk.png");
    private static final RenderType SPAWN = RenderTypes.eyes(Goety.location("textures/entity/projectiles/ice_chunk_spawn.png"));
    private final IceChunkModel model;

    public IceChunkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new IceChunkModel(context.bakeLayer(ModModelLayer.ICE_CHUNK));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(IceChunk entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        state.starting = entity.isStarting();
        state.scale = state.starting ? entity.hovering / 10.0F : 2.0F;
    }

    @Override
    protected int getBlockLightLevel(IceChunk entity, BlockPos pos) {
        return entity.isStarting() ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-state.scale, -state.scale, state.scale);
        pose.translate(0.0F, -1.45F, 0.0F);
        nodes.submitModel(this.model, state, pose, state.starting ? SPAWN : this.model.renderType(TEXTURE),
                state.starting ? LightCoordsUtil.FULL_SKY : state.lightCoords, OverlayTexture.NO_OVERLAY,
                0x26FFFFFF, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }
}
