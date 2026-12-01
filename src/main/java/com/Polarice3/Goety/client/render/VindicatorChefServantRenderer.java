package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.VindicatorChefModel;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.VindicatorChefServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class VindicatorChefServantRenderer<T extends VindicatorChefServant> extends IllagerServantRenderer<T, VindicatorChefModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/vindicator_chef.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/illager/vindicator_chef_original.png");

    public VindicatorChefServantRenderer(EntityRendererProvider.Context context) {
        super(context, new VindicatorChefModel(context.bakeLayer(ModModelLayer.VINDICATOR_CHEF)));
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.showHandItems) {
                    super.submit(poses, queue, light, state, yaw, pitch);
                }
            }
        });
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.showHandItems = entity.isAggressive() || entity.isUsingFurnace();
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        state.showChefHat = head.isEmpty() || head.is(ItemTags.BANNERS);
        if (state.rightHandItemStack.is(ItemTags.AXES)) {
            state.rightHandItemStack = new ItemStack(ModItems.COOKING_LADLE.get());
            this.itemModelResolver.updateForLiving(state.rightHandItemState, state.rightHandItemStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
        }
        if (state.leftHandItemStack.is(ItemTags.AXES)) {
            state.leftHandItemStack = new ItemStack(ModItems.COOKING_LADLE.get());
            this.itemModelResolver.updateForLiving(state.leftHandItemState, state.leftHandItemStack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, entity);
        }
    }

    @Override
    protected Identifier selectTexture(T entity) {
        return entity.isHostile() || !MobsConfig.VindicatorServantTexture.get() ? ORIGINAL : TEXTURE;
    }
}
