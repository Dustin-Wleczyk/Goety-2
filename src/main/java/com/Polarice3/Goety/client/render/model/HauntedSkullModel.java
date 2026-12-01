package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class HauntedSkullModel extends EntityModel<EntityRenderState> {
	private final ModelPart head;

	public HauntedSkullModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(32, 0).addBox(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	public static LayerDefinition createFirelessLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        if (state instanceof LivingEntityRenderState living) {
            this.head.yRot = living.yRot * Mth.DEG_TO_RAD;
            this.head.xRot = living.xRot * Mth.DEG_TO_RAD;
        } else if (state instanceof ProjectileRotationState projectile) {
            this.head.yRot = projectile.yaw * Mth.DEG_TO_RAD;
            this.head.xRot = projectile.pitch * Mth.DEG_TO_RAD;
        }
    }
}
