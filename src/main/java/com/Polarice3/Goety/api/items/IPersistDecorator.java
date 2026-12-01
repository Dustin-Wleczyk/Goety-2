package com.Polarice3.Goety.api.items;

import com.Polarice3.Goety.Goety;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

public class IPersistDecorator implements IItemDecorator {
    public static final Identifier BROKEN_OVERLAY = Goety.location("textures/item/broken_overlay.png");

    @Override
    public boolean render(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        if (stack.isEmpty()) {
            return false;
        }
        if (!(stack.getItem() instanceof IPersist persist)) {
            return false;
        } else if (persist.isNotBroken(stack)) {
            return false;
        }

        guiGraphics.nextStratum();
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BROKEN_OVERLAY, xOffset, yOffset,
                0.0F, 0.0F, 16, 16, 16, 16);
        return true;
    }
}
