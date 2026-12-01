package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Based from @Iron431's codes "<a href="https://github.com/iron431/Irons-Spells-n-Spellbooks/blob/1.20.1/src/main/java/io/redspace/ironsspellbooks/mixin/ItemRendererMixin.java">...</a>".
 */
@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsMixin {
    @Inject(method = "itemCooldown", at = @At("HEAD"))
    private void goety$extractFocusCooldown(ItemStack stack, int x, int y, CallbackInfo callback) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack cooldownStack = stack.getItem() instanceof IWand && MainConfig.ShowWandCooldown.get() ? IWand.getFocus(stack) : stack;
        if (cooldownStack == null || !SEHelper.isOnCooldown(player, cooldownStack)) {
            return;
        }
        float cooldown = SEHelper.getCooldownPercent(player, cooldownStack);
        if (cooldown > 0.0F) {
            GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) (Object) this;
            int top = y + Mth.floor(16.0F * (1.0F - cooldown));
            int bottom = top + Mth.ceil(16.0F * cooldown);
            graphics.fill(RenderPipelines.GUI, x, top, x + 16, bottom, Integer.MAX_VALUE);
        }
    }
}
