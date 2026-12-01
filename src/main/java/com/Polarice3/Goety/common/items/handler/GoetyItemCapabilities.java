package com.Polarice3.Goety.common.items.handler;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.brew.BrewBag;
import com.Polarice3.Goety.common.items.brew.WitchStaff;
import com.Polarice3.Goety.common.items.curios.EternalCauldronItem;
import com.Polarice3.Goety.common.items.magic.FocusBag;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = Goety.MOD_ID)
public final class GoetyItemCapabilities {
    private GoetyItemCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var registered : ModItems.ITEMS.getEntries()) {
            Item item = registered.get();
            if (item instanceof IWand) {
                event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new SoulUsingItemHandler(access), item);
            } else if (item instanceof FocusBag) {
                int slots = item instanceof FocusPack ? 21 : 11;
                event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new FocusBagItemHandler(access, slots), item);
            } else if (item instanceof BrewBag) {
                event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new BrewBagItemHandler(access), item);
            } else if (item instanceof EternalCauldronItem) {
                event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new EternalCauldronItemHandler(access), item);
            } else if (item instanceof WitchStaff) {
                event.registerItem(Capabilities.Item.ITEM, (stack, access) -> new WitchStaffItemHandler(access), item);
            }
        }
    }
}
