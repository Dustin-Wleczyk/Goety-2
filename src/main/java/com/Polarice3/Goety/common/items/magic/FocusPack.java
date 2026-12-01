package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.client.inventory.container.FocusPackContainer;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;

public class FocusPack extends FocusBag {
    public FocusPack(Properties properties) {
        super(properties);
    }

    @Nonnull
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        if (!worldIn.isClientSide()) {
            SimpleMenuProvider provider = new SimpleMenuProvider(
                    (id, inventory, player) -> new FocusPackContainer(id, inventory, FocusBagItemHandler.get(itemstack), itemstack), getName(itemstack));
            ((ServerPlayer) playerIn).openMenu(provider, (buffer) -> {});
        }
        return InteractionResult.SUCCESS;
    }

}
