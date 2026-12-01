package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.RedstoneCubeAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class RedstoneCubeModel extends EntityModel<RedstoneCubeModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);
	private final ModelPart bone;

	public RedstoneCubeModel(ModelPart root) {
		super(root);
		this.bone = root.getChild("bone");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
		this.keyframes.get(RedstoneCubeAnimations.IDLE).apply(state.idle, state.ageInTicks);
		if (state.moving) {
			this.keyframes.get(RedstoneCubeAnimations.WALK).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 20.0F);
		}
		this.keyframes.get(RedstoneCubeAnimations.ATTACK).apply(state.attack, state.ageInTicks);
    }

    public static final class State extends LivingEntityRenderState {
        public final AnimationState idle = new AnimationState();
        public final AnimationState attack = new AnimationState();
        public boolean moving;
        public float bigGlow, minorGlow, itemYaw;
        public final ItemStackRenderState item = new ItemStackRenderState();
    }
}
