package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.MountaineerModel;
import com.Polarice3.Goety.common.entities.ally.illager.MountaineerServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class MountaineerServantRenderer<T extends MountaineerServant> extends IllagerServantRenderer<T, MountaineerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/mountaineer.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/illager/mountaineer_original.png");

    public MountaineerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new MountaineerModel(context.bakeLayer(ModModelLayer.MOUNTAINEER)));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    protected Identifier selectTexture(T entity) {
        return entity.isHostile() || !MobsConfig.MountaineerServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}
