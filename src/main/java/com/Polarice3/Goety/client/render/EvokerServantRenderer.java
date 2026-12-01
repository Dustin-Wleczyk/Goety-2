package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.EvokerServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class EvokerServantRenderer<T extends EvokerServant> extends IllagerServantRenderer<T, IllagerServantModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/evoker.png");
    private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/illager/evoker.png");

    public EvokerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerServantModel(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT)));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.showHandItems) {
                    super.submit(poses, queue, light, state, yaw, pitch);
                }
            }
        });
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.showHandItems = entity.isAggressive();
    }

    @Override
    protected Identifier selectTexture(T entity) {
        return entity.isHostile() || !MobsConfig.EvokerServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}
