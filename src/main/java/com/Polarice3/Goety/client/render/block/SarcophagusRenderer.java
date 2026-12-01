package com.Polarice3.Goety.client.render.block;

import net.minecraft.world.phys.AABB;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.SarcophagusModel;
import com.Polarice3.Goety.common.blocks.SarcophagusBlock;
import com.Polarice3.Goety.common.blocks.entities.SarcophagusBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SarcophagusRenderer implements BlockEntityRenderer<SarcophagusBlockEntity, SarcophagusRenderer.State> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/sarcophagus/shade.png");
    public static final Identifier CUSHION = Goety.location("textures/entity/sarcophagus/cushion.png");
    private final SarcophagusModel model;

    public SarcophagusRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new SarcophagusModel(context.bakeLayer(ModModelLayer.SARCOPHAGUS));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SarcophagusBlockEntity entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        BlockState block = entity.getBlockState();
        state.texture = getTexture(block);
        state.yaw = block.getValue(SarcophagusBlock.FACING).toYRot();
        state.cushionColor = entity.getColor() == null ? -1 : 0xFF000000 | entity.getColor().getTextureDiffuseColor();
        state.opening.copyFrom(entity.openingState);
        state.closing.copyFrom(entity.closingState);
        state.closed.copyFrom(entity.closedState);
        float time = entity.getLevel() == null ? partialTick : entity.getLevel().getGameTime() + partialTick;
        state.pose = new SarcophagusModel.Pose(time, block.getValue(SarcophagusBlock.CUSHIONED), state.opening, state.closing, state.closed);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        transform(poses, state.yaw);
        collector.submitModel(this.model, state.pose, poses, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.pose.cushioned()) {
            collector.order(1).submitModel(this.model, state.pose, poses, RenderTypes.entityCutout(CUSHION),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, state.cushionColor, null, 0);
        }
        poses.popPose();
    }

    public static void transform(PoseStack poses, float yaw) {
        poses.translate(0.5D, 1.5D, 0.5D);
        poses.rotateDegrees(Axis.ZP, 180.0F);
        poses.rotateDegrees(Axis.YP, yaw);
    }

    public static Identifier getTexture(BlockState state) {
        if (state.getBlock() instanceof SarcophagusBlock block && block.getTexture() != null) {
            return block.getTexture();
        }
        return TEXTURE;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    public static class State extends BlockEntityRenderState {
        final AnimationState opening = new AnimationState();
        final AnimationState closing = new AnimationState();
        final AnimationState closed = new AnimationState();
        SarcophagusModel.Pose pose;
        Identifier texture;
        float yaw;
        int cushionColor;
    }
    @Override
    public AABB getRenderBoundingBox(SarcophagusBlockEntity entity) {
        return AABB.INFINITE;
    }
}
