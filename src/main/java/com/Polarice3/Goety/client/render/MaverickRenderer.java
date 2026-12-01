package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MaverickModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.hostile.cultists.Maverick;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;

public class MaverickRenderer extends CultistRenderer<Maverick> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/maverick.png");

    public MaverickRenderer(EntityRendererProvider.Context context) {
        super(context, new MaverickModel(context.bakeLayer(ModModelLayer.MAVERICK)), true, true);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addHeldItems(false);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ORIGINAL;
    }
}
