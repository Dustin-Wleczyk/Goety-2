package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.common.entities.hostile.cultists.Warlock;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class WarlockModel extends CultistModel {

	public WarlockModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = createMesh();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hat = partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
		hat.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(40, 58).addBox(-4.0F, 3.0F, 1.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0.0F, -13.0F, 5.0F, -0.4363F, 0.0F, 0.0F));
		PartDefinition head = partdefinition.getChild("head");
		PartDefinition nose = head.getChild("nose");
		nose.addOrReplaceChild("mole", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 3.0F, -6.75F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)), PartPose.offset(0.0F, -2.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		this.hat.visible = true;
		this.nose.setPos(0.0F, -2.0F, 0.0F);
		float f = 0.01F * (float)(state.entityId % 10);
		this.nose.xRot = Mth.sin((float)state.tick * f) * 4.5F * ((float)Math.PI / 180F);
		this.nose.yRot = 0.0F;
		this.nose.zRot = Mth.cos((float)state.tick * f) * 2.5F * ((float)Math.PI / 180F);
	}

}