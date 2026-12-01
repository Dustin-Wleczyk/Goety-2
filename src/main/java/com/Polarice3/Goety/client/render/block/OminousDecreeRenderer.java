package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.OminousDecreeBlockEntity;
import com.Polarice3.Goety.utils.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class OminousDecreeRenderer implements BlockEntityRenderer<OminousDecreeBlockEntity, OminousDecreeRenderer.State> {
    private static final ColorUtil COLOR = new ColorUtil(ChatFormatting.YELLOW);
    private static final int AREA_COLOR = ARGB.colorFromFloat(1.0F, 0.25F, 0.25F, 1.0F);

    public OminousDecreeRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static final class State extends BlockEntityRenderState {
        BlockPos origin;
        List<BlockPos> targets = List.of();
        VoxelShape area;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(OminousDecreeBlockEntity decree, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(decree, state, partialTick, camera, crumbling);
        state.origin = decree.getBlockPos().immutable();
        state.targets = List.of();
        state.area = null;
        GlobalPos target = decree.getDecreePos();
        var level = decree.getLevel();
        if (target != null && level != null && decree.isShowBlock()) {
            if (target.dimension().equals(level.dimension())) {
                state.targets = List.of(target.pos().immutable());
            }
            double range = decree.getRange();
            state.area = Shapes.box(-range, -range, -range, range + 1, range + 1, range + 1);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        BlockTargetOverlay.submit(collector, pose, state.origin, state.targets, state.targets, camera.pos, COLOR);
        if (state.area != null) {
            pose.pushPose();
            pose.translate(-0.0005D, -0.0005D, -0.0005D);
            pose.scale(0.999F, 0.999F, 0.999F);
            collector.submitShapeOutline(pose, state.area, RenderTypes.lines(), AREA_COLOR, 1.0F, false);
            pose.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
