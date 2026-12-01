package com.Polarice3.Goety.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class ItemBase extends Item {
    public ItemBase(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        ChatFormatting main = ChatFormatting.DARK_PURPLE;
        ChatFormatting secondary = ChatFormatting.BLUE;

        if (stack.getItem() instanceof ItemBase) {
            if (stack.is(ModItems.REPAIR_PUTTY.get())) {
                tooltip.accept(Component.translatable("info.goety.repair_putty").withStyle(main));
            }
            if (stack.is(ModItems.OMINOUS_SADDLE.get())) {
                tooltip.accept(Component.translatable("info.goety.ominous_saddle").withStyle(main));
            }
            if (stack.is(ModItems.VOID_KEY.get())) {
                tooltip.accept(Component.translatable("info.goety.void_key").withStyle(main));
            }
            if (stack.is(ModItems.VOID_SHARD.get())) {
                tooltip.accept(Component.translatable("info.goety.void_shard").withStyle(main));
            }
        }
    }
}
