package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.WandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class WandClientExtensions implements IClientItemExtensions {
    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        var extensions = new WandClientExtensions();
        for (var holder : ModItems.ITEMS.getEntries()) {
            if (holder.get() instanceof IWand) {
                event.registerItem(extensions, holder.get());
            }
        }
    }

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
        if (!itemStack.isEmpty() && itemStack.getItem() instanceof IWand) {
            if (entityLiving.getUsedItemHand() == hand && entityLiving.getUseItemRemainingTicks() > 0) {
                ISpell spell = WandUtil.getSpell(entityLiving);
                if (spell != null){
                    return spell.getPose(entityLiving, itemStack, WandUtil.getStats(entityLiving, spell));
                }
            }
        }
        return HumanoidModel.ArmPose.EMPTY;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, PlayerRenderState state, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        var avatar = state.avatarRenderState;
        var firstPerson = state.firstPersonHandsAndItems;
        InteractionHand hand = avatar != null && arm == avatar.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (avatar != null && avatar.isUsingItem && avatar.useItemHand == hand) {
            applyItemArmTransform(poseStack, arm, equipProcess);
            poseStack.translate((double)((float)i * -0.2785682F), (double)0.18344387F, (double)0.15731531F);
            poseStack.rotateDegrees(Axis.XP, -13.935F);
            poseStack.rotateDegrees(Axis.YP, (float)i * 35.3F);
            poseStack.rotateDegrees(Axis.ZP, (float)i * -9.785F);
            int duration = hand == InteractionHand.MAIN_HAND ? firstPerson.mainHandUseDuration : firstPerson.offHandUseDuration;
            float f8 = duration - (firstPerson.useItemRemainingTicks - partialTick + 1.0F);
            float f12 = f8 / 20.0F;
            f12 = (f12 * f12 + f12 * 2.0F) / 3.0F;
            if (f12 > 1.0F) {
                f12 = 1.0F;
            }

            if (f12 > 0.1F) {
                float f15 = Mth.sin((f8 - 0.1F) * 1.3F);
                float f18 = f12 - 0.1F;
                float f20 = f15 * f18;
                poseStack.translate((double)(f20 * 0.0F), (double)(f20 * 0.004F), (double)(f20 * 0.0F));
            }

            poseStack.translate((double)(f12 * 0.0F), (double)(f12 * 0.0F), (double)(f12 * 0.04F));
            poseStack.scale(1.0F, 1.0F, 1.0F + f12 * 0.2F);
            poseStack.rotateDegrees(Axis.YN, (float)i * 45.0F);
        } else {
            float f5 = -0.4F * Mth.sin(Mth.sqrt(swingProcess) * (float)Math.PI);
            float f6 = 0.2F * Mth.sin(Mth.sqrt(swingProcess) * ((float)Math.PI * 2F));
            float f10 = -0.2F * Mth.sin(swingProcess * (float)Math.PI);
            poseStack.translate((double)((float)i * f5), (double)f6, (double)f10);
            this.applyItemArmTransform(poseStack, arm, equipProcess);
            this.applyItemArmAttackTransform(poseStack, arm, swingProcess);
        }
        return true;
    }

    private void applyItemArmTransform(PoseStack poseStack, HumanoidArm arm, float equipProcess) {
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate((double)((float)i * 0.56F), (double)(-0.52F + equipProcess * -0.6F), (double)-0.72F);
    }

    private void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm humanoidArm, float swingProcess) {
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        float f = Mth.sin(swingProcess * swingProcess * (float)Math.PI);
        poseStack.rotateDegrees(Axis.YP, (float)i * (45.0F + f * -20.0F));
        float f1 = Mth.sin(Mth.sqrt(swingProcess) * (float)Math.PI);
        poseStack.rotateDegrees(Axis.ZP, (float)i * f1 * -20.0F);
        poseStack.rotateDegrees(Axis.XP, f1 * -80.0F);
        poseStack.rotateDegrees(Axis.YP, (float)i * -45.0F);
    }
}
