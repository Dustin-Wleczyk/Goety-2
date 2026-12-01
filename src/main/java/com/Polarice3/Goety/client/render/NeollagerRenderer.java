package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.Neollager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class NeollagerRenderer extends IllagerServantRenderer<Neollager, IllagerServantModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/neollager.png");
    private static final Identifier MAGIC = Goety.location("textures/entity/servants/illager/neollager_magic.png");

    public NeollagerRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerServantModel(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT)),
                new IllagerServantModel(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT_BABY)));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                var heldItem = state.getMainHandItemState();
                if (!heldItem.isEmpty()) {
                    poses.pushPose();
                    this.getParentModel().arms.translateAndRotate(poses);
                    poses.rotate(Axis.XP, 0.75F);
                    poses.scale(1.07F, 1.07F, 1.07F);
                    poses.translate(0.0F, 0.13F, -0.34F);
                    poses.rotate(Axis.XP, (float) Math.PI);
                    heldItem.submit(poses, queue, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    poses.popPose();
                }
            }
        });
    }

    @Override
    protected float getShadowRadius(State state) {
        return state.isBaby ? 0.25F : super.getShadowRadius(state);
    }

    @Override
    protected Identifier selectTexture(Neollager entity) {
        return entity.isMagic() ? MAGIC : TEXTURE;
    }
}
