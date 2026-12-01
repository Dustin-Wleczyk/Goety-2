package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.PedestalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class PedestalRenderer<T extends PedestalBlockEntity> implements BlockEntityRenderer<T, PedestalRenderer.State> {
    private final ItemModelResolver itemModels;
    private final float itemHeight;

    public PedestalRenderer(BlockEntityRendererProvider.Context context) {
        this(context, 1.1F);
    }

    protected PedestalRenderer(BlockEntityRendererProvider.Context context, float itemHeight) {
        this.itemModels = context.itemModelResolver();
        this.itemHeight = itemHeight;
    }

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float spin;
        int ritualRange;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T pedestal, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(pedestal, state, partialTick, camera, crumbling);
        var level = pedestal.getLevel();
        this.itemModels.updateForTopItem(state.item, pedestal.getItem(), ItemDisplayContext.GROUND, level, null, 0);
        state.spin = level == null ? 0.0F : 3.0F * (level.getGameTime() % 360 + partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5F, this.itemHeight, 0.5F);
            pose.rotateDegrees(Axis.YP, state.spin);
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
