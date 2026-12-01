package com.Polarice3.Goety.common.items.brew;

import net.minecraft.core.component.DataComponents;
import com.Polarice3.Goety.utils.BrewUtils;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class BrewArrowItem extends ArrowItem {
   public BrewArrowItem(Properties p_43354_) {
      super(p_43354_.component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.POTION_CONTENTS, true)));
   }


   public void appendHoverText(ItemStack p_43359_, TooltipContext context, TooltipDisplay display, Consumer<Component> p_43361_, TooltipFlag p_43362_) {
      BrewUtils.addBrewTooltip(p_43359_, p_43361_, 0.125F, context.tickRate());
   }
}