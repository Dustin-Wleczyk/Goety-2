package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BoundIllagerModel;
import com.Polarice3.Goety.client.render.model.BoundIllagerModel.State;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.common.entities.ally.undead.bound.BoundEvoker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;

public class BoundEvokerRenderer extends BoundIllagerRenderer<BoundEvoker> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/bound_illager/bound_evoker.png");
    protected static final Identifier CASTING = Goety.location("textures/entity/servants/bound_illager/bound_evoker_casting.png");

    public BoundEvokerRenderer(EntityRendererProvider.Context context) {
        super(context, new BoundIllagerModel(context.bakeLayer(ModModelLayer.BOUND_ILLAGER)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addLayer(new ItemInHandLayer<State, BoundIllagerModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (state.armPose != AbstractBoundIllager.BoundArmPose.CROSSED) {
                    super.submit(pose, collector, light, state, yaw, pitch);
                }
            }
        });
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.casting ? CASTING : TEXTURE;
    }
}
