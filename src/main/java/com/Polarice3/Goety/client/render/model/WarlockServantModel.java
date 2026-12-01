package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.common.entities.ally.illager.cultist.WarlockServant;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class WarlockServantModel extends CultistServantModel {

	public WarlockServantModel(ModelPart root) {
		super(root);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		this.hat.visible = true;
		this.nose.setPos(0.0F, -2.0F, 0.0F);
		float f = 0.01F * (float)(state.entityId % 10);
		this.nose.xRot = Mth.sin((float)state.tick * f) * 4.5F * ((float)Math.PI / 180F);
		this.nose.yRot = 0.0F;
		this.nose.zRot = Mth.cos((float)state.tick * f) * 2.5F * ((float)Math.PI / 180F);
	}

}