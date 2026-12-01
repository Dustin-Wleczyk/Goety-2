package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.common.inventory.ModSaveInventory;
import com.Polarice3.Goety.common.inventory.WitchRobeInventory;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;

public class WitchRobeItem extends SingleStackItem {
    private static final String INVENTORY = "WITCH_ROBE_BREW";

    public WitchRobeItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static WitchRobeInventory getInventory(ItemStack stack, ServerLevel level, LivingEntity wearer) {
        ModSaveInventory storage = ModSaveInventory.get(level);
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int id = tag.getIntOr(INVENTORY, 0);
        if (id <= 0) {
            id = storage.addAndCreateWitchRobe();
            tag.putInt(INVENTORY, id);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
        return storage.getWitchRobeInventory(id, wearer);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof LivingEntity wearer) {
            WitchRobeInventory inventory = getInventory(stack, level, wearer);
            inventory.setIncreaseSpeed(CuriosFinder.hasWitchHat(wearer) ? 1 : 0);
            inventory.tick();
        }
    }
}
