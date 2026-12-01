package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.config.MainConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public class CraftItemRitual extends Ritual{

    public CraftItemRitual(RitualRecipe recipe) {
        super(recipe);
    }

    @Override
    public void finish(Level world, BlockPos blockPos, DarkAltarBlockEntity tileEntity,
                       Player castingPlayer, ItemStack activationItem) {
        super.finish(world, blockPos, tileEntity, castingPlayer, activationItem);

        ItemStack result = this.recipe.getResultItem(world.registryAccess());

        if (activationItem.getItem() instanceof IWand && result.getItem() instanceof IWand){
            SoulUsingItemHandler initWand = SoulUsingItemHandler.get(activationItem);
            SoulUsingItemHandler resultWand = SoulUsingItemHandler.get(result);

            resultWand.insertItem(initWand.getSlot());
        }
        if (MainConfig.RitualCraftEnchant.get() && activationItem.isEnchanted()) {
            var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(activationItem);
            if (enchantments.keySet().stream().anyMatch(enchantment -> enchantment.value().isSupportedItem(result))) {
                EnchantmentHelper.setEnchantments(result, enchantments);
            }
        }
        if (MainConfig.RitualCraftDamage.get() && activationItem.isDamageableItem() && result.isDamageableItem()) {
            float damageFraction = (float) activationItem.getDamageValue() / activationItem.getMaxDamage();
            result.setDamageValue((int) (result.getMaxDamage() * damageFraction));
        }
        tileEntity.extractItem(1);
        result.onCraftedBy(castingPlayer, 1);
        tileEntity.storeRitualResult(result);
    }
}
