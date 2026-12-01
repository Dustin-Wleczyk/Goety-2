package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

public class ArcaRenderer implements BlockEntityRenderer<ArcaBlockEntity, ArcaRenderer.State> {
    public static final Identifier GLASS_CAGE_TEXTURE = Goety.location("textures/entity/arca/cage.png");
    public static final Identifier CORE_TEXTURE = Goety.location("textures/entity/arca/core.png");
    public static final Identifier D_CORE_TEXTURE = Goety.location("textures/entity/arca/d_core.png");
    private static final RenderType GLASS_CAGE_RENDER = RenderTypes.entityCutout(GLASS_CAGE_TEXTURE);
    private static final RenderType CORE_RENDER = RenderTypes.entityCutout(CORE_TEXTURE);
    private static final RenderType D_CORE_RENDER = RenderTypes.entityCutout(D_CORE_TEXTURE);
    private final ModelPart cage;
    private final ModelPart core;

    public ArcaRenderer(BlockEntityRendererProvider.Context p_i226009_1_) {
        ModelPart modelpart = p_i226009_1_.bakeLayer(ModBlockLayer.ARCA);
        this.cage = modelpart.getChild("cage");
        this.core = modelpart.getChild("core");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("cage", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        PartDefinition partdefinition2 = partdefinition.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        return LayerDefinition.create(meshdefinition, 32, 16);
    }

    public static final class State extends BlockEntityRenderState {
        float height;
        float rotation;
        float coreSpin;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ArcaBlockEntity arca, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(arca, state, partialTick, camera, crumbling);
        float time = arca.tickCount + partialTick;
        float wave = Mth.sin(time * 0.1F) / 2.0F + 0.5F;
        state.height = 0.4F + (wave * wave + wave) * 0.1F;
        state.rotation = arca.getActiveRotation(partialTick);
        state.coreSpin = 3.0F * time;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5F, state.height, 0.5F);
        pose.rotate(new Quaternionf().rotationAxis(state.rotation, 0.5F, 1.0F, 0.5F));
        collector.submitModelPart(this.cage, pose, GLASS_CAGE_RENDER, state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.5F, state.height, 0.5F);
        pose.scale(0.5F, 0.5F, 0.5F);
        pose.rotateDegrees(Axis.YP, state.coreSpin);
        collector.submitModelPart(this.core, pose, CORE_RENDER, state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
