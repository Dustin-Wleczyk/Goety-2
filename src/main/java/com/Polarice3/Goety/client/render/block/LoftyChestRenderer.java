package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.phys.Vec3;

public class LoftyChestRenderer<T extends BlockEntity & LidBlockEntity>
        implements BlockEntityRenderer<T, LoftyChestRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/chest/lofty_chest.png");
    private final Model<Float> model;

    public LoftyChestRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(ModBlockLayer.LOFTY_CHEST);
        ModelPart lid = root.getChild("lid");
        ModelPart lock = root.getChild("lock");
        this.model = new Model<>(root, RenderTypes::entityCutoutCull) {
            @Override
            public void setupAnim(Float openness) {
                lid.xRot = -openness * Mth.HALF_PI;
                lock.xRot = lid.xRot;
            }
        };
    }

    public static LayerDefinition createBodyLayer() {
       MeshDefinition meshdefinition = new MeshDefinition();
       PartDefinition partdefinition = meshdefinition.getRoot();
       partdefinition.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 19).addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F), PartPose.ZERO);
       partdefinition.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F));
       partdefinition.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).addBox(7.0F, -2.0F, 14.0F, 2.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 9.0F, 1.0F));
       return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public static final class State extends BlockEntityRenderState {
        float yaw;
        float openness;
        Identifier texture;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    protected Identifier texture(T chest) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(T chest, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(chest, state, partialTick, camera, crumbling);
        state.yaw = -chest.getBlockState().getValue(ChestBlock.FACING).toYRot();
        float closed = 1.0F - chest.getOpenNess(partialTick);
        state.openness = 1.0F - closed * closed * closed;
        state.texture = this.texture(chest);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.rotateDegrees(Axis.YP, state.yaw);
        pose.translate(-0.5F, -0.5F, -0.5F);
        collector.submitModel(this.model, state.openness, pose, state.texture,
                state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
