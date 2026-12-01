package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.IceBouquet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class IceBouquetRenderer extends GroundEffectRenderer<IceBouquet> {
    public IceBouquetRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Identifier texture(IceBouquet entity) {
        return entity.getResourceLocation();
    }

    @Override
    public void extractRenderState(IceBouquet entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        float width = state.progress > 0.9F ? (1.0F - state.progress) / 0.1F : 1.0F;
        state.width = (entity.getAnimation() < 13 ? 0.5F : width) * 0.8F;
        state.height = 1.25F;
    }
}
