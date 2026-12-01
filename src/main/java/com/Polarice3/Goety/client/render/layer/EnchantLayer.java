package com.Polarice3.Goety.client.render.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.client.render.EntityEffectsRenderState;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class EnchantLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier OUTER = Goety.location("textures/entity/enchant_outer.png");
    private static final Identifier INNER = Goety.location("textures/entity/enchant_inner.png");
    private static final float OUTER_SPEED = 0.01F;
    private static final float INNER_SPEED = 0.02F;
    private static final Map<Identifier, int[]> SIZES = new HashMap<>();
    private final LivingEntityRenderer<?, S, M> renderer;

    public EnchantLayer(LivingEntityRenderer<?, S, M> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
        EntityEffectsRenderState effects = state.getRenderData(EntityEffectsRenderState.KEY);
        if (effects == null || !effects.enchanted()) {
            return;
        }
        Identifier entityTex = this.renderer.getTextureLocation(state);
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(state.entityType);
        Identifier eyes = Goety.location("textures/entity/enchant_eyes/" + id.getNamespace() + "/" + id.getPath() + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(eyes).isPresent()) {
            collector.submitModel(this.getParentModel(), state, poses, RenderTypes.eyes(eyes),
                    LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        this.submitSwirl(poses, collector, light, state, entityTex, OUTER, state.ageInTicks * OUTER_SPEED, 1);
        this.submitSwirl(poses, collector, light, state, entityTex, INNER, state.ageInTicks * INNER_SPEED, 2);
    }

    private void submitSwirl(PoseStack poses, SubmitNodeCollector collector, int light, S state, Identifier entityTex,
                             Identifier swirlTex, float scroll, int order) {
        int[] base = size(entityTex);
        int[] swirl = size(swirlTex);
        if (base.length == 0 || swirl.length == 0) {
            return;
        }
        float offset = scroll % 1.0F;
        float scaleU = (float) base[0] / swirl[0];
        float scaleV = (float) base[1] / swirl[1];
        var type = ModRenderType.enchantSwirl(swirlTex, entityTex, offset, offset, scaleU, scaleV);
        collector.order(order).submitModel(this.getParentModel(), state, poses, type,
                light, OverlayTexture.NO_OVERLAY, state.outlineColor);
    }

    private static int[] size(Identifier rl) {
        return SIZES.computeIfAbsent(rl, EnchantLayer::readSize);
    }

    private static int[] readSize(Identifier rl) {
        Minecraft mc = Minecraft.getInstance();
        Optional<Resource> res = mc.getResourceManager().getResource(rl);
        if (res.isPresent()) {
            try (InputStream is = res.get().open(); NativeImage image = NativeImage.read(is)) {
                return new int[]{image.getWidth(), image.getHeight()};
            } catch (Exception e) {
                return new int[0];
            }
        }
        AbstractTexture tex = mc.getTextureManager().getTexture(rl);
        if (tex instanceof DynamicTexture dyn && dyn.getPixels() != null) {
            return new int[]{dyn.getPixels().getWidth(), dyn.getPixels().getHeight()};
        }
        return new int[0];
    }
}