package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.ZPiglinBandsLayer;
import com.Polarice3.Goety.client.render.model.ZPiglinModel;
import com.Polarice3.Goety.client.render.model.ZPiglinModel.State;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinBruteServant;
import com.Polarice3.Goety.common.entities.neutral.ZPiglinServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class ZPiglinRenderer extends HumanoidMobRenderer<ZPiglinServant, AvatarRenderState, ZPiglinModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/zpiglin_servant.png");
    private static final Identifier BRUTE = Goety.location("textures/entity/servants/zombie/zpiglin_brute_servant.png");

    public ZPiglinRenderer(EntityRendererProvider.Context context) {
        this(context, new ZPiglinModel(context.bakeLayer(ModModelLayer.ZPIGLIN_SERVANT)));
    }

    private ZPiglinRenderer(EntityRendererProvider.Context context, ZPiglinModel model) {
        super(context, model, model, 0.5F, new CustomHeadLayer.Transforms(0.0F, 0.0F, 1.0019531F));
        model.rightEar.visible = false;
        this.addLayer(new HumanoidArmorLayer<>(this,
                ArmorModelSet.bake(ModelLayers.ZOMBIFIED_PIGLIN_ARMOR, context.getModelSet(), HumanoidModel<AvatarRenderState>::new),
                context.getEquipmentRenderer()));
        this.addLayer(new ZPiglinBandsLayer(this, context.getModelSet()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ZPiglinServant entity, AvatarRenderState avatar, float partialTick) {
        super.extractRenderState(entity, avatar, partialTick);
        State state = (State) avatar;
        state.aggressive = entity.isAggressive();
        state.brute = entity instanceof ZPiglinBruteServant;
        state.bands = entity.getTrueOwner() instanceof Player && MobsConfig.ZPiglinServantTexture.get();
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState avatar) {
        return ((State) avatar).brute ? BRUTE : TEXTURE;
    }
}
