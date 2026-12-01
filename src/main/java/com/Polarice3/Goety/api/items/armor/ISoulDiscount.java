package com.Polarice3.Goety.api.items.armor;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.item.ItemStack;

public interface ISoulDiscount {

    @Deprecated
    default int getSoulDiscount(EquipmentSlot equipmentSlot) {
        return 0;
    }

    default int getSoulDiscount(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        return 0;
    }

    default Component soulDiscountTooltip(ItemStack itemStack){
        EquipmentSlot slot = ItemHelper.armorSlot(itemStack);
        int discount = slot == null ? 0 : this.getSoulDiscount(slot, itemStack);
        if (discount > 0) {
            return Component.literal(String.valueOf(discount)).append("% ").append(Component.translatable("info.goety.armor.discount")).withStyle(ChatFormatting.DARK_AQUA);
        } else {
            return Component.empty();
        }
    }
}
