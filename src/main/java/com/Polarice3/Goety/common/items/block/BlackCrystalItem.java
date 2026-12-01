package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;


public class BlackCrystalItem extends BlockItemBase {

    public BlackCrystalItem(Properties properties) {
        super(ModBlocks.BLACK_CRYSTAL.get(), properties.enchantable(25));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.getCount() == 1
                && (enchantment.is(ModEnchantments.SOUL_EATER)
                || enchantment.is(ModEnchantments.RADIUS));
    }

    public int getMaxStackSize(ItemStack itemStack){
        return itemStack.isEnchanted() ? 1 : super.getMaxStackSize(itemStack);
    }

}
