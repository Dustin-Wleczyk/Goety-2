package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.SarcophagusAnimations;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.AnimationState;

public class SarcophagusModel extends Model<SarcophagusModel.Pose> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);
	private final ModelPart cushion;

	public SarcophagusModel(ModelPart root) {
		super(root, RenderTypes::entityCutout);
		this.cushion = root.getChild("sarcophagus").getChild("cushion");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition sarcophagus = partdefinition.addOrReplaceChild("sarcophagus", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition base = sarcophagus.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -2.0F, -16.0F, 16.0F, 4.0F, 32.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, 8.0F));

		PartDefinition tomb = sarcophagus.addOrReplaceChild("tomb", CubeListBuilder.create().texOffs(80, 71).addBox(6.0F, -4.5F, -15.0F, 1.0F, 9.0F, 30.0F, new CubeDeformation(0.0F))
				.texOffs(96, 39).addBox(-6.0F, -4.5F, -15.0F, 12.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(96, 49).addBox(-6.0F, -4.5F, 14.0F, 12.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(96, 0).addBox(-7.0F, -4.5F, -15.0F, 1.0F, 9.0F, 30.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -8.5F, 8.0F));

		PartDefinition cushion = sarcophagus.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 71).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 1.0F, 28.0F, new CubeDeformation(0.0F))
				.texOffs(0, 100).addBox(5.0F, -12.0F, -5.0F, 1.0F, 7.0F, 26.0F, new CubeDeformation(0.0F))
				.texOffs(0, 100).addBox(-6.0F, -12.0F, -5.0F, 1.0F, 7.0F, 26.0F, new CubeDeformation(0.0F))
				.texOffs(0, 100).addBox(-6.0F, -12.0F, 21.0F, 12.0F, 7.0F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(0, 100).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition lid = sarcophagus.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, -1.5F, -16.0F, 16.0F, 3.0F, 32.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.5F, -8.0F, 8.0F, 0.0F, 0.0F, -1.1781F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(Pose pose) {
		super.setupAnim(pose);
		this.cushion.visible = pose.cushioned();
		this.keyframes.get(SarcophagusAnimations.OPENING).apply(pose.opening(), pose.gameTime());
		this.keyframes.get(SarcophagusAnimations.CLOSING).apply(pose.closing(), pose.gameTime());
		this.keyframes.get(SarcophagusAnimations.CLOSED).apply(pose.closed(), pose.gameTime());
	}

	public record Pose(float gameTime, boolean cushioned, AnimationState opening, AnimationState closing, AnimationState closed) {
		public static final Pose DISPLAY = new Pose(0, false, new AnimationState(), new AnimationState(), new AnimationState());
	}
}
