package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.IllagerCasterModel.State;
import com.Polarice3.Goety.client.render.model.SorcererModel;
import com.Polarice3.Goety.common.entities.hostile.illagers.Sorcerer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.List;

public class SorcererRenderer<T extends Sorcerer> extends IllagerCasterRenderer<T, SorcererModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/sorcerer/sorcerer.png");
    private static final List<Identifier> LEVEL_TEXTURES = List.of(
            Goety.location("textures/entity/illagers/sorcerer/level_1.png"),
            Goety.location("textures/entity/illagers/sorcerer/level_2.png"),
            Goety.location("textures/entity/illagers/sorcerer/level_3.png"),
            Goety.location("textures/entity/illagers/sorcerer/level_4.png"),
            Goety.location("textures/entity/illagers/sorcerer/level_5.png")
    );

    public SorcererRenderer(EntityRendererProvider.Context context) {
        super(context, new SorcererModel(context.bakeLayer(ModModelLayer.SORCERER)));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (!state.isInvisible) {
                    Identifier texture = LEVEL_TEXTURES.get(Mth.clamp(state.sorcererLevel, 1, LEVEL_TEXTURES.size()) - 1);
                    renderColoredCutoutModel(this.getParentModel(), texture, poses, queue, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.sorcererLevel = entity.getSorcererLevel();
        state.capeSpeedFactor = entity.getFallFlyingTicks() > 4 ? state.speedValue : 1.0F;
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        poses.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void setupRotations(State state, PoseStack poses, float bodyRotation, float scale) {
        super.setupRotations(state, poses, bodyRotation, scale);
        if (state.swimAmount > 0.0F) {
            poses.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.xRot, -10.0F - state.xRot));
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
