package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SnapperModel;
import com.Polarice3.Goety.client.render.model.SnapperModel.State;
import com.Polarice3.Goety.common.entities.ally.Snapper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class SnapperRenderer<T extends Snapper> extends MobRenderer<T, State, SnapperModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/snapper/snapper.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/snapper/snapper_eyes.png"));

    public SnapperRenderer(EntityRendererProvider.Context context) {
        super(context, new SnapperModel(context.bakeLayer(ModModelLayer.SNAPPER)), 0.4F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.inWater = entity.isInWater();
        state.aggressive = entity.isAggressive();
        state.upgraded = entity.isUpgraded();
        state.swing = entity.getSwingAnimation(partialTicks);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
    @Override
    protected void scale(State state, PoseStack poses) {
        float size = state.upgraded ? 1.15F : 1.0F;
        poses.scale(size, size, size);
    }

    @Override
    protected void setupRotations(State state, PoseStack poses, float bodyRotation, float scale) {
        super.setupRotations(state, poses, bodyRotation, scale);
        float amplitude = state.inWater ? 1.0F : 1.3F;
        float speed = state.inWater ? 1.0F : 1.7F;
        poses.rotateDegrees(Axis.YP, amplitude * 4.3F * Mth.sin(speed * 0.6F * state.ageInTicks));
        if (!state.inWater) {
            poses.translate(0.2F, 0.1F, 0.0F);
            poses.rotateDegrees(Axis.ZP, 90.0F);
        }
    }
}
