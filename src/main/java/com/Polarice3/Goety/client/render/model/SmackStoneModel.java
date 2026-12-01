package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class SmackStoneModel extends EntityModel<ProjectileRotationState> {
	private final ModelPart rock;

	public SmackStoneModel(ModelPart root) {
		super(root);
		this.rock = root.getChild("rock");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition rock = partdefinition.addOrReplaceChild("rock", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 0.0F));

		PartDefinition bone = rock.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.5F));

		PartDefinition bone2 = rock.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition bone3 = rock.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 2.5F, 0.0F, 3.1416F, 0.0F));

		PartDefinition bone4 = rock.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition bone5 = rock.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.5F, 0.0F, 1.5708F, 0.0F, 0.0F));

		PartDefinition bone6 = rock.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, -1.5708F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

    @Override
    public void setupAnim(ProjectileRotationState state) {
        super.setupAnim(state);
        this.rock.yRot = state.yaw * Mth.DEG_TO_RAD;
        this.rock.xRot = state.pitch * Mth.DEG_TO_RAD;
    }
}
