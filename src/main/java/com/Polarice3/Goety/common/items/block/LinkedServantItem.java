package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.LinkedServantData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

abstract class LinkedServantItem extends BlockItemBase {
    private final String linkKey;

    protected LinkedServantItem(Block block, Properties properties, String linkKey) {
        super(block, properties);
        this.linkKey = linkKey;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        var dead = LinkedServantData.read(stack, this.linkKey).stream()
                .filter(id -> EntityFinder.getEntityByUuiD(level, id) instanceof LivingEntity servant && servant.isDeadOrDying())
                .toList();
        if (!dead.isEmpty()) {
            LinkedServantData.update(stack, this.linkKey, ids -> ids.removeAll(dead));
        }
        super.inventoryTick(stack, level, holder, slot);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !LinkedServantData.read(stack, this.linkKey).isEmpty();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() || player.isCrouching()) {
            if (!level.isClientSide()) {
                LinkedServantData.update(player.getItemInHand(hand), this.linkKey, Collection::clear);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
