package com.Polarice3.Goety.client.gui.overlay;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.hostile.Wight;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.gui.GuiLayer;

public class DreadOverlay {
    public static final GuiLayer OVERLAY = DreadOverlay::drawOverlay;

    public static void drawOverlay(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Wight wight = Wight.findWight(player);
        if (wight == null) {
            return;
        }

        float distance = wight.distanceTo(player);
        if (!player.hasLineOfSight(wight)) {
            distance *= 1.5F;
        }
        float alpha = 1.0F - Math.min(1.0F, distance / 48.0F);
        int frame = (Minecraft.getInstance().gui.hud.getGuiTicks() % 16) / 4;
        var texture = Goety.location("textures/gui/dread/dread_overlay_" + frame + ".png");
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0, 0,
                graphics.guiWidth(), graphics.guiHeight(), 256, 256, 256, 256,
                ARGB.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F));
    }
}
