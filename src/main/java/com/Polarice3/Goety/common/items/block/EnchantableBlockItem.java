package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.utils.OwnedItemData;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.PlinthBlock;
import com.Polarice3.Goety.common.blocks.ThroneBlock;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.config.MainConfig;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Consumer;

public class EnchantableBlockItem extends BlockItemBase {

    public EnchantableBlockItem(Block blockIn, Properties properties) {
        super(blockIn, properties.enchantable(25));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (stack.getItem() == ModBlocks.SCULK_DEVOURER.get().asItem()){
            return stack.getCount() == 1
                    && (enchantment.is(ModEnchantments.SOUL_EATER)
                    || enchantment.is(ModEnchantments.RADIUS));
        }
        if (stack.getItem() == ModBlocks.SCULK_CONVERTER.get().asItem()){
            return stack.getCount() == 1 && enchantment.is(ModEnchantments.POTENCY);
        }
        if (stack.getItem() == ModBlocks.SCULK_GROWER.get().asItem()){
            if (MainConfig.SculkGrowerPotency.get()){
                return stack.getCount() == 1 && (enchantment.is(ModEnchantments.POTENCY) || enchantment.is(ModEnchantments.RADIUS));
            } else {
                return stack.getCount() == 1 && enchantment.is(ModEnchantments.RADIUS);
            }
        }
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof PlinthBlock){
            return stack.getCount() == 1 && enchantment.is(ModEnchantments.RADIUS);
        }
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ThroneBlock) {
            return stack.getCount() == 1 && enchantment.is(ModEnchantments.ROYALTY);
        }
        return stack.getCount() == 1;
    }

    public int getMaxStackSize(ItemStack itemStack){
        return itemStack.isEnchanted() ? 1 : super.getMaxStackSize(itemStack);
    }

    public static void setOwner(@Nullable LivingEntity owner, ItemStack stack) {
        OwnedItemData.setOwner(owner, stack);
    }

    @Nullable
    public static UUID getOwnerID(ItemStack stack) {
        return OwnedItemData.getOwner(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flags) {
        OwnedItemData.appendField(OwnedItemData.read(stack), "owner_name", "tooltip.goety.arcaPlayer", tooltip);
        super.appendHoverText(stack, context, display, tooltip, flags);
    }
}
