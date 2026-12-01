package com.Polarice3.Goety.client.gui.overlay;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.OminousCharmItem;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.DeltaTracker;

public class OminousCharmGui {
    public static final GuiLayer OVERLAY = OminousCharmGui::drawOverlay;
    private static final Minecraft minecraft = Minecraft.getInstance();

    public static Font getFont() {
        return minecraft.font;
    }

    public static void drawOverlay(GuiGraphicsExtractor ms, DeltaTracker delta) {
        if (!MainConfig.OCGuiShow.get()) {
            return;
        }

        if (minecraft.player != null){
            Player player = minecraft.player;
            ItemStack itemStack = CuriosFinder.findCurio(player, ModItems.OMINOUS_CHARM.get());

            if (!itemStack.isEmpty()) {
                int amount = OminousCharmItem.getOmenAmount(itemStack);
                if (amount > 0) {
                    Component component = Component.translatable("info.goety.ominous_charm.level").withStyle(ChatFormatting.DARK_AQUA).append(Component.literal(" " + amount));
                    ms.text(getFont(), component, 25 + MainConfig.OCGuiHorizontal.get(), 10 + MainConfig.OCGuiVertical.get(), 0xFFFFFFFF);
                    ms.fakeItem(itemStack, 5 + MainConfig.OCGuiHorizontal.get(), 5 + MainConfig.OCGuiVertical.get());
                }
            }
        }
    }
}
