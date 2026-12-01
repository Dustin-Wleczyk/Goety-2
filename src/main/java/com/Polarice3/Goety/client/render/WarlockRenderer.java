package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WarlockModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.hostile.cultists.Warlock;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.Polarice3.Goety.client.render.layer.CroneItemLayer;

public class WarlockRenderer extends CultistRenderer<Warlock> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/warlock.png");

    public WarlockRenderer(EntityRendererProvider.Context context) {
        super(context, new WarlockModel(context.bakeLayer(ModModelLayer.WARLOCK)), true, false);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addLayer(new CroneItemLayer(this));
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ORIGINAL;
    }
}
