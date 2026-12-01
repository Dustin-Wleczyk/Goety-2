package com.Polarice3.Goety.client.render.model;// Made with Blockbench 4.10.1
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class SummonCircleBossModel extends Model<EntityRenderState> {
    public SummonCircleBossModel(ModelPart root) {
        super(root.getChild("summon"), RenderTypes::entityTranslucent);
    }

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition summon = partdefinition.addOrReplaceChild("summon", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition base = summon.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = base.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -9.0F, 0.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 0.0F, -1.0F, -1.5708F, 0.0F, 0.0F));

		PartDefinition sides = summon.addOrReplaceChild("sides", CubeListBuilder.create().texOffs(0, 16).addBox(-8.0F, -5.0F, 8.0F, 16.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 16).addBox(-8.0F, -5.0F, -8.0F, 16.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(8.0F, -5.0F, -8.0F, 0.0F, 5.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-8.0F, -5.0F, -8.0F, 0.0F, 5.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}
}
