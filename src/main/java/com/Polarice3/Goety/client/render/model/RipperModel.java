package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class RipperModel extends EntityModel<RipperModel.State> {
	private final ModelPart head;
	private final ModelPart lower_maw;
	private final ModelPart body;
	private final ModelPart upperBody;
	private final ModelPart right_frontleg;
	private final ModelPart left_frontleg;
	private final ModelPart right_backleg;
	private final ModelPart left_backleg;
	private final ModelPart tail;

    public RipperModel(ModelPart root, boolean baby) {
        super(root);
        ModelPart headGroup = baby ? root.getChild("baby_head") : root;
        ModelPart bodyGroup = baby ? root.getChild("baby_body") : root;
        this.head = headGroup.getChild("head");
		this.lower_maw = this.head.getChild("maw").getChild("lower_maw");
		this.body = bodyGroup.getChild("body");
		this.upperBody = bodyGroup.getChild("upperBody");
		this.right_frontleg = bodyGroup.getChild("right_frontleg");
		this.left_frontleg = bodyGroup.getChild("left_frontleg");
		this.right_backleg = bodyGroup.getChild("right_backleg");
		this.left_backleg = bodyGroup.getChild("left_backleg");
		this.tail = bodyGroup.getChild("tail");
	}

	private static MeshDefinition createMesh() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.5F, -6.0F));

		PartDefinition maw = head.addOrReplaceChild("maw", CubeListBuilder.create().texOffs(0, 10).addBox(-2.5F, -10.5156F, -12.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 10.5F, 6.0F));

		PartDefinition lower_maw = maw.addOrReplaceChild("lower_maw", CubeListBuilder.create().texOffs(14, 10).addBox(-1.5F, -0.5F, -3.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(-0.05F)), PartPose.offset(-1.0F, -8.0156F, -9.0F));

		PartDefinition ears = head.addOrReplaceChild("ears", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -1.0F));

		PartDefinition head_r1 = ears.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(20, 0).addBox(-0.25F, -0.75F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -2.5F, 0.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition head_r2 = ears.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(20, 0).addBox(-0.75F, -0.75F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -2.5F, 0.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 15).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 14.0F, 4.0F, 1.5708F, 0.0F, 0.0F));

		PartDefinition upperBody = partdefinition.addOrReplaceChild("upperBody", CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, -3.0F, -3.5F, 8.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 13.5F, -3.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition right_frontleg = partdefinition.addOrReplaceChild("right_frontleg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(40, 13).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 16.0F, -4.0F));

		PartDefinition left_frontleg = partdefinition.addOrReplaceChild("left_frontleg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(40, 13).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, 16.0F, -4.0F));

		PartDefinition right_backleg = partdefinition.addOrReplaceChild("right_backleg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(40, 22).addBox(-1.5F, -3.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.5F, 16.0F, 6.0F));

		PartDefinition left_backleg = partdefinition.addOrReplaceChild("left_backleg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(40, 22).addBox(-1.5F, -3.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.5F, 16.0F, 6.0F));

		PartDefinition tail = partdefinition.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 12.0F, 7.0F, 0.9599F, 0.0F, 0.0F));

		return meshdefinition;
	}

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(createMesh(), 64, 32);
    }

    public static LayerDefinition createBabyLayer() {
        MeshDefinition adult = createMesh();
        MeshDefinition baby = new MeshDefinition();
        PartDefinition root = baby.getRoot();
        PartDefinition head = root.addOrReplaceChild("baby_head", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 4.0F));
        head.addOrReplaceChild("head", adult.getRoot().getChild("head"));
        PartDefinition body = root.addOrReplaceChild("baby_body", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F).scaled(0.5F));
        for (String part : List.of("body", "upperBody", "right_backleg", "left_backleg", "right_frontleg", "left_frontleg", "tail")) {
            body.addOrReplaceChild(part, adult.getRoot().getChild(part));
        }
        return LayerDefinition.create(baby, 64, 32);
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        int b = state.bitingTicks;
		if (b > 0) {
			if (b > 5) {
				this.lower_maw.xRot = Mth.sin(((float) (-4 + b) - state.partialTicks) / 4.0F) * (float) Math.PI * 0.4F;
			} else {
				this.lower_maw.xRot = 0.15707964F * Mth.sin((float) Math.PI * ((float) b - state.partialTicks) / 10.0F);
			}
		} else {
			this.lower_maw.xRot = (float) Math.PI * 0.01F;
		}
		if (state.servantPose) {
			if (state.staying) {
				this.head.setPos(0.0F, 12.5F, -4.0F);
				this.body.setPos(0.0F, 19.0F, 4.0F);
				this.body.xRot = 0.7854F;
				this.upperBody.setPos(0.0F, 14.5F, -1.0F);
				this.upperBody.xRot = -2.1817F;
				this.tail.setPos(0.0F, 20.0F, 7.0F);
				this.right_backleg.setPos(-2.5F, 23.0F, 4.0F);
				this.right_backleg.xRot = -1.5708F;
				this.right_backleg.yRot = 0.1745F;
				this.left_backleg.setPos(2.5F, 23.0F, 4.0F);
				this.left_backleg.xRot = -1.5708F;
				this.left_backleg.yRot = -0.1745F;
				this.right_frontleg.xRot = -0.4363F;
				this.right_frontleg.setPos(-4.0F, 17.0F, -3.0F);
				this.left_frontleg.xRot = -0.4363F;
				this.left_frontleg.setPos(4.0F, 17.0F, -3.0F);
			} else {
				this.head.setPos(0.0F, 13.5F, -6.0F);
				this.body.setPos(0.0F, 14.0F, 4.0F);
				this.body.xRot = ((float)Math.PI / 2F);
				this.upperBody.setPos(0.0F, 13.5F, -3.0F);
				this.upperBody.xRot = -1.5708F;
				this.tail.setPos(0.0F, 12.0F, 7.0F);
				this.right_backleg.setPos(-2.5F, 16.0F, 6.0F);
				this.left_backleg.setPos(2.5F, 16.0F, 6.0F);
				this.right_frontleg.setPos(-3.0F, 16.0F, -4.0F);
				this.left_frontleg.setPos(3.0F, 16.0F, -4.0F);
				this.right_backleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed * 0.5F;
				this.left_backleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed * 0.5F;
				this.right_frontleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed * 0.5F;
				this.left_frontleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed * 0.5F;
			}
		} else {
			this.right_backleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
			this.left_backleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed;
			this.right_frontleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float)Math.PI) * 1.4F * state.walkAnimationSpeed;
			this.left_frontleg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;
			this.body.xRot = ((float)Math.PI / 2F);
		}
		this.tail.yRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed;

        this.upperBody.zRot = state.upperRoll;
        this.body.zRot = state.bodyRoll;
        this.tail.zRot = state.tailRoll;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.tail.xRot = state.tailAngle;
    }

    public static final class State extends LivingEntityRenderState {
        public boolean servantPose;
        public boolean staying;
        public float partialTicks;
        public float tailAngle;
        public float upperRoll;
        public float bodyRoll;
        public float tailRoll;
        public int bitingTicks;
        public int size;
        public boolean servantTexture;
        public float shade = 1.0F;
    }
}
