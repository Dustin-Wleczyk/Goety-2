package com.Polarice3.Goety.client.gui.overlay;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.magic.ISoulContainer;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.common.items.magic.FullSpentTotem;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.RenderPipelines;

public class SoulEnergyGui {
    public static final GuiLayer OVERLAY = SoulEnergyGui::drawHUD;
    private static final Minecraft minecraft = Minecraft.getInstance();

    public static boolean shouldDisplayBar(){
        return minecraft.player != null && SEHelper.getSoulsContainer(minecraft.player) && MainConfig.SoulGuiShow.get() && (minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR);
    }

    public static Font getFont() {
        return minecraft.font;
    }

    public static void drawHUD(GuiGraphicsExtractor guiGraphics, DeltaTracker delta) {
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        if(!shouldDisplayBar()) {
            return;
        }

        ItemStack stack = TotemFinder.FindTotem(minecraft.player);
        int SoulEnergy = 0;
        int SoulEnergyTotal = MainConfig.MaxSouls.get();
        if (SEHelper.getSEActive(minecraft.player)){
            SoulEnergy = SEHelper.getSESouls(minecraft.player);
            SoulEnergyTotal = MainConfig.MaxArcaSouls.get();
        } else if (!stack.isEmpty()) {
            if (ISoulContainer.hasSoulData(stack)) {
                SoulEnergy = ITotem.currentSouls(stack);
                if (ISoulContainer.hasStoredCapacity(stack)) {
                    SoulEnergyTotal = ITotem.maximumSouls(stack);
                }
            }
        }

        int i = (screenWidth/2) + (MainConfig.SoulGuiHorizontal.get());
        int energylength = (int)(117 * (SoulEnergy / (double)SoulEnergyTotal));
        int maxenergy = (int) (117 * (MainConfig.MaxSouls.get() / (double)SoulEnergyTotal));

        int height = screenHeight + (MainConfig.SoulGuiVertical.get());

        float partialTicks = delta.getGameTimeDeltaPartialTick(false);
        int offset = (int) ((minecraft.player.tickCount + partialTicks) % 234);

        if (SEHelper.getSEActive(minecraft.player)){
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/soul_energy.png"), i, height - 9, 0, 9, 128, 9, 128, 90);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/soul_energy.png"), i + 9, height - 9, 9, 18, maxenergy, 9, 128, 90);
        } else {
            int height1 = stack.getItem() instanceof FullSpentTotem ? 36 : 0;
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/soul_energy.png"), i, height - 9, 0, height1, 128, 9, 128, 90);
        }
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/soul_energy_bar.png"), i + 9, height - 7, offset, 0, energylength, 5, 234, 5);

        if (MobUtil.isSpellCasting(minecraft.player)){
            int useDuration = minecraft.player.getUseItem().getUseDuration(minecraft.player);
            float remain = minecraft.player.getUseItemRemainingTicks();
            float useTime0 = (useDuration - remain) / useDuration;
            int bar = 27;
            if (WandUtil.getSpell(minecraft.player) instanceof IChargingSpell spell){
                if (WandUtil.getShots(minecraft.player) > 0 && spell.shotsNumber(minecraft.player, minecraft.player.getUseItem()) > 0){
                    useDuration = spell.shotsNumber(minecraft.player, minecraft.player.getUseItem());
                    remain = WandUtil.getShots(minecraft.player);
                    useTime0 = remain / useDuration;
                    bar = 45;
                } else if (spell.castUp(minecraft.player, minecraft.player.getUseItem()) > 0) {
                    useDuration = spell.castUp(minecraft.player, minecraft.player.getUseItem());
                    remain = minecraft.player.getUseItem().getUseDuration(minecraft.player) - minecraft.player.getUseItemRemainingTicks();
                    useTime0 = remain / useDuration;
                }
            }
            useTime0 = Math.min(1.0F, useTime0);
            int useTime = (int) (117 * useTime0);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, Goety.location("textures/gui/soul_energy.png"), i + 9, height - 9, 9, bar, useTime, 9, 128, 90);
        }

        if (MainConfig.ShowNum.get()) {
            String s = SoulEnergy + "/" + SoulEnergyTotal;
            int i1 = i + 37;
            int j1 = height - 8;
            guiGraphics.text(getFont(), s, i1, j1, 0xFFFFFFFF);
        }
        if (MainConfig.ShowChange.get()) {
            drawSoulChange(guiGraphics, i, height, partialTicks);
        }
    }

    private static void drawSoulChange(GuiGraphicsExtractor guiGraphics, int i, int height, float partialTicks) {
        if (!SoulChangePopup.isActive()) {
            return;
        }
        int amount = SoulChangePopup.getAmount();
        float progress = SoulChangePopup.progress(partialTicks);

        String s = (amount > 0 ? "+" : "") + amount;
        int color = amount > 0 ? 0x3ae0f0 : 0x288f85;

        float alpha = progress < 0.6F ? 1.0F : 1.0F - ((progress - 0.6F) / 0.4F);
        int alphaBits = Mth.clamp((int) (alpha * 255.0F), 0, 255) << 24;
        if (alphaBits == 0) {
            return;
        }

        int x = i + 64 - getFont().width(s) / 2;
        int y = height - 20;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(0.0F, -progress * 8.0F);
        guiGraphics.text(getFont(), s, x, y, alphaBits | color, true);
        guiGraphics.pose().popMatrix();
    }
}
