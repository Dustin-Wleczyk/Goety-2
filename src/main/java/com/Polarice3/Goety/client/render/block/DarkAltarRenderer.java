package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

public class DarkAltarRenderer extends PedestalRenderer<DarkAltarBlockEntity> {
    public DarkAltarRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 0.85F);
    }

    @Override
    public void extractRenderState(DarkAltarBlockEntity altar, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        super.extractRenderState(altar, state, partialTick, camera, crumbling);
        state.ritualRange = altar.isShowArea() ? RitualRequirements.RANGE : -1;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        int range = state.ritualRange;
        if (range >= 0) {
            pose.pushPose();
            pose.translate(-0.0005D, -0.0005D, -0.0005D);
            pose.scale(0.999F, 0.999F, 0.999F);
            var bounds = Shapes.box(-range, -range, -range, range + 1, range + 1, range + 1);
            collector.submitCustomGeometry(pose, RenderTypes.lines(), (frame, output) ->
                    bounds.forAllEdges((x0, y0, z0, x1, y1, z1) -> {
                        Vec3 normal = new Vec3(x1 - x0, y1 - y0, z1 - z0).normalize();
                        vertex(output, frame, x0, y0, z0, normal);
                        vertex(output, frame, x1, y1, z1, normal);
                    }));
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer output, PoseStack.Pose pose, double x, double y, double z, Vec3 normal) {
        output.addVertex(pose, (float)x, (float)y, (float)z).setColor(64, 64, 255, 255)
                .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z).setLineWidth(2.0F);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public boolean shouldRender(DarkAltarBlockEntity altar, Vec3 camera) {
        return Vec3.atCenterOf(altar.getBlockPos()).multiply(1.0D, 0.0D, 1.0D)
                .closerThan(camera.multiply(1.0D, 0.0D, 1.0D), this.getViewDistance());
    }
}
