package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.client.render.BlockRenderType;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Beam geometry follows the laser renderer from Lothrazar's Cyclic 1.20.1.
 */
final class BlockTargetOverlay {
    private static final Vec3 CENTER = new Vec3(0.5, 0.5, 0.5);

    private BlockTargetOverlay() {
    }

    static void submit(SubmitNodeCollector collector, PoseStack pose, BlockPos origin, List<BlockPos> previews,
                       List<BlockPos> beams, Vec3 camera, ColorUtil color) {
        Vec3 base = Vec3.atLowerCornerOf(origin);
        if (!previews.isEmpty()) {
            Map<BlockPos, ColorUtil> colours = previews.stream().distinct()
                    .collect(Collectors.toUnmodifiableMap(target -> target, target -> color));
            RenderBlockUtils.renderColourCubes(pose, collector, base, colours, 1.0F, 1.0F);
        }
        if (beams.isEmpty()) {
            return;
        }
        Vec3 relativeCamera = camera.subtract(base);
        int tint = ARGB.colorFromFloat(color.alpha(), color.red(), color.green(), color.blue());
        collector.submitCustomGeometry(pose, BlockRenderType.LASER_MAIN_BEAM, (matrix, vertices) -> {
            for (BlockPos target : beams) {
                if (!target.equals(BlockPos.ZERO) && !target.equals(origin)) {
                    Vec3 endpoint = Vec3.atCenterOf(target).subtract(base);
                    Vec3 offset = endpoint.subtract(relativeCamera).cross(CENTER.subtract(endpoint)).normalize().scale(0.065F);
                    vertex(vertices, matrix, endpoint.add(offset), tint, 1.0F);
                    vertex(vertices, matrix, CENTER.add(offset), tint, 1.0F);
                    vertex(vertices, matrix, CENTER.subtract(offset), tint, 0.0F);
                    vertex(vertices, matrix, endpoint.subtract(offset), tint, 0.0F);
                }
            }
        });
    }

    private static void vertex(VertexConsumer output, PoseStack.Pose pose, Vec3 pos, int color, float u) {
        Vector3f vector = pos.toVector3f();
        output.addVertex(pose, vector.x, vector.y, vector.z).setColor(color).setUv(u, 1.0F);
    }
}
