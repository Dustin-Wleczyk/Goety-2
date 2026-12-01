package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import com.Polarice3.Goety.client.render.ModModelLayer;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

public class VillagerArmorModel<S extends HumanoidRenderState> extends HumanoidModel<S> {

    public VillagerArmorModel(ModelPart p_170677_) {
        super(p_170677_);
    }

    private VillagerArmorModel(ModelPart root, EquipmentSlot slot) {
        this(root);
        this.head.visible = slot == EquipmentSlot.HEAD;
        this.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
        this.leftArm.visible = this.rightArm.visible = slot == EquipmentSlot.CHEST;
        this.leftLeg.visible = this.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    public static <S extends HumanoidRenderState> ArmorModelSet<VillagerArmorModel<S>> bake(EntityRendererProvider.Context context) {
        return new ArmorModelSet<>(
                new VillagerArmorModel<>(context.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER), EquipmentSlot.HEAD),
                new VillagerArmorModel<>(context.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER), EquipmentSlot.CHEST),
                new VillagerArmorModel<>(context.bakeLayer(ModModelLayer.VILLAGER_ARMOR_INNER), EquipmentSlot.LEGS),
                new VillagerArmorModel<>(context.bakeLayer(ModModelLayer.VILLAGER_ARMOR_OUTER), EquipmentSlot.FEET));
    }

    public static LayerDefinition createArmorLayer(CubeDeformation p_171094_) {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(p_171094_, 0.0F);
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 8.0F, 8.0F, p_171094_), PartPose.ZERO);
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, p_171094_.extend(0.1F)), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, p_171094_.extend(0.1F)), PartPose.offset(-2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, p_171094_.extend(0.1F)), PartPose.offset(2.0F, 12.0F, 0.0F));
        partdefinition.getChild("head").getChild("hat").addOrReplaceChild("hat_rim", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    public static LayerDefinition createOuterArmorLayer() {
        return createArmorLayer(new CubeDeformation(1.0F));
    }

    public static LayerDefinition createInnerArmorLayer() {
        return createArmorLayer(new CubeDeformation(0.5F));
    }
}
