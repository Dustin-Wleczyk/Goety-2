package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import net.minecraft.world.entity.AnimationState;

public class GuardRenderState extends HierarchicalArmorLayer.State {
    public final AnimationState idle = new AnimationState();
    public final AnimationState stand = new AnimationState();
    public final AnimationState draw = new AnimationState();
    public final AnimationState attack = new AnimationState();
    public boolean deadOrDying;
    public boolean shield;
    boolean hostile;
}
