package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

public class BoneShardRenderer<T extends AbstractArrow> extends ArrowItemRenderer<T> {
    public BoneShardRenderer(EntityRendererProvider.Context context) {
        super(context, entity -> new ItemStack(ModItems.BONE_SHARD.get()), 1.0F, false, 0);
    }
}
