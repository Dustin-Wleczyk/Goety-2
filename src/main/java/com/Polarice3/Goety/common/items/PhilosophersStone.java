package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;


import javax.annotation.Nullable;

public class PhilosophersStone extends Item implements ISoulRepair {
    public PhilosophersStone(Properties properties) {
        super(properties.durability(64).repairable(Items.CRYING_OBSIDIAN));
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        ItemStackTemplate template = ItemHelper.copyIngredient(instance, 1);
        if (template == null) {
            return null;
        }
        ItemStack remainder = template.create();
        if (!remainder.isDamageableItem() || remainder.getDamageValue() >= remainder.getMaxDamage()) {
            return null;
        }
        remainder.setDamageValue(remainder.getDamageValue() + 1);
        return ItemStackTemplate.fromNonEmptyStack(remainder);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && slotChanged;
    }

}
