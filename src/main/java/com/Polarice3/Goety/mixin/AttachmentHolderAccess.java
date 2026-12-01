package com.Polarice3.Goety.mixin;

import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = AttachmentHolder.class, remap = false)
public interface AttachmentHolderAccess {
    @Invoker("deserializeAttachments")
    void goety$deserializeAttachments(ValueInput input);
}
