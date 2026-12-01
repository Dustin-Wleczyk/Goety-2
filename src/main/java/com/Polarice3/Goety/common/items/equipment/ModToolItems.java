package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@EventBusSubscriber(modid = Goety.MOD_ID)
public final class ModToolItems {
    private ModToolItems() {
    }

    private abstract static class DarkToolItem extends Item implements IPersist {
        protected DarkToolItem(Properties properties) {
            super(properties);
        }

        @Override
        public boolean isBarVisible(ItemStack stack) {
            return this.isDamaged(stack);
        }

        @Override
        public int getBarColor(ItemStack stack) {
            return this.isBroken(stack) ? 0x800000 : super.getBarColor(stack);
        }

        @Override
        public int getBarWidth(ItemStack stack) {
            return this.isBroken(stack) ? 13 : super.getBarWidth(stack);
        }

        @Override
        public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity,
                                                       Consumer<ItemStack> onBroken) {
            if (ItemConfig.DarkToolsPersist.get() && stack.getDamageValue() + amount >= stack.getMaxDamage()) {
                if (stack.getDamageValue() != stack.getMaxDamage() - 1) {
                    stack.setDamageValue(stack.getMaxDamage() - 1);
                    onBroken.accept(stack);
                }
                return 0;
            }
            return amount;
        }

        @Override
        public boolean isBroken(ItemStack stack) {
            return ItemConfig.DarkToolsPersist.get() && IPersist.super.isBroken(stack);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            return this.isBroken(stack) ? 1.0F : super.getDestroySpeed(stack, state);
        }

        @Override
        public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
            return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && slotChanged;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            if (this.isBroken(stack)) {
                tooltip.accept(Component.translatable("info.goety.armor.broken").withStyle(ChatFormatting.DARK_RED));
            }
        }
    }

    @SubscribeEvent
    public static void suppressBrokenToolModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof IPersist tool
                && (stack.getItem() instanceof DarkToolItem || stack.getItem() instanceof HarvestingBladeItem || stack.getItem() instanceof PhilosophersMaceItem)
                && tool.isBroken(stack)) {
            event.removeIf(entry -> true);
        }
    }

    public static final class DarkSwordItem extends DarkToolItem {
        public DarkSwordItem(Properties properties) {
            super(properties.sword(ModTiers.DARK.material(), 3.0F, -2.4F));
        }
    }

    public static final class DarkShovelItem extends DarkToolItem {
        public DarkShovelItem(Properties properties) {
            super(properties.shovel(ModTiers.DARK.material(), 1.5F, -3.0F));
        }
    }

    public static final class DarkPickaxeItem extends DarkToolItem {
        public DarkPickaxeItem(Properties properties) {
            super(properties.pickaxe(ModTiers.DARK.material(), 1.0F, -2.8F));
        }
    }

    public static final class DarkAxeItem extends DarkToolItem {
        public DarkAxeItem(Properties properties) {
            super(properties.axe(ModTiers.DARK.material(), 5.0F, -3.0F));
        }
    }

    public static final class DarkHoeItem extends DarkToolItem {
        public DarkHoeItem(Properties properties) {
            super(properties.hoe(ModTiers.DARK.material(), -3.0F, 0.0F));
        }
    }
}
