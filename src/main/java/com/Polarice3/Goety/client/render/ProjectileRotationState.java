package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class ProjectileRotationState extends EntityRenderState {
    public float yaw;
    public float pitch;
    Identifier texture;

    public void extractRotation(Entity entity, float partialTick) {
        this.yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        this.pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
    }
}
