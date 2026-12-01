package com.Polarice3.Goety.common.capabilities.misc;

import com.Polarice3.Goety.init.ModAttachments;
import com.Polarice3.Goety.utils.MiscCapHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class MiscProvider {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IMisc>> MISC =
            ModAttachments.MISC;

    public static void loadLegacy(LivingEntity entity, ValueInput input) {
        ModAttachments.loadLegacy(entity, input, MISC, MiscCapHelper::load);
    }

    private MiscProvider() {
    }
}
