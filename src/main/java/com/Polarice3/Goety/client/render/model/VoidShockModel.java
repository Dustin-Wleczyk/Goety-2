package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class VoidShockModel extends EntityModel<VoidShockModel.State> {
	private final ModelPart bolt;

	public VoidShockModel(ModelPart root) {
		super(root);
		this.bolt = root.getChild("bolt");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bolt = partdefinition.addOrReplaceChild("bolt", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(0, 8).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 16, 16);
	}

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        if (state.hasTarget) {
            this.bolt.yRot = state.yaw * Mth.DEG_TO_RAD;
            this.bolt.xRot = state.pitch * Mth.DEG_TO_RAD;
        }
    }

    public static class State extends ProjectileRotationState {
        public boolean hasTarget;
    }
}
