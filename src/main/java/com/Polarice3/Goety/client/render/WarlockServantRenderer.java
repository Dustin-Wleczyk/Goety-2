package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WarlockServantModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.WarlockServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.Polarice3.Goety.client.render.layer.CroneItemLayer;
import com.Polarice3.Goety.config.MobsConfig;

public class WarlockServantRenderer extends CultistRenderer<WarlockServant> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/warlock.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/cultist/warlock.png");

    public WarlockServantRenderer(EntityRendererProvider.Context context) {
        super(context, new WarlockServantModel(context.bakeLayer(ModModelLayer.WARLOCK)), false, false);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addLayer(new CroneItemLayer(this));
    }

    @Override
    public void extractRenderState(WarlockServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.isHostile() || !MobsConfig.WarlockServantTexture.get() ? ORIGINAL : SERVANT;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
