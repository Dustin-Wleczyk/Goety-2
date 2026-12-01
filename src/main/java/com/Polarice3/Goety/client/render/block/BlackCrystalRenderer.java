package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.entities.BlackCrystalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BlackCrystalRenderer implements BlockEntityRenderer<BlackCrystalBlockEntity, BlackCrystalRenderer.State> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/black_crystal.png");
    private final ModelPart crystal;

    public BlackCrystalRenderer(BlockEntityRendererProvider.Context ctx) {
        ModelPart modelpart = ctx.bakeLayer(ModBlockLayer.BLACK_CRYSTAL);
        this.crystal = modelpart.getChild("crystal");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition crystal = partdefinition.addOrReplaceChild("crystal", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 16.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(24, 9).addBox(-5.0F, -4.0F, -5.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(24, 0).addBox(2.0F, -3.0F, -5.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(24, 9).addBox(2.0F, -4.0F, 2.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(24, 0).addBox(-5.0F, -3.0F, 2.0F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlackCrystalBlockEntity entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        state.ticks = entity.tickCount + partialTick;
    }

    public static void transform(PoseStack poses, float ticks) {
        float bounce = Mth.sin(ticks * 0.1F) / 2.0F + 0.5F;
        bounce = bounce * bounce + bounce;
        poses.translate(0.0F, 2.25F, 0.0F);
        poses.scale(1.0F, -1.0F, 1.0F);
        poses.translate(0.5F, 0.5F + bounce * 0.1F, 0.5F);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        transform(poses, state.ticks);
        collector.submitModelPart(this.crystal, poses, RenderTypes.entityTranslucent(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        poses.popPose();
    }

    public static class State extends BlockEntityRenderState {
        float ticks;
    }
}
