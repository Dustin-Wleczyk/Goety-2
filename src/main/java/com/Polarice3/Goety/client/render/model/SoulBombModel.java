package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.ProjectileRotationState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class SoulBombModel extends EntityModel<ProjectileRotationState> {
    private final ModelPart bomb;

    public SoulBombModel(ModelPart root) {
		super(root);
        this.bomb = root.getChild("bomb");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition bomb = partdefinition.addOrReplaceChild("bomb", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -9.0F, -5.0F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(ProjectileRotationState state) {
        super.setupAnim(state);
        this.bomb.yRot = state.yaw * Mth.DEG_TO_RAD;
        this.bomb.xRot = state.pitch * Mth.DEG_TO_RAD;
    }
}
