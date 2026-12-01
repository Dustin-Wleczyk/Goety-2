package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntedArmorStandArmorModel;
import com.Polarice3.Goety.client.render.model.HauntedArmorStandModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.jspecify.annotations.Nullable;

public class HauntedArmorStandRenderer<T extends ArmorStand>
        extends LivingEntityRenderer<T, ArmorStandRenderState, HauntedArmorStandModel> {
    public static final Identifier LOCATION = Goety.location("textures/entity/haunted_armor_stand.png");

    public HauntedArmorStandRenderer(EntityRendererProvider.Context context) {
        super(context, new HauntedArmorStandModel(context.bakeLayer(ModModelLayer.HAUNTED_ARMOR_STAND)), 0.0F);
        this.addLayer(new HumanoidArmorLayer<>(this, HauntedArmorStandArmorModel.bake(context), context.getEquipmentRenderer()));
        this.addLayer(new ItemInHandLayer<>(this));
        this.addLayer(new WingsLayer<>(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    @Override
    public ArmorStandRenderState createRenderState() {
        return new ArmorStandRenderState();
    }

    @Override
    public void extractRenderState(T entity, ArmorStandRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.yRot = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        state.isMarker = entity.isMarker();
        state.showArms = entity.showArms();
        state.showBasePlate = entity.showBasePlate();
        state.bodyPose = entity.getBodyPose();
        state.headPose = entity.getHeadPose();
        state.leftArmPose = entity.getLeftArmPose();
        state.rightArmPose = entity.getRightArmPose();
        state.leftLegPose = entity.getLeftLegPose();
        state.rightLegPose = entity.getRightLegPose();
        state.wiggle = (float) (entity.level().getGameTime() - entity.lastHit) + partialTicks;
    }

    @Override
    public Identifier getTextureLocation(ArmorStandRenderState state) {
        return LOCATION;
    }

    @Override
    protected void setupRotations(ArmorStandRenderState state, PoseStack pose, float yaw, float scale) {
        pose.rotateDegrees(Axis.YP, 180.0F - yaw);
        if (state.wiggle < 5.0F) {
            pose.rotateDegrees(Axis.YP, Mth.sin(state.wiggle / 1.5F * Mth.PI) * 3.0F);
        }
    }

    @Override
    protected boolean shouldShowName(T entity, double distanceToCameraSq) {
        float distance = entity.isCrouching() ? 32.0F : 64.0F;
        return distanceToCameraSq < distance * distance && entity.isCustomNameVisible();
    }

    @Override
    protected @Nullable RenderType getRenderType(ArmorStandRenderState state, boolean bodyVisible, boolean transparent, boolean glowing) {
        if (!state.isMarker) {
            return super.getRenderType(state, bodyVisible, transparent, glowing);
        }
        if (transparent) {
            return RenderTypes.entityTranslucent(LOCATION, false);
        }
        return bodyVisible ? RenderTypes.entityCutout(LOCATION, false) : null;
    }
}
