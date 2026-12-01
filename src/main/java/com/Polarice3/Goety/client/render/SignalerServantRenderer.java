package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.State;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.UsePose;
import com.Polarice3.Goety.common.entities.ally.illager.SignalerServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SignalerServantRenderer<T extends SignalerServant> extends IllagerServantRenderer<T, IllagerServantModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/signaler.png");

    public SignalerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerServantModel(context.bakeLayer(ModModelLayer.ILLAGER_SERVANT)));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this) {
            @Override
            protected void submitArmWithItem(State state, ItemStackRenderState item, ItemStack stack, HumanoidArm arm,
                                             PoseStack poses, SubmitNodeCollector queue, int light) {
                if (state.spyglass.isEmpty() || state.useItemHand.asArm(state.mainArm) != arm) {
                    super.submitArmWithItem(state, item, stack, arm, poses, queue, light);
                    return;
                }
                poses.pushPose();
                ModelPart head = this.getParentModel().getHead();
                float originalPitch = head.xRot;
                head.xRot = Mth.clamp(originalPitch, -(float) Math.PI / 6.0F, (float) Math.PI / 2.0F);
                head.translateAndRotate(poses);
                head.xRot = originalPitch;
                CustomHeadLayer.translateToHead(poses, CustomHeadLayer.Transforms.DEFAULT);
                poses.translate((arm == HumanoidArm.LEFT ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
                state.spyglass.submit(poses, queue, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                poses.popPose();
            }
        });
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.spyglass.clear();
        if (state.usePose == UsePose.SPYGLASS) {
            this.itemModelResolver.updateForLiving(state.spyglass, entity.getUseItem(), ItemDisplayContext.HEAD, entity);
        }
    }

    @Override
    protected Identifier selectTexture(T entity) {
        return TEXTURE;
    }
}
