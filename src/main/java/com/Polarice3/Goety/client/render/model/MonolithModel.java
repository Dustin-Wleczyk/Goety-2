package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class MonolithModel extends EntityModel<MonolithModel.State> {
    private final ModelPart monolith;

    public MonolithModel(ModelPart root) {
        super(root);
        this.monolith = root.getChild("monolith");
    }

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		partdefinition.addOrReplaceChild("monolith", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -50.0F, -7.0F, 14.0F, 50.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        this.monolith.y = state.heightOffset;
    }

    public static final class State extends EntityRenderState {
        public float heightOffset;
        public float yaw;
        public boolean emerging;
        public Identifier cracks;
        public RenderType activated;
        public Vec3 chainStart;
        public Vec3 chainEnd;
        public int shieldTime;
    }
}
