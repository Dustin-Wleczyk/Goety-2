package com.Polarice3.Goety.client.gui.overlay;

import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.EternalCauldronItem;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.DeltaTracker;

public class EternalCauldronGui {
    public static final GuiLayer OVERLAY = EternalCauldronGui::drawOverlay;
    private static final Minecraft minecraft = Minecraft.getInstance();

    public static Font getFont() {
        return minecraft.font;
    }

    public static void drawOverlay(GuiGraphicsExtractor ms, DeltaTracker delta) {
        int screenWidth = ms.guiWidth();
        int screenHeight = ms.guiHeight();
        if (!MainConfig.ECGuiShow.get()) {
            return;
        }

        if (minecraft.player != null){
            Player player = minecraft.player;
            ItemStack itemStack = CuriosFinder.findCurio(player, ModItems.ETERNAL_CAULDRON.get());

            if (!itemStack.isEmpty()) {
                if (!EternalCauldronItem.getBottle(itemStack).isEmpty()) {
                    ItemStack show = itemStack;
                    if (SEHelper.isOnCooldown(player, itemStack)) {
                        show = new ItemStack(ModItems.ETERNAL_CAULDRON.get());
                    }
                    int i = screenWidth / 2;
                    int x = i - 91 - 29 - 29;
                    int y = screenHeight - 16 - 3;
                    x += MainConfig.ECGuiHorizontal.get();
                    y += MainConfig.ECGuiVertical.get();
                    ms.fakeItem(show, x, y);
                    ms.itemDecorations(minecraft.font, show, x, y);
                }
            }
        }
    }
}
