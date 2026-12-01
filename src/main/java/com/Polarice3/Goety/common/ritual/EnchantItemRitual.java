package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import java.util.List;

public class EnchantItemRitual extends Ritual {
    public EnchantItemRitual(RitualRecipe recipe) {
        super(recipe);
    }

    @Override
    public boolean isValid(Level world, BlockPos darkAltarPos, DarkAltarBlockEntity tileEntity,
                           Player castingPlayer, ItemStack activationItem, List<Ingredient> remainingAdditionalIngredients) {
        Holder<Enchantment> enchantment = this.recipe.getEnchantmentHolder();
        return enchantment != null
                && (enchantment.value().isSupportedItem(activationItem) || isBook(activationItem))
                && this.compatibleEnchant(activationItem)
                && this.areAdditionalIngredientsFulfilled(world, darkAltarPos, castingPlayer, remainingAdditionalIngredients);
    }

    @Override
    public boolean identify(Level world, BlockPos darkAltarPos, Player player, ItemStack activationItem) {
        return this.recipe.getEnchantmentHolder() != null
                && this.areAdditionalIngredientsFulfilled(world, darkAltarPos, player, this.recipe.getIngredients());
    }

    public int getLevelCost(ItemStack activationItem) {
        Holder<Enchantment> enchantment = this.recipe.getEnchantmentHolder();
        int existingLevel = EnchantmentHelper.getEnchantmentsForCrafting(activationItem).getLevel(enchantment);
        return this.recipe.getXPLevelCost() * (existingLevel + 1);
    }

    public boolean compatibleEnchant(ItemStack activationItem) {
        Holder<Enchantment> enchantment = this.recipe.getEnchantmentHolder();
        var existing = EnchantmentHelper.getEnchantmentsForCrafting(activationItem);
        return isBook(activationItem) || existing.getLevel(enchantment) > 0
                || existing.keySet().stream().allMatch(other -> Enchantment.areCompatible(other, enchantment));
    }

    private static boolean isBook(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    @Override
    public void finish(Level world, BlockPos blockPos, DarkAltarBlockEntity tileEntity,
                       Player castingPlayer, ItemStack activationItem) {
        super.finish(world, blockPos, tileEntity, castingPlayer, activationItem);
        if (world instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.POOF, blockPos.getX() + 0.5, blockPos.getY() + 0.5,
                    blockPos.getZ() + 0.5, 20, 0.25, 0.25, 0.25, 0.0);
        }

        Holder<Enchantment> enchantment = this.recipe.getEnchantmentHolder();
        if (enchantment == null || activationItem.isEmpty()) {
            return;
        }

        boolean plainBook = activationItem.is(Items.BOOK);
        ItemStack result = plainBook ? activationItem.transmuteCopy(Items.ENCHANTED_BOOK, 1) : activationItem;
        int previousLevel = EnchantmentHelper.getEnchantmentsForCrafting(result).getLevel(enchantment);
        int resultLevel = Math.min(previousLevel + 1, enchantment.value().getMaxLevel());
        EnchantmentHelper.updateEnchantments(result, enchantments -> enchantments.set(enchantment, resultLevel));
        result.onCraftedBy(castingPlayer, 1);

        if (plainBook) {
            tileEntity.extractItem(1);
            tileEntity.storeRitualResult(result);
        } else {
            tileEntity.replaceRitualItem(result);
        }
    }
}
