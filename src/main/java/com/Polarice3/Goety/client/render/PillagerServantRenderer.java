package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.common.entities.ally.illager.PillagerServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class PillagerServantRenderer<T extends PillagerServant> extends IllagerServantRenderer<T, IllagerServantModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/pillager.png");
    private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/illager/pillager.png");

    public PillagerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerServantModel(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT)));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    protected Identifier selectTexture(T entity) {
        return entity.isHostile() || !MobsConfig.PillagerServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}
