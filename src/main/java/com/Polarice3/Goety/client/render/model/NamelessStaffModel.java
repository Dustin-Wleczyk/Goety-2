package com.Polarice3.Goety.client.render.model;// Made with Blockbench 4.11.2
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public final class NamelessStaffModel extends Model<Float> {
	private final ModelPart center;
	private final ModelPart mid;
	private final ModelPart outer;

	public NamelessStaffModel(ModelPart root) {
		super(root, RenderTypes::itemCutout);
		ModelPart head = root.getChild("Staff").getChild("head");
		this.center = head.getChild("center");
		this.mid = head.getChild("mid");
		this.outer = head.getChild("outer");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition Staff = partdefinition.addOrReplaceChild("Staff", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

		PartDefinition handle = Staff.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -16.0F, 0.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition group = Staff.addOrReplaceChild("group", CubeListBuilder.create().texOffs(4, 0).addBox(-1.0F, -17.0F, -1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head = Staff.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));

		PartDefinition center = head.addOrReplaceChild("center", CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-1.0F)), PartPose.offset(0.5F, -28.25F, 0.5F));

		PartDefinition mid = head.addOrReplaceChild("mid", CubeListBuilder.create().texOffs(16, 8).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-3.75F)), PartPose.offset(0.5F, -28.25F, 0.5F));

		PartDefinition outer = head.addOrReplaceChild("outer", CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-5.0F)), PartPose.offset(0.5F, -28.25F, 0.5F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(Float ticks) {
		this.resetPose();
		float ageInTicks = ticks;
		ageInTicks *= 0.05F;
		this.center.xRot += (float)Math.PI * ageInTicks * 2.0F;
		this.center.yRot += (float)Math.PI * ageInTicks * 2.0F;
		this.center.zRot += (float)Math.PI * ageInTicks * 2.0F;

		this.mid.xRot -= (float)Math.PI * ageInTicks * 1.5F;
		this.mid.yRot -= (float)Math.PI * ageInTicks * 1.5F;
		this.mid.zRot -= (float)Math.PI * ageInTicks * 1.5F;

		this.outer.xRot += (float)Math.PI * ageInTicks;
		this.outer.yRot += (float)Math.PI * ageInTicks;
		this.outer.zRot += (float)Math.PI * ageInTicks;
	}
}
