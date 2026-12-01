package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class VoidShockBombModel extends EntityModel<VoidShockBombModel.State> {
	private final ModelPart bolt;
	private final ModelPart outer;
	private final ModelPart inner;

	public VoidShockBombModel(ModelPart root) {
		super(root);
		this.bolt = root.getChild("bolt");
		this.outer = this.bolt.getChild("outer");
		this.inner = this.bolt.getChild("inner");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bolt = partdefinition.addOrReplaceChild("bolt", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition outer = bolt.addOrReplaceChild("outer", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition inner = bolt.addOrReplaceChild("inner", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -4.5F, -4.5F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        Vec3 velocity = state.velocity;
        double speed = velocity.length();
        if (speed > 0.0) {
            this.bolt.xRot = (float) (Math.PI / 2 - Math.asin(Mth.clamp(velocity.y / speed, -1.0, 1.0)));
        }
        float innerSpin = state.ageInTicks * 20 * Mth.DEG_TO_RAD;
        this.inner.setRotation(innerSpin, innerSpin, innerSpin);
        float outerSpin = state.ageInTicks * -10 * Mth.DEG_TO_RAD;
        this.outer.setRotation(outerSpin, outerSpin, outerSpin);
    }

    public static class State extends EntityRenderState {
        public Vec3 velocity = Vec3.ZERO;
    }
}
