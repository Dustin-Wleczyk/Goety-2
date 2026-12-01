package com.Polarice3.Goety.api.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.extensions.IBlockExtension;


public interface IEnchanteableBlock extends EntityBlock, IBlockExtension {

    default void setEnchantments(ItemStack itemStack, BlockEntity tileEntity){
        if (tileEntity instanceof IEnchantedBlock enchantedBlock && tileEntity.getLevel() != null) {
            var registry = tileEntity.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            for (var entry : enchantedBlock.getEnchantments().object2IntEntrySet()) {
                if (entry.getIntValue() > 0) {
                    registry.get(entry.getKey()).ifPresent(holder -> enchantments.set(holder, entry.getIntValue()));
                }
            }
            itemStack.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        }
    }

    default ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter world, BlockPos pos, Player player) {
        ItemStack itemStack = ItemStack.EMPTY;
        if (this instanceof ItemLike like) {
            itemStack = new ItemStack(like);
            BlockEntity tileEntity = world.getBlockEntity(pos);
            if (tileEntity instanceof IEnchantedBlock) {
                this.setEnchantments(itemStack, tileEntity);
            }
        }
        return itemStack;
    }


}
