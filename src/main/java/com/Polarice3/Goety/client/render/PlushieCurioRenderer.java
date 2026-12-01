package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.block.ModBlockLayer;
import com.Polarice3.Goety.client.render.item.PlushieItemRenderer;
import com.Polarice3.Goety.client.render.model.PlushieModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class PlushieCurioRenderer implements ICurioRenderer {
    private final PlushieItemRenderer plushie = new PlushieItemRenderer(
            new PlushieModel(CuriosRenderer.bakeLayer(ModBlockLayer.PLUSHIE)), false);

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector,
            int light, S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yaw, float pitch) {
        if (parent.getModel() instanceof HeadedModel model && !stack.isEmpty()) {
            poses.pushPose();
            parent.getModel().root().translateAndRotate(poses);
            model.translateToHead(poses);
            float scale = 1.875F;
            poses.scale(scale, -scale, -scale);
            poses.translate(-0.5D, 0.255D, -0.5D);
            this.plushie.submit(this.plushie.extractArgument(stack), poses, collector,
                    light, OverlayTexture.NO_OVERLAY, stack.hasFoil(), state.outlineColor);
            poses.popPose();
        }
    }
}
