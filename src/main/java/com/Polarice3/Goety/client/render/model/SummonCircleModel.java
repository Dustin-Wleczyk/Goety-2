package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class SummonCircleModel extends Model<Float> {
    private final ModelPart base;
    private final ModelPart sides;

    public SummonCircleModel(ModelPart root) {
        super(root.getChild("summon"), RenderTypes::entityTranslucent);
        this.base = this.root.getChild("base");
        this.sides = this.root.getChild("sides");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition summon = partdefinition.addOrReplaceChild("summon", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition base = summon.addOrReplaceChild("base", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition cube_r1 = base.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));

        PartDefinition sides = summon.addOrReplaceChild("sides", CubeListBuilder.create().texOffs(0, 14).addBox(-7.0F, -5.0F, 7.0F, 14.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(0, 14).addBox(-7.0F, -5.0F, -7.0F, 14.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(7.0F, -5.0F, -7.0F, 0.0F, 5.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-7.0F, -5.0F, -7.0F, 0.0F, 5.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(Float rotation) {
        super.setupAnim(rotation);
        this.base.yRot += rotation;
        this.sides.yRot -= rotation;
    }
}
