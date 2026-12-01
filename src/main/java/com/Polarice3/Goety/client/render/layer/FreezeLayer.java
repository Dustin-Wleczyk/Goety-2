package com.Polarice3.Goety.client.render.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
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
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FreezeLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/freeze.png");
    private static final Identifier UNMASKABLE = Goety.location("unmaskable");
    private final LivingEntityRenderer<?, S, M> renderer;
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    public FreezeLayer(LivingEntityRenderer<?, S, M> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    public static Identifier getMasked(Identifier baseTex, Identifier freezeTex, int frame) {
        String key = baseTex + "|" + frame;
        Identifier cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        Identifier baked = build(baseTex, freezeTex, frame);
        CACHE.put(key, baked);
        return baked;
    }

    private static Identifier build(Identifier baseTex, Identifier freezeTex, int frame) {
        Minecraft mc = Minecraft.getInstance();
        NativeImage base = null;
        NativeImage freeze = null;
        try {
            base = read(baseTex);
            freeze = read(freezeTex);

            if (base == null || freeze == null) {
                return UNMASKABLE;
            }

            int width = base.getWidth();
            int height = base.getHeight();
            NativeImage out = new NativeImage(width, height, true);

            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int baseA = (base.getPixel(x, y) >> 24) & 0xFF;
                    if (baseA == 0) {
                        out.setPixel(x, y, 0);
                        continue;
                    }
                    int bp = freeze.getPixel(x % freeze.getWidth(), y % freeze.getHeight());
                    int freezeA = (bp >> 24) & 0xFF;
                    out.setPixel(x, y, freezeA == 0 ? 0 : bp);
                }
            }

            Identifier id = Goety.location("freeze_masked/" + baseTex.getNamespace() + "/" + baseTex.getPath() + "_" + frame);
            DynamicTexture dyn = new DynamicTexture(id::toString, out);
            mc.getTextureManager().register(id, dyn);
            return id;
        } catch (Exception e) {
            return UNMASKABLE;
        } finally {
            if (base != null) {
                base.close();
            }
            if (freeze != null) {
                freeze.close();
            }
        }
    }

    private static NativeImage read(Identifier rl) {
        Minecraft mc = Minecraft.getInstance();

        Optional<Resource> res = mc.getResourceManager().getResource(rl);
        if (res.isPresent()) {
            try (InputStream is = res.get().open()) {
                return NativeImage.read(is);
            } catch (Exception e) {
                return null;
            }
        }

        AbstractTexture tex = mc.getTextureManager().getTexture(rl);
        if (tex instanceof DynamicTexture dyn && dyn.getPixels() != null) {
            NativeImage src = dyn.getPixels();
            NativeImage copy = new NativeImage(src.getWidth(), src.getHeight(), false);
            copy.copyFrom(src);
            return copy;
        }

        return null;
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, S state, float yaw, float pitch) {
        EntityEffectsRenderState effects = state.getRenderData(EntityEffectsRenderState.KEY);
        if (effects == null || effects.freezeLevel() <= 0) {
            return;
        }
        Identifier masked = getMasked(this.renderer.getTextureLocation(state), TEXTURE, 0);
        if (!UNMASKABLE.equals(masked)) {
            int alpha = Math.round(Math.min(effects.freezeLevel(), 5) / 5.0F * 255);
            collector.submitModel(this.getParentModel(), state, poses, RenderTypes.entityTranslucent(masked),
                    light, OverlayTexture.NO_OVERLAY, alpha << 24 | 0xFFFFFF, null, state.outlineColor);
        }
    }
}
