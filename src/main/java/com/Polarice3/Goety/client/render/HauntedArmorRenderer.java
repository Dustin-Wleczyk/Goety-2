package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntedArmorModel;
import com.Polarice3.Goety.client.render.model.HauntedArmorModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractHauntedArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemUseAnimation;

public class HauntedArmorRenderer extends HumanoidMobRenderer<AbstractHauntedArmor, State, HauntedArmorModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/haunted_armor.png");

    public HauntedArmorRenderer(EntityRendererProvider.Context context) {
        super(context, new HauntedArmorModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        HauntedArmorModel body = this.getModel();
        body.head.visible = body.body.visible = false;
        body.rightArm.visible = body.leftArm.visible = false;
        body.rightLeg.visible = body.leftLeg.visible = false;
        ArmorModelSet<HauntedArmorModel> armor = ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR,
                context.getModelSet(), HauntedArmorModel::new);
        this.addLayer(new HumanoidArmorLayer<>(this, armor, context.getEquipmentRenderer()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractHauntedArmor entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hauntedPose = entity.getArmPose();
    }

    @Override
    protected HumanoidModel.ArmPose getArmPose(AbstractHauntedArmor entity, HumanoidArm arm) {
        if (entity.getUsedItemHand().asArm(entity.getMainArm()) == arm && entity.getUseItemRemainingTicks() > 0
                && entity.getItemHeldByArm(arm).getUseAnimation() == ItemUseAnimation.BLOCK) {
            return HumanoidModel.ArmPose.BLOCK;
        }
        return HumanoidModel.ArmPose.EMPTY;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
