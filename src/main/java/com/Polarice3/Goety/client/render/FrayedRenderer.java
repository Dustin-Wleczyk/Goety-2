package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.ZombieRenderState;

import com.Polarice3.Goety.Goety;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.zombie.Zombie;

public class FrayedRenderer extends ZombieRenderer {
    private static final Identifier ZOMBIE_LOCATION = Goety.location("textures/entity/servants/zombie/frayed_hostile.png");

    public FrayedRenderer(EntityRendererProvider.Context p_174456_) {
        super(p_174456_);
    }

    @Override
    protected boolean isShaking(ZombieRenderState p_113773_) {
        return super.isShaking(p_113773_) || (int) p_113773_.ageInTicks % 100 > 80;
    }

    public Identifier getTextureLocation(Zombie p_114905_) {
        return ZOMBIE_LOCATION;
    }
}
