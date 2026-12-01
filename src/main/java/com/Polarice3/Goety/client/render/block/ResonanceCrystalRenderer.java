package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.ResonanceCrystalBlockEntity;
import com.Polarice3.Goety.utils.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;

public class ResonanceCrystalRenderer implements BlockEntityRenderer<ResonanceCrystalBlockEntity, ResonanceCrystalRenderer.State> {
    private static final ColorUtil COLOR = new ColorUtil(0x678f92);

    public ResonanceCrystalRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static final class State extends BlockEntityRenderState {
        BlockPos origin;
        List<BlockPos> targets = List.of();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ResonanceCrystalBlockEntity crystal, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(crystal, state, partialTick, camera, crumbling);
        state.origin = crystal.getBlockPos().immutable();
        state.targets = crystal.isShowBlock() && crystal.getLevel() != null
                ? crystal.getBlockPosList().stream().filter(Objects::nonNull).map(BlockPos::immutable).toList() : List.of();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        BlockTargetOverlay.submit(collector, pose, state.origin, state.targets, state.targets, camera.pos, COLOR);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
