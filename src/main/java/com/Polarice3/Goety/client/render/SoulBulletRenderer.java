package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.GlowLight;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.Projectile;

public class SoulBulletRenderer extends EntityRenderer<Projectile, EntityRenderState> {

    public SoulBulletRenderer(EntityRendererProvider.Context p_i47202_1_) {
        super(p_i47202_1_);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    protected int getBlockLightLevel(Projectile p_116491_, BlockPos p_116492_) {
        if (p_116491_ instanceof GlowLight) {
            return 15;
        }
        return 10;
    }
}
