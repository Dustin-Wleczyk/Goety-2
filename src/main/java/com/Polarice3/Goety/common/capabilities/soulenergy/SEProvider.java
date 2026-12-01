package com.Polarice3.Goety.common.capabilities.soulenergy;

import com.Polarice3.Goety.init.ModAttachments;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class SEProvider {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ISoulEnergy>> SOUL_ENERGY =
            ModAttachments.SOUL_ENERGY;

    private SEProvider() {
    }

    public static void loadLegacy(Player player, ValueInput input) {
        ModAttachments.loadLegacy(player, input, SOUL_ENERGY, SEHelper::load);
    }

    public static void copyOnClone(Player original, Player player) {
        ISoulEnergy previous = original.getData(SOUL_ENERGY);
        ISoulEnergy energy = new SEImp();
        energy.setSEActive(previous.getSEActive());
        energy.setSoulEnergy(previous.getSoulEnergy());
        energy.setRecoil(previous.getRecoil());
        energy.setArcaBlock(previous.getArcaBlock());
        energy.setArcaBlockDimension(previous.getArcaBlockDimension());
        energy.setArcaRevivePos(previous.getArcaRevivePos());
        energy.setRestPeriod(previous.getRestPeriod());
        previous.getResearch().forEach(energy::addResearch);
        previous.grudgeList().forEach(energy::addGrudge);
        previous.allyList().forEach(energy::addAlly);
        previous.grudgeTypeList().forEach(energy::addGrudgeType);
        previous.allyTypeList().forEach(energy::addAllyType);
        energy.setBannerBaseColor(previous.bannerBaseColor());
        if (previous.bannerPattern() != null) {
            energy.setBannerPattern(previous.bannerPattern().copy());
        }
        energy.setApostleWarned(previous.apostleWarned());
        energy.setCooldowns(previous.cooldowns().copy());
        energy.setBottling(previous.bottling());
        player.setData(SOUL_ENERGY, energy);
    }
}
