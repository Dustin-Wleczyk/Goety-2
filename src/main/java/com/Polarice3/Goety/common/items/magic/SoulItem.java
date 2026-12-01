package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.items.magic.ISoulContainer;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SoulItem extends Item implements ISoulContainer {

    public SoulItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void onCraftedBy(ItemStack pStack, Player pPlayer) {
        ISoulContainer.setSoulsAmount(pStack, 0);
        super.onCraftedBy(pStack, pPlayer);
    }

    @Override
    public InteractionResult use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        ItemStack itemInHand = pPlayer.getItemInHand(pUsedHand);
        int soulCount = ISoulContainer.currentSouls(itemInHand);
        if (soulCount > 0) {
            if (SEHelper.getSoulsContainer(pPlayer)) {
                if (pLevel.isClientSide()) {
                    pLevel.playSound(pPlayer, pPlayer.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 0.5F, 1.0F);
                    return InteractionResult.CONSUME;
                } else {
                    SEHelper.increaseSouls(pPlayer, soulCount);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (ISoulContainer.hasSoulData(stack)) {
            int soulCounts = ISoulContainer.currentSouls(stack);
            tooltip.accept(Component.translatable("info.goety.item.souls", soulCounts));
        }
    }
}
