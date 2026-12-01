package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class SpikeModel extends EntityModel<SpikeModel.State> {
    private final ModelPart base;
    private final ModelPart upper_jaw;

    public SpikeModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.upper_jaw = root.getChild("upper_jaw");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 10.0F, 12.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.0F, 22.0F, -5.0F));

        PartDefinition upper_jaw = partdefinition.addOrReplaceChild("upper_jaw", CubeListBuilder.create().texOffs(46, 0).addBox(-2.5F, -7.0F, -2.0F, 5.0F, 14.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(56, 18).addBox(2.5F, -7.0F, 0.0F, 4.0F, 14.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -5.0F, 0.0F));

        PartDefinition upper_jaw_r1 = upper_jaw.addOrReplaceChild("upper_jaw_r1", CubeListBuilder.create().texOffs(56, 18).addBox(2.5F, -7.0F, 0.0F, 4.0F, 14.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

        PartDefinition upper_jaw_r2 = upper_jaw.addOrReplaceChild("upper_jaw_r2", CubeListBuilder.create().texOffs(56, 18).addBox(-1.5F, -7.0F, 0.0F, 4.0F, 14.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 1.5708F, 0.0F));

        PartDefinition upper_jaw_r3 = upper_jaw.addOrReplaceChild("upper_jaw_r3", CubeListBuilder.create().texOffs(56, 18).addBox(-1.5F, -7.0F, 0.0F, 4.0F, 14.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.0F, -1.5708F, 0.0F));

        PartDefinition upper_jaw_r4 = upper_jaw.addOrReplaceChild("upper_jaw_r4", CubeListBuilder.create().texOffs(46, 0).addBox(-2.5F, -7.0F, -2.0F, 5.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        float progress = state.progress;
        float height = (progress + Mth.sin(progress * 2.7F)) * 7.2F;
        this.upper_jaw.yRot -= state.spin;
        this.upper_jaw.y = 18.0F - height;
        this.base.y = 24.0F - height;
    }


    public static final class State extends EntityRenderState {
        public float yaw;
        public float progress;
        public float spin;
    }
}
