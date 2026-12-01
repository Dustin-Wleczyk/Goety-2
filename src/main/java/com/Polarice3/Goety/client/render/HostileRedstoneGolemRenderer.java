package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneGolem;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class HostileRedstoneGolemRenderer<T extends HostileRedstoneGolem> extends RedstoneGolemRenderer<T> {
    public HostileRedstoneGolemRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
