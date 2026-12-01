package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.SkeletonServantRenderer.State;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.*;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class SkeletonServantClothingLayer extends RenderLayer<State, SkeletonModel<State>> {
    private static final Identifier TEXTURES = Goety.location("textures/entity/servants/skeleton/skeleton_servant_overlay.png");
    private static final Identifier STRAY_ORIGINAL = Identifier.parse("textures/entity/skeleton/stray_overlay.png");
    private static final Identifier STRAY = Goety.location("textures/entity/servants/skeleton/stray_servant_overlay.png");
    private static final Identifier MOSSY = Goety.location("textures/entity/servants/skeleton/mossy_skeleton_servant_overlay.png");
    private static final Identifier WITHER = Goety.location("textures/entity/servants/skeleton/wither_skeleton_servant_overlay.png");
    private static final Identifier RATTLED_ORIGINAL = Goety.location("textures/entity/servants/skeleton/rattled_overlay.png");
    private static final Identifier RATTLED = Goety.location("textures/entity/servants/skeleton/rattled_servant_overlay.png");

    private final SkeletonModel<State> layerModel;

    public SkeletonServantClothingLayer(RenderLayerParent<State, SkeletonModel<State>> parent, EntityModelSet models) {
        super(parent);
        this.layerModel = new SkeletonModel<>(models.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
    }

    public static Identifier texture(AbstractSkeletonServant skeleton) {
        Identifier resourceLocation = null;
        if (skeleton instanceof StrayServant){
            if (skeleton.isHostile() || !MobsConfig.StrayServantTexture.get()){
                resourceLocation = STRAY_ORIGINAL;
            } else {
                resourceLocation = STRAY;
            }
        } else if (skeleton instanceof MossySkeletonServant && !skeleton.isHostile() && MobsConfig.MossySkeletonServantTexture.get()){
            resourceLocation = MOSSY;
        } else if (skeleton instanceof WitherSkeletonServant && !skeleton.isHostile() && MobsConfig.WitherSkeletonServantTexture.get()){
            resourceLocation = WITHER;
        } else if (skeleton instanceof SkeletonServant && !skeleton.isHostile() && MobsConfig.SkeletonServantTexture.get()){
            resourceLocation = TEXTURES;
        } else if (skeleton instanceof RattledServant){
            if (skeleton.isHostile() || !MobsConfig.RattledServantTexture.get()){
                resourceLocation = RATTLED_ORIGINAL;
            } else {
                resourceLocation = RATTLED;
            }
        }
        return resourceLocation;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
        if (state.clothing != null) {
            coloredCutoutModelCopyLayerRender(this.layerModel, state.clothing, pose, nodes, light, state, -1, 1);
        }
    }
}
