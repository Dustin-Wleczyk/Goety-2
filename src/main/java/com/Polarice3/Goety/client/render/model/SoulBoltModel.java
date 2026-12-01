package com.Polarice3.Goety.client.render.model;


import com.Polarice3.Goety.client.render.BoltRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class SoulBoltModel extends EntityModel<BoltRenderer.State> {
	private final ModelPart bolt;

	public SoulBoltModel(ModelPart root) {
		super(root);
		this.bolt = root.getChild("bolt");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bolt = partdefinition.addOrReplaceChild("bolt", CubeListBuilder.create().texOffs(0, 10).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-2.0F, -2.0F, 2.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

    @Override
    public void setupAnim(BoltRenderer.State state) {
        super.setupAnim(state);
        this.bolt.yRot = state.yaw * net.minecraft.util.Mth.DEG_TO_RAD;
        this.bolt.xRot = state.pitch * net.minecraft.util.Mth.DEG_TO_RAD;
    }
}
