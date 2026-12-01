package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SpecterModel;
import com.Polarice3.Goety.client.render.model.SpecterModel.State;
import com.Polarice3.Goety.common.entities.neutral.Specter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class SpecterRenderer<T extends Specter> extends MobRenderer<T, State, SpecterModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/specter/specter.png");
    private static final Identifier BANDS = Goety.location("textures/entity/specter/specter_servant_bands.png");

    public SpecterRenderer(EntityRendererProvider.Context context) {
        super(context, new SpecterModel(context.bakeLayer(ModModelLayer.SPECTER)), 0.0F);
        SpecterModel bandsModel = new SpecterModel(context.bakeLayer(ModModelLayer.SPECTER));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.showBands) {
                    coloredCutoutModelCopyLayerRender(bandsModel, BANDS, poses, queue, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.showBands = !entity.isHostile();
        state.swing = entity.getSwingAnimation(partialTicks);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
