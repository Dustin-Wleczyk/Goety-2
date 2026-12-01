package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

public class HauntedJugItem extends BlockItemBase {

    public HauntedJugItem(Properties properties) {
        super(ModBlocks.HAUNTED_JUG.get(), properties);
    }

    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        } else {
            ItemStack other = slot.getItem();
            if (other.is(Items.BUCKET)) {
                if (other.getCount() == 1) {
                    slot.set(new ItemStack(Items.WATER_BUCKET));
                } else {
                    other.shrink(1);
                    player.getInventory().placeItemBackInInventory(new ItemStack(Items.WATER_BUCKET), Prediction.SERVER_ONLY);
                }

                return true;
            } else if (other.is(Items.GLASS_BOTTLE)) {
                if (other.getCount() == 1) {
                    slot.set(PotionContents.createItemStack(Items.POTION, Potions.WATER));
                } else {
                    other.shrink(1);
                    player.getInventory().placeItemBackInInventory(PotionContents.createItemStack(Items.POTION, Potions.WATER), Prediction.SERVER_ONLY);
                }

                return true;
            } else {
                return false;
            }
        }
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY) {
            return false;
        } else {
            if (other.is(Items.BUCKET)) {
                if (other.getCount() == 1) {
                    access.set(new ItemStack(Items.WATER_BUCKET));
                } else {
                    other.shrink(1);
                    player.getInventory().placeItemBackInInventory(new ItemStack(Items.WATER_BUCKET), Prediction.SERVER_ONLY);
                }

                return true;
            } else if (other.is(Items.GLASS_BOTTLE)) {
                if (other.getCount() == 1) {
                    access.set(PotionContents.createItemStack(Items.POTION, Potions.WATER));
                } else {
                    other.shrink(1);
                    player.getInventory().placeItemBackInInventory(PotionContents.createItemStack(Items.POTION, Potions.WATER), Prediction.SERVER_ONLY);
                }

                return true;
            } else {
                return false;
            }
        }
    }
}
