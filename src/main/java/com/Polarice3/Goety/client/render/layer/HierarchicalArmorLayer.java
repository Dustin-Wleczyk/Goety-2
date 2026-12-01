package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.UndeadRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;

/**
 * Based on the custom armor layer by Alex and Bagu in BagusLib.
 */
public class HierarchicalArmorLayer<S extends HierarchicalArmorLayer.State, M extends EntityModel<? super S> & HierarchicalArmor>
        extends RenderLayer<S, M> {
    private final EquipmentLayerRenderer equipmentRenderer;
    private final Model<Unit> head;
    private final Model<Unit> chest;
    private final Model<Unit> rightArm;
    private final Model<Unit> leftArm;
    private final Model<Unit> waist;
    private final Model<Unit> rightLeg;
    private final Model<Unit> leftLeg;
    private final Model<Unit> rightBoot;
    private final Model<Unit> leftBoot;

    public HierarchicalArmorLayer(RenderLayerParent<S, M> renderer, EntityRendererProvider.Context context) {
        super(renderer);
        this.equipmentRenderer = context.getEquipmentRenderer();
        ArmorModelSet<HumanoidModel<?>> armor = ModelLayers.ZOMBIE_VILLAGER_ARMOR.map(id -> new HumanoidModel<>(context.bakeLayer(id)));
        this.head = asStandalone(armor.head().head);
        this.chest = asStandalone(armor.chest().body);
        this.rightArm = asStandalone(armor.chest().rightArm);
        this.leftArm = asStandalone(armor.chest().leftArm);
        this.waist = asStandalone(armor.legs().body);
        this.rightLeg = asStandalone(armor.legs().rightLeg);
        this.leftLeg = asStandalone(armor.legs().leftLeg);
        this.rightBoot = asStandalone(armor.feet().rightLeg);
        this.leftBoot = asStandalone(armor.feet().leftLeg);
    }

    private static Model<Unit> asStandalone(ModelPart part) {
        part.loadPose(PartPose.ZERO);
        return new Model.Simple(part, RenderTypes::armorCutoutNoCull);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        M parent = this.getParentModel();
        submitPiece(state.helmet, EquipmentSlot.HEAD, this.head, parent.headPartArmors(), parent::translateToHead, pose, collector, light, state);
        submitPiece(state.chestplate, EquipmentSlot.CHEST, this.chest, parent.bodyPartArmors(), parent::translateToChest, pose, collector, light, state);
        submitPiece(state.chestplate, EquipmentSlot.CHEST, this.rightArm, parent.rightHandArmors(), parent::translateToArms, pose, collector, light, state);
        submitPiece(state.chestplate, EquipmentSlot.CHEST, this.leftArm, parent.leftHandArmors(), parent::translateToArms, pose, collector, light, state);
        submitPiece(state.leggings, EquipmentSlot.LEGS, this.waist, parent.bodyPartArmors(), parent::translateToChest, pose, collector, light, state);
        submitPiece(state.leggings, EquipmentSlot.LEGS, this.rightLeg, parent.rightLegPartArmors(), parent::translateToLeg, pose, collector, light, state);
        submitPiece(state.leggings, EquipmentSlot.LEGS, this.leftLeg, parent.leftLegPartArmors(), parent::translateToLeg, pose, collector, light, state);
        submitPiece(state.boots, EquipmentSlot.FEET, this.rightBoot, parent.rightLegPartArmors(), parent::translateToLeg, pose, collector, light, state);
        submitPiece(state.boots, EquipmentSlot.FEET, this.leftBoot, parent.leftLegPartArmors(), parent::translateToLeg, pose, collector, light, state);
        if (!state.headDisplay.isEmpty()) {
            for (ModelPart anchor : parent.headPartArmors()) {
                pose.pushPose();
                parent.translateToHead(anchor, pose);
                if (state.banner) {
                    pose.translate(0.0F, -0.25F, 0.0F);
                    pose.rotateDegrees(Axis.YP, 180.0F);
                    pose.scale(0.625F, -0.625F, -0.625F);
                } else {
                    pose.rotateDegrees(Axis.XP, 180.0F);
                    pose.rotateDegrees(Axis.YP, 180.0F);
                    pose.scale(0.625F, 0.625F, 0.625F);
                }
                state.headDisplay.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                pose.popPose();
            }
        }
    }

    private void submitPiece(ItemStack stack, EquipmentSlot slot, Model<Unit> model, Iterable<ModelPart> anchors,
                             BiConsumer<ModelPart, PoseStack> transform, PoseStack pose, SubmitNodeCollector collector,
                             int light, S state) {
        if (stack.isEmpty()) {
            return;
        }
        var asset = stack.get(DataComponents.EQUIPPABLE).assetId().orElseThrow();
        LayerType type = slot == EquipmentSlot.LEGS ? LayerType.HUMANOID_LEGGINGS : LayerType.HUMANOID;
        for (ModelPart anchor : anchors) {
            pose.pushPose();
            transform.accept(anchor, pose);
            this.equipmentRenderer.renderLayers(type, asset, model, Unit.INSTANCE, stack, pose, collector, light, state.outlineColor);
            pose.popPose();
        }
    }

    public static class State extends UndeadRenderState {
        public ItemStack helmet = ItemStack.EMPTY;
        public ItemStack chestplate = ItemStack.EMPTY;
        public ItemStack leggings = ItemStack.EMPTY;
        public ItemStack boots = ItemStack.EMPTY;
        final ItemStackRenderState headDisplay = new ItemStackRenderState();
        boolean banner;

        public void captureArmor(LivingEntity entity, ItemModelResolver resolver) {
            this.helmet = captureArmor(entity, EquipmentSlot.HEAD);
            this.chestplate = captureArmor(entity, EquipmentSlot.CHEST);
            this.leggings = captureArmor(entity, EquipmentSlot.LEGS);
            this.boots = captureArmor(entity, EquipmentSlot.FEET);
            ItemStack headStack = entity.getItemBySlot(EquipmentSlot.HEAD);
            this.banner = headStack.is(ItemTags.BANNERS);
            this.headDisplay.clear();
            if (this.helmet.isEmpty() && !headStack.isEmpty()) {
                resolver.updateForLiving(this.headDisplay, headStack, ItemDisplayContext.HEAD, entity);
            }
        }

        private static ItemStack captureArmor(LivingEntity entity, EquipmentSlot slot) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!HumanoidArmorLayer.shouldRender(stack, slot)) {
                return ItemStack.EMPTY;
            }
            ItemStack copy = stack.copy();
            if (!MobsConfig.HierarchicalArmorTrim.get()) {
                copy.remove(DataComponents.TRIM);
            }
            return copy;
        }
    }
}
