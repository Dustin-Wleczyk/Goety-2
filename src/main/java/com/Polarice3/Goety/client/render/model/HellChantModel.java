package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class HellChantModel extends EntityModel<ProjectileRotationState> {
	private final ModelPart scream;

	public HellChantModel(ModelPart root) {
		super(root);
		this.scream = root.getChild("scream");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bb_main = partdefinition.addOrReplaceChild("scream", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 16, 16);
	}

    @Override
    public void setupAnim(ProjectileRotationState state) {
        super.setupAnim(state);
        this.scream.xRot = -state.pitch * Mth.DEG_TO_RAD;
    }
}
