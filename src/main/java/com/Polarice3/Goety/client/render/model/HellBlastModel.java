package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import com.Polarice3.Goety.client.render.ProjectileRotationState;

public class HellBlastModel extends EntityModel<ProjectileRotationState> {
	private final ModelPart bolt;

	public HellBlastModel(ModelPart root) {
		super(root);
		this.bolt = root.getChild("bolt");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bolt = partdefinition.addOrReplaceChild("bolt", CubeListBuilder.create().texOffs(8, 36).addBox(-8.0F, -8.0F, -14.5F, 16.0F, 16.0F, 12.0F, new CubeDeformation(-0.25F)), PartPose.offset(0.0F, -8.0F, 0.0F));

		PartDefinition fire = bolt.addOrReplaceChild("fire", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = fire.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, 8.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, -16).addBox(-8.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
				.texOffs(0, -16).addBox(8.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -4.5F, -1.5708F, 0.0F, 0.0F));

		PartDefinition inner = fire.addOrReplaceChild("inner", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition cube_r2 = inner.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -22.0F, 1.0F, 10.0F, 22.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, 16).addBox(-5.0F, -22.0F, -9.0F, 10.0F, 22.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, 6).addBox(-5.0F, -22.0F, -9.0F, 0.0F, 22.0F, 10.0F, new CubeDeformation(0.0F))
				.texOffs(0, 6).addBox(5.0F, -22.0F, -9.0F, 0.0F, 22.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.0F, -4.5F, -1.5708F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

    @Override
    public void setupAnim(ProjectileRotationState state) {
        super.setupAnim(state);
        this.bolt.yRot = state.yaw * ((float) Math.PI / 180.0F);
        this.bolt.xRot = state.pitch * ((float) Math.PI / 180.0F);
    }
}
