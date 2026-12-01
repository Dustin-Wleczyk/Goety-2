package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.DamnedModel;
import com.Polarice3.Goety.client.render.model.DamnedModel.State;
import com.Polarice3.Goety.common.entities.hostile.servants.Damned;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class DamnedRenderer<T extends Damned> extends MobRenderer<T, State, DamnedModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/cultist/damned.png");
    private static final Identifier TEXTURE_HUMAN = Goety.location("textures/entity/cultist/damned_2.png");
    private static final Identifier SCREAM = Goety.location("textures/entity/cultist/damned_scream.png");
    private static final Identifier SCREAM_HUMAN = Goety.location("textures/entity/cultist/damned_scream_2.png");
    private final DamnedModel normalModel;
    private final DamnedModel humanModel;

    public DamnedRenderer(EntityRendererProvider.Context context) {
        super(context, new DamnedModel(context.bakeLayer(ModModelLayer.DAMNED)), 0.5F);
        this.normalModel = this.getModel();
        this.humanModel = new DamnedModel(context.bakeLayer(ModModelLayer.DAMNED_HUMAN));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.charging = entity.isCharging();
        state.human = entity.isHuman();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.human) {
            return state.charging ? SCREAM_HUMAN : TEXTURE_HUMAN;
        }
        return state.charging ? SCREAM : TEXTURE;
    }
    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        this.model = state.human ? this.humanModel : this.normalModel;
        super.submit(state, poses, collector, camera);
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        poses.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }
}
