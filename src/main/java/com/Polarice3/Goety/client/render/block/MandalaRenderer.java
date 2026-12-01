package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.MandalaBlock;
import com.Polarice3.Goety.common.blocks.entities.MandalaBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class MandalaRenderer implements BlockEntityRenderer<MandalaBlockEntity, MandalaRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("block/mandala");
    private static final float GAP = 0.002f;

    public MandalaRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    public static final class State extends BlockEntityRenderState {
        Direction facing;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MandalaBlockEntity tile, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, camera, crumbling);
        state.facing = tile.isAnchor() ? tile.getBlockState().getValue(MandalaBlock.FACING) : null;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Direction facing = state.facing;
        if (facing == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager()
                .getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS).getSprite(TEXTURE);
        int packedLight = state.lightCoords;
        int packedOverlay = OverlayTexture.NO_OVERLAY;
        pose.pushPose();
        switch (facing) {
            case UP -> {
                pose.translate(0, 1.0f / 16f + GAP, 0);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        1, 0, 0,
                        -3, 0, 0,
                        -3, 0, 4,
                        1, 0, 4,
                        0, 1, 0
                );
            }
            case DOWN -> {
                pose.translate(0, (1.0f - (1.0f / 16f)) + GAP, 0);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        1, 0, 0,
                        -3, 0, 0,
                        -3, 0, 4,
                        1, 0, 4,
                        0, -1, 0
                );
            }
            case NORTH -> {
                pose.translate(1.0f, 0, 1.0f - GAP);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        0, 0, 0,
                        -4, 0, 0,
                        -4, 4, 0,
                        0, 4, 0,
                        0, 0, -1
                );
            }
            case SOUTH -> {
                pose.translate(0, 0, GAP);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        0, 0, 0,
                        4, 0, 0,
                        4, 4, 0,
                        0, 4, 0,
                        0, 0, 1
                );
            }
            case EAST -> {
                pose.translate(GAP, 0, 1.0f);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        0, 0, 0,
                        0, 0, -4,
                        0, 4, -4,
                        0, 4, 0,
                        1, 0, 0
                );
            }
            case WEST -> {
                pose.translate(1.0f - GAP, 0, 0);
                submitQuad(collector, pose, sprite, packedLight, packedOverlay,
                        0, 0, 0,
                        0, 0, 4,
                        0, 4, 4,
                        0, 4, 0,
                        -1, 0, 0
                );
            }
        }

        pose.popPose();
    }

    private void submitQuad(SubmitNodeCollector collector, PoseStack pose, TextureAtlasSprite sprite, int light,
                            int overlay, float x0, float y0, float z0, float x1, float y1, float z1,
                            float x2, float y2, float z2, float x3, float y3, float z3,
                            float nx, float ny, float nz) {
        collector.submitCustomGeometry(pose, RenderTypes.cutoutMovingBlock(),
                (frame, vertices) -> drawQuad(frame, vertices, sprite, light, overlay,
                        x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz));
    }

    private void drawQuad(PoseStack.Pose pose, VertexConsumer consumer, TextureAtlasSprite sprite, int light, int overlay, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float nx, float ny, float nz) {

        Matrix4f m = pose.pose();
        Matrix3f n = pose.normal();

        float uA = sprite.getU0();
        float uB = sprite.getU1();
        float v0 = sprite.getV0(), v1 = sprite.getV1();

        vertex(consumer, m, n, x0, y0, z0, uA, v1, nx, ny, nz, light, overlay);
        vertex(consumer, m, n, x1, y1, z1, uB, v1, nx, ny, nz, light, overlay);
        vertex(consumer, m, n, x2, y2, z2, uB, v0, nx, ny, nz, light, overlay);
        vertex(consumer, m, n, x3, y3, z3, uA, v0, nx, ny, nz, light, overlay);

        vertex(consumer, m, n, x3, y3, z3, uA, v0, -nx, -ny, -nz, light, overlay);
        vertex(consumer, m, n, x2, y2, z2, uB, v0, -nx, -ny, -nz, light, overlay);
        vertex(consumer, m, n, x1, y1, z1, uB, v1, -nx, -ny, -nz, light, overlay);
        vertex(consumer, m, n, x0, y0, z0, uA, v1, -nx, -ny, -nz, light, overlay);
    }

    private void vertex(VertexConsumer consumer, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v, float nx, float ny, float nz, int light, int overlay) {
        RenderBlockUtils.setNormal(consumer.addVertex(m, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                , n, nx, ny, nz);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
