package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ApparitionDoorBlock;
import com.Polarice3.Goety.common.blocks.CryptChestBlock;
import com.Polarice3.Goety.common.blocks.SealerBlock;
import com.Polarice3.Goety.common.blocks.entities.SealerBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.SealerHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import java.util.List;

//Backported from Goety 3, made by Vivideru: https://github.com/Vivideru/Goety-3/blob/main/src/main/java/com/Vivideru/Goety/common/blocks/SealerBlock.java
public class SealerRenderer implements BlockEntityRenderer<SealerBlockEntity, SealerRenderer.State> {
    private static final Identifier SEAL = Goety.location("textures/block/sealer_seal.png");
    private static final float INFLATE = 0.005F;
    private static final float PULSE_PERIOD = 50.0F;

    private final ItemModelResolver itemModels;

    public SealerRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModels = context.itemModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState waystone = new ItemStackRenderState();
        final List<Seal> seals = new ArrayList<>();
        float rotation;
        int opacity;
    }

    private record Seal(BlockPos offset, AABB bounds) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SealerBlockEntity sealer, State state, float partialTicks, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(sealer, state, partialTicks, camera, crumbling);
        state.waystone.clear();
        state.seals.clear();
        Level level = sealer.getLevel();
        if (level == null) {
            return;
        }
        ItemStack waystone = sealer.getWaystone();
        if (!waystone.isEmpty()) {
            BlockState block = sealer.getBlockState();
            boolean lit = block.hasProperty(SealerBlock.LIT) && block.getValue(SealerBlock.LIT);
            state.rotation = (lit ? 12 : 3) * (level.getGameTime() % 360 + partialTicks);
            this.itemModels.updateForTopItem(state.waystone, waystone, ItemDisplayContext.GROUND, level, null, 0);
        }

        BlockPos target = sealer.getSealedPos();
        if (target == null || !sealer.isSealing()) {
            return;
        }
        float pulse = 0.5F + 0.5F * Mth.sin((level.getGameTime() + partialTicks) * ((float) Math.PI * 2.0F / PULSE_PERIOD));
        state.opacity = (int) (90.0F + 165.0F * pulse);
        BlockPos origin = sealer.getBlockPos();
        BlockState targetState = level.getBlockState(target);
        if (targetState.getBlock() instanceof ApparitionDoorBlock) {
            for (BlockPos door : SealerHooks.connectedDoors(level, target)) {
                BlockState doorState = level.getBlockState(door);
                if (!doorState.getValue(ApparitionDoorBlock.VANISHED)) {
                    state.seals.add(extractSeal(level, door, doorState, origin));
                }
            }
        } else if (!(targetState.getBlock() instanceof CryptChestBlock)) {
            state.seals.add(extractSeal(level, target, targetState, origin));
        }
    }

    private static Seal extractSeal(Level level, BlockPos target, BlockState state, BlockPos origin) {
        VoxelShape shape = state.getShape(level, target, CollisionContext.empty());
        AABB bounds = shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds();
        return new Seal(target.subtract(origin), bounds);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.waystone.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.rotateDegrees(Axis.YP, state.rotation);
            state.waystone.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }

        int opacity = state.opacity;
        for (Seal seal : state.seals) {
            BlockPos offset = seal.offset();
            AABB bounds = seal.bounds();
            pose.pushPose();
            pose.translate(offset.getX(), offset.getY(), offset.getZ());
            collector.submitCustomGeometry(pose, RenderTypes.entityCutoutCull(SEAL),
                    (frame, vertices) -> renderSeal(frame, vertices, bounds, opacity));
            pose.popPose();
        }
    }

    private static void renderSeal(PoseStack.Pose pose, VertexConsumer consumer, AABB box, int alpha) {
        float x0 = (float) box.minX - INFLATE;
        float y0 = (float) box.minY - INFLATE;
        float z0 = (float) box.minZ - INFLATE;
        float x1 = (float) box.maxX + INFLATE;
        float y1 = (float) box.maxY + INFLATE;
        float z1 = (float) box.maxZ + INFLATE;
        int bright = LightCoordsUtil.FULL_BRIGHT;
        quad(consumer, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, bright, alpha);
        quad(consumer, pose, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, bright, alpha);
        quad(consumer, pose, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, -1, bright, alpha);
        quad(consumer, pose, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, 1, bright, alpha);
        quad(consumer, pose, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, -1, 0, 0, bright, alpha);
        quad(consumer, pose, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1, 0, 0, bright, alpha);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float nx, float ny, float nz, int light, int alpha) {
        vertex(consumer, pose, x1, y1, z1, 0.0F, 0.0F, nx, ny, nz, light, alpha);
        vertex(consumer, pose, x2, y2, z2, 0.0F, 1.0F, nx, ny, nz, light, alpha);
        vertex(consumer, pose, x3, y3, z3, 1.0F, 1.0F, nx, ny, nz, light, alpha);
        vertex(consumer, pose, x4, y4, z4, 1.0F, 0.0F, nx, ny, nz, light, alpha);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float nx, float ny, float nz, int light, int alpha) {
        RenderBlockUtils.setNormal(consumer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light), pose.normal(), nx, ny, nz);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
