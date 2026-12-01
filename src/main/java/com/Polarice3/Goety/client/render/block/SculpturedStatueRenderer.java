package com.Polarice3.Goety.client.render.block;

import net.minecraft.world.phys.AABB;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.SculpturedStatueBlock;
import com.Polarice3.Goety.common.blocks.entities.SculpturedStatueBlockEntity;
import com.Polarice3.Goety.utils.MathHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SculpturedStatueRenderer implements BlockEntityRenderer<SculpturedStatueBlockEntity, SculpturedStatueRenderer.State> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/statue/sculptured/0.png");
    private final StatueModel standard;
    private final StatueModel slim;

    public SculpturedStatueRenderer(BlockEntityRendererProvider.Context context) {
        this.standard = new StatueModel(context.bakeLayer(ModBlockLayer.SCULPTURED_STATUE));
        this.slim = new StatueModel(context.bakeLayer(ModBlockLayer.SCULPTURED_STATUE_SLIM));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition statue = partdefinition.addOrReplaceChild("statue", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition Head = statue.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition Body = statue.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition RightArm = statue.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-5.0F, -22.0F, 0.0F));

        PartDefinition LeftArm = statue.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(5.0F, -22.0F, 0.0F));

        PartDefinition RightLeg = statue.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.9F, -12.0F, 0.0F));

        PartDefinition LeftLeg = statue.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.9F, -12.0F, 0.0F));

        PartDefinition base = statue.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 64).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 80).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 89).addBox(-2.0F, -4.0F, -7.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    public static LayerDefinition createSlimLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition statue = partdefinition.addOrReplaceChild("statue", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition Head = statue.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition Body = statue.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition RightArm = statue.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 32).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-5.0F, -22.0F, 0.0F));

        PartDefinition LeftArm = statue.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(5.0F, -22.0F, 0.0F));

        PartDefinition RightLeg = statue.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.9F, -12.0F, 0.0F));

        PartDefinition LeftLeg = statue.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.9F, -12.0F, 0.0F));

        PartDefinition base = statue.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 64).addBox(-7.0F, -2.0F, -7.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 80).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(0, 89).addBox(-2.0F, -4.0F, -7.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 6.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 128);
    }


    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SculpturedStatueBlockEntity entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        BlockState block = entity.getBlockState();
        state.slim = block.getBlock() instanceof SculpturedStatueBlock statue && statue.isSlim();
        state.texture = getTexture(block);
        state.yaw = block.getValue(SculpturedStatueBlock.FACING).toYRot();
        state.pose = block.getValue(SculpturedStatueBlock.POSE);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.scale(-1.0F, -1.0F, 1.0F);
        poses.translate(-0.5D, 0.0D, 0.5D);
        poses.rotateDegrees(Axis.YP, state.yaw);
        collector.submitModel(state.slim ? this.slim : this.standard, state.pose, poses,
                state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();
    }

    public static Identifier getTexture(BlockState blockState) {
        if (blockState.getBlock() instanceof SculpturedStatueBlock statue) {
            return Goety.location("textures/entity/statue/sculptured/" + statue.getStatueType() + ".png");
        }
        return TEXTURE;
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public boolean shouldRender(SculpturedStatueBlockEntity block, Vec3 camera) {
        return Vec3.atCenterOf(block.getBlockPos()).multiply(1.0D, 0.0D, 1.0D)
                .closerThan(camera.multiply(1.0D, 0.0D, 1.0D), this.getViewDistance());
    }

    public static class State extends BlockEntityRenderState {
        int pose;
        boolean slim;
        Identifier texture;
        float yaw;
    }

    public static class StatueModel extends Model<Integer> {
        private final ModelPart head;
        private final ModelPart body;
        private final ModelPart right_arm;
        private final ModelPart left_arm;
        private final ModelPart right_leg;
        private final ModelPart left_leg;

        public StatueModel(ModelPart layer) {
            super(layer.getChild("statue"), RenderTypes::entityCutoutZOffset);
            this.head = this.root().getChild("head");
            this.body = this.root().getChild("body");
            this.right_arm = this.root().getChild("right_arm");
            this.left_arm = this.root().getChild("left_arm");
            this.right_leg = this.root().getChild("right_leg");
            this.left_leg = this.root().getChild("left_leg");
        }

        @Override
        public void setupAnim(Integer pose) {
            super.setupAnim(pose);
            switch (pose) {
                case 1 -> this.firstPose();
                case 2 -> this.secondPose();
                case 3 -> this.thirdPose();
                default -> this.basePose();
            }
        }

        private void basePose() {
            this.head.xRot = 0.0F;
            this.head.yRot = 0.0F;
            this.head.zRot = 0.0F;
            this.body.xRot = 0.0F;
            this.body.yRot = 0.0F;
            this.body.zRot = 0.0F;
            this.right_arm.xRot = 0.0F;
            this.right_arm.yRot = 0.0F;
            this.right_arm.zRot = 0.0F;
            this.left_arm.xRot = 0.0F;
            this.left_arm.yRot = 0.0F;
            this.left_arm.zRot = 0.0F;
            this.right_leg.xRot = 0.0F;
            this.right_leg.yRot = 0.0F;
            this.right_leg.zRot = 0.0F;
            this.left_leg.xRot = 0.0F;
            this.left_leg.yRot = 0.0F;
            this.left_leg.zRot = 0.0F;
        }

        private void firstPose() {
            this.head.xRot = MathHelper.modelDegrees(-6);
            this.head.yRot = MathHelper.modelDegrees(5);
            this.head.zRot = 0.0F;
            this.body.xRot = 0.0F;
            this.body.yRot = 0.0F;
            this.body.zRot = 0.0F;
            this.right_arm.xRot = MathHelper.modelDegrees(-10);
            this.right_arm.yRot = 0.0F;
            this.right_arm.zRot = 0.0F;
            this.left_arm.xRot = MathHelper.modelDegrees(12);
            this.left_arm.yRot = 0.0F;
            this.left_arm.zRot = 0.0F;
            this.right_leg.xRot = MathHelper.modelDegrees(11);
            this.right_leg.yRot = 0.0F;
            this.right_leg.zRot = MathHelper.modelDegrees(2);
            this.left_leg.xRot = MathHelper.modelDegrees(-10);
            this.left_leg.yRot = 0.0F;
            this.left_leg.zRot = MathHelper.modelDegrees(-2);
        }

        private void secondPose() {
            this.head.xRot = MathHelper.modelDegrees(-20);
            this.head.yRot = 0.0F;
            this.head.zRot = 0.0F;
            this.body.xRot = 0.0F;
            this.body.yRot = 0.0F;
            this.body.zRot = 0.0F;
            this.right_arm.xRot = 0.25F;
            this.right_arm.yRot = 0.0F;
            this.right_arm.zRot = 2.3561945F;
            this.left_arm.xRot = 0.25F;
            this.left_arm.yRot = 0.0F;
            this.left_arm.zRot = -2.3561945F;
            this.right_leg.xRot = 0.0F;
            this.right_leg.yRot = 0.0F;
            this.right_leg.zRot = 0.0F;
            this.left_leg.xRot = 0.0F;
            this.left_leg.yRot = 0.0F;
            this.left_leg.zRot = 0.0F;
        }

        private void thirdPose() {
            this.head.xRot = MathHelper.modelDegrees(20);
            this.head.yRot = 0.0F;
            this.head.zRot = 0.0F;
            this.body.xRot = 0.0F;
            this.body.yRot = 0.0F;
            this.body.zRot = 0.0F;
            this.right_arm.xRot = MathHelper.modelDegrees(-50);
            this.right_arm.yRot = MathHelper.modelDegrees(-25);
            this.right_arm.zRot = MathHelper.modelDegrees(-15);
            this.left_arm.xRot = MathHelper.modelDegrees(-50);
            this.left_arm.yRot = MathHelper.modelDegrees(25);
            this.left_arm.zRot = MathHelper.modelDegrees(15);
            this.right_leg.xRot = 0.0F;
            this.right_leg.yRot = 0.0F;
            this.right_leg.zRot = 0.0F;
            this.left_leg.xRot = 0.0F;
            this.left_leg.yRot = 0.0F;
            this.left_leg.zRot = 0.0F;
        }
    }
    @Override
    public AABB getRenderBoundingBox(SculpturedStatueBlockEntity entity) {
        return AABB.INFINITE;
    }
}
