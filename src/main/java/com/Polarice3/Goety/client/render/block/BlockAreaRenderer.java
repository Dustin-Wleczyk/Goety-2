package com.Polarice3.Goety.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

abstract class BlockAreaRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, BlockAreaRenderer.State> {
    private static final int OUTLINE_COLOR = ARGB.colorFromFloat(1.0F, 0.25F, 0.25F, 1.0F);

    public static final class State extends BlockEntityRenderState {
        VoxelShape outline;
    }

    protected abstract boolean displaysArea(T blockEntity);

    protected abstract int range(T blockEntity);

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T blockEntity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, camera, crumbling);
        state.outline = null;
        if (this.displaysArea(blockEntity)) {
            int range = this.range(blockEntity);
            state.outline = Shapes.box(-range, -range, -range, range + 1, range + 1, range + 1);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.outline != null) {
            pose.pushPose();
            pose.translate(-0.0005D, -0.0005D, -0.0005D);
            pose.scale(0.999F, 0.999F, 0.999F);
            collector.submitShapeOutline(pose, state.outline, RenderTypes.lines(), OUTLINE_COLOR, 1.0F, false);
            pose.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public boolean shouldRender(T blockEntity, Vec3 camera) {
        return Vec3.atCenterOf(blockEntity.getBlockPos()).multiply(1.0D, 0.0D, 1.0D)
                .closerThan(camera.multiply(1.0D, 0.0D, 1.0D), this.getViewDistance());
    }
}
