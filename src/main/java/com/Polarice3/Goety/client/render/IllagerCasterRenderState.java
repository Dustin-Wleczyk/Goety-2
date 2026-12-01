package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import net.minecraft.world.entity.AnimationState;

public class IllagerCasterRenderState extends HierarchicalArmorLayer.State {
    public final AnimationState idle = new AnimationState();
    public final AnimationState attack = new AnimationState();
    public final AnimationState breath = new AnimationState();
    public final AnimationState hail = new AnimationState();
    public final AnimationState wall = new AnimationState();
    public final AnimationState chunk = new AnimationState();
    public final AnimationState blast = new AnimationState();
    public final AnimationState updraft = new AnimationState();
    public final AnimationState shock = new AnimationState();
    public final AnimationState discharge = new AnimationState();
    public final AnimationState cloud = new AnimationState();
    public boolean showHair;
    public boolean casting;
    public boolean armsFolded;
    public boolean deadOrDying;
    public boolean riding;
    public float capeMotionScale;
    boolean hostile;
    boolean showHeldItems;
}
