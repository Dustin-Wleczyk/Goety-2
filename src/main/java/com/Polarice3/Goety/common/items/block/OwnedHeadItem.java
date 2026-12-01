package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.utils.OwnedItemData;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public abstract class OwnedHeadItem extends StandingAndWallBlockItem {
    protected OwnedHeadItem(Block standing, Block wall, Properties properties) {
        super(standing, wall, Direction.DOWN, properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getOwnerID(stack) != null;
    }

    public static void setOwner(@Nullable LivingEntity owner, ItemStack stack) {
        OwnedItemData.setOwner(owner, stack);
    }

    public static void setCustomName(String name, ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString("mod_custom_name", name));
    }

    @Nullable
    public static String getCustomName(ItemStack stack) {
        return OwnedItemData.read(stack).getString("mod_custom_name").orElse(null);
    }

    @Nullable
    public static UUID getOwnerID(ItemStack stack) {
        return OwnedItemData.getOwner(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flags) {
        var tag = OwnedItemData.read(stack);
        OwnedItemData.appendField(tag, "owner_name", "tooltip.goety.arcaPlayer", tooltip);
        OwnedItemData.appendField(tag, "mod_custom_name", "tooltip.goety.customName", tooltip);
        super.appendHoverText(stack, context, display, tooltip, flags);
    }
}
