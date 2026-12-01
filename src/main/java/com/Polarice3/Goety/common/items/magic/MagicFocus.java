package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class MagicFocus extends Item implements IFocus {
    public ISpell spell;
    public int soulCost;

    protected static @Nullable CompoundTag readFocusData(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    protected static void writeFocusData(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, tag.isEmpty() ? null : CustomData.of(tag));
    }

    public MagicFocus(Properties properties, ISpell spell) {
        super(properties
                .rarity(Rarity.UNCOMMON)
                .enchantable(1)
                .stacksTo(1)
        );
        this.spell = spell;
        this.soulCost = spell.defaultSoulCost();
    }

    public boolean isEnchantable(ItemStack pStack) {
        return pStack.getCount() == 1;
    }

    public int getEnchantmentValue(ItemStack stack) {
        return 1;
    }

    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (stack.getItem() instanceof MagicFocus magicFocus){
            if (magicFocus.getSpell() != null){
                if (!magicFocus.getSpell().acceptedEnchantments().isEmpty()){
                    return magicFocus.getSpell().acceptedEnchantments().stream().anyMatch(enchantment::is);
                }
            }
        }
        return false;
    }

    public ISpell getSpell(){
        return this.spell;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (soulCost != 0) {
            tooltip.accept(Component.translatable("info.goety.focus.cost", soulCost));
        } else {
            tooltip.accept(Component.translatable("info.goety.focus.cost", 0));
        }
        tooltip.accept(Component.translatable("info.goety.focus.spellType", spell.getSpellType().getName()));
        tooltip.accept(Component.translatable("item.goety.focus.info").withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.UNDERLINE));
        ItemHelper.addOnShift(tooltip, () -> addInformationAfterShift(tooltip));
    }

    public void addInformationAfterShift(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable(this.getDescriptionId() + ".info").withStyle(ChatFormatting.GRAY));
    }

}
