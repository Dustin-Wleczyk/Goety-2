package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class ScatterMineModel extends EntityModel<ProjectileRotationState> {
	private final ModelPart mine;

	public ScatterMineModel(ModelPart root) {
        super(root);
		this.mine = root.getChild("mine");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition mine = partdefinition.addOrReplaceChild("mine", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -3.0F, 6.5F, 6.5F, 6.5F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 16);
	}

    @Override
    public void setupAnim(ProjectileRotationState state) {
        super.setupAnim(state);
        this.mine.yRot = state.yaw * Mth.DEG_TO_RAD;
        this.mine.xRot = state.pitch * Mth.DEG_TO_RAD;
    }
}
