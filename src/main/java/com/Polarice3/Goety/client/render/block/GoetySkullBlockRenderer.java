package com.Polarice3.Goety.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class GoetySkullBlockRenderer<T extends BlockEntity>
        implements BlockEntityRenderer<T, GoetySkullBlockRenderer.State> {
    private final SkullModelBase model;
    private final RenderType renderType;

    protected GoetySkullBlockRenderer(SkullModelBase model, Identifier texture) {
        this.model = model;
        this.renderType = RenderTypes.entityCutoutZOffset(texture);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T block, State state, float partialTick, Vec3 camera,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, overlay);
        var blockState = block.getBlockState();
        state.wallFacing = blockState.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(null);
        state.pose.yRot = state.wallFacing == null
                ? blockState.getValue(BlockStateProperties.ROTATION_16) * 22.5F
                : (2 + state.wallFacing.get2DDataValue()) * 90.0F;
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        transform(poses, state.wallFacing, 1.0F);
        collector.submitModel(this.model, state.pose, poses, this.renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        if (state.breakProgress != null) {
            collector.submitCrumblingOverlay(this.model, state.pose, poses, this.renderType,
                    state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poses.popPose();
    }

    public static void transform(PoseStack poses, @Nullable Direction wallFacing, float size) {
        if (wallFacing == null) {
            poses.translate(0.5F, 0.0F, 0.5F);
        } else {
            poses.translate(0.5F - wallFacing.getStepX() * 0.25F, 0.25F, 0.5F - wallFacing.getStepZ() * 0.25F);
        }
        poses.scale(-size, -size, size);
    }

    public static class State extends BlockEntityRenderState {
        private final SkullModelBase.State pose = new SkullModelBase.State();
        private Direction wallFacing;
    }
}
