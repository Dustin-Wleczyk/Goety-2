package com.Polarice3.Goety.common.capabilities.lichdom;

import com.Polarice3.Goety.init.ModAttachments;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class LichProvider {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ILichdom>> LICHDOM =
            ModAttachments.LICHDOM;

    public static void loadLegacy(Player player, ValueInput input) {
        ModAttachments.loadLegacy(player, input, LICHDOM, LichdomHelper::load);
    }

    private LichProvider() {
    }
}
