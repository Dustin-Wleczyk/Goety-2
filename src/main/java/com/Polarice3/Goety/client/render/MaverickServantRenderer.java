package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MaverickServantModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.MaverickServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.Polarice3.Goety.config.MobsConfig;

public class MaverickServantRenderer<T extends MaverickServant> extends CultistRenderer<T> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/maverick.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/cultist/maverick.png");

    public MaverickServantRenderer(EntityRendererProvider.Context context) {
        super(context, new MaverickServantModel(context.bakeLayer(ModModelLayer.MAVERICK)), false, true);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addHeldItems(false);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.isHostile() || !MobsConfig.MaverickServantTexture.get() ? ORIGINAL : SERVANT;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
