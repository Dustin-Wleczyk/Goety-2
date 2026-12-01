package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import top.theillusivec4.curios.api.SlotContext;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class PendantOfHungerItem extends SingleStackItem {

    public PendantOfHungerItem(Properties properties) {
        super(properties);
    }
    private static final String ROTTEN_FLESH = "Rotten Flesh Count";

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        if (holder instanceof Player && !isBarVisible(stack)) {
            setRottenFlesh(stack, 0);
        }
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (getRottenFleshAmount(stack) < ItemConfig.PendantOfHungerLimit.get()) {
            ItemStack food = ItemHelper.findItem(player, Items.ROTTEN_FLESH);
            if (!food.isEmpty()) {
                setRottenFlesh(stack, getRottenFleshAmount(stack) + 1);
                food.shrink(1);
            }
        }
        if (getRottenFleshAmount(stack) > 0 && MobUtil.validNonLich(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0, false, false));
            if (player.getFoodData().needsFood()) {
                ItemStack food = new ItemStack(Items.ROTTEN_FLESH);
                var consumable = food.get(DataComponents.CONSUMABLE);
                if (consumable != null) {
                    consumable.onConsume(level, player, food);
                    setRottenFlesh(stack, getRottenFleshAmount(stack) - 1);
                }
            }
        }
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        setRottenFlesh(stack, 0);
    }

    private static void setRottenFlesh(ItemStack stack, int amount) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(ROTTEN_FLESH, Math.max(0, amount)));
    }

    public int getRottenFleshAmount(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(ROTTEN_FLESH, 0);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    public int getBarColor(ItemStack stack) {
        float f = Math.max(0.0F, (float) (1.0F - amountColor(stack))/2.0F);
        return Mth.hsvToRgb(1.0F, f, f);
    }

    public double amountColor(ItemStack stack) {
        return 1.0D - (getRottenFleshAmount(stack) / (double) Math.max(1, ItemConfig.PendantOfHungerLimit.get()));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(ROTTEN_FLESH);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(getRottenFleshAmount(stack) * 13.0F / Math.max(1, ItemConfig.PendantOfHungerLimit.get()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("info.goety.hunger_pendent.amount", getRottenFleshAmount(stack)));
    }
}
