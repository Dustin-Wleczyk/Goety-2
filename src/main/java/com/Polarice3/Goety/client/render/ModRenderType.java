package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Matrix4f;

import java.util.List;
import java.util.function.Function;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class ModRenderType {
    private static final DepthStencilState READ_DEPTH = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    private static final DepthStencilState NO_DEPTH = new DepthStencilState(CompareOp.ALWAYS_PASS, false);
    private static final ColorTargetState TRANSLUCENT = new ColorTargetState(BlendFunction.TRANSLUCENT);
    private static final ColorTargetState ALPHA_ADDITIVE = new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE));
    private static final ColorTargetState ADDITIVE = new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE));
    private static final BindGroupLayout SAMPLER3 = BindGroupLayout.builder()
            .withUniform("Sampler3", UniformType.COMBINED_IMAGE_SAMPLER).build();

    private static final RenderPipeline EYES_PIPELINE = RenderPipeline.builder(
                    RenderPipelines.ENTITY_NO_LIGHTMAP_SNIPPET, RenderPipelines.EYES_SNIPPET)
            .withLocation(Goety.location("pipeline/translucent_eyes")).withDepthStencilState(READ_DEPTH)
            .withColorTargetState(TRANSLUCENT).build();
    private static final RenderPipeline ENTITY_TRANSLUCENT_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withShaderDefine("PER_FACE_LIGHTING").withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withLocation(Goety.location("pipeline/entity_translucent_no_depth_write")).withDepthStencilState(READ_DEPTH)
            .withColorTargetState(TRANSLUCENT).withCull(false).build();
    private static final RenderPipeline BEAM_PIPELINE = texturedQuad("magic_beam", Identifier.withDefaultNamespace("core/position_tex_color"),
            DefaultVertexFormat.POSITION_TEX_COLOR, TRANSLUCENT, NO_DEPTH, BindGroupLayouts.SAMPLER0);
    private static final RenderPipeline HOLE_PIPELINE = RenderPipeline.builder(RenderPipelines.END_PORTAL_SNIPPET)
            .withLocation(Goety.location("pipeline/hole")).withVertexShader(Goety.location("core/hole"))
            .withFragmentShader(Goety.location("core/hole")).withShaderDefine("EndPortalLayers", 16)
            .withCull(false).build();
    private static final RenderPipeline ENCHANTED_BEAM_PIPELINE = texturedQuad("enchant_beam", Goety.location("core/enchant_beam"),
            DefaultVertexFormat.POSITION_TEX_COLOR, ALPHA_ADDITIVE, READ_DEPTH, BindGroupLayouts.SAMPLER0);
    private static final RenderPipeline ENCHANTED_SWIRL_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Goety.location("pipeline/enchant_swirl")).withVertexShader(Goety.location("core/enchant_swirl"))
            .withFragmentShader(Goety.location("core/enchant_swirl")).withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withBindGroupLayout(SAMPLER3)
            .withPrimitiveTopology(PrimitiveTopology.QUADS).withDepthStencilState(DepthStencilState.DEFAULT)
            .withColorTargetState(ADDITIVE).withCull(false).build();
    private static final RenderPipeline LIGHTNING_PIPELINE = coloredQuad("lightning", "core/position_color", ALPHA_ADDITIVE, DepthStencilState.DEFAULT, true);
    private static final RenderPipeline DRAGON_PIPELINE = coloredQuad("dragon_rays_quads", "core/rendertype_lightning", ALPHA_ADDITIVE, READ_DEPTH, false);
    private static final RenderPipeline RIPPLE_ADDITIVE_PIPELINE = coloredQuad("ripple_additive", "core/rendertype_lightning", ALPHA_ADDITIVE, READ_DEPTH, false);
    private static final RenderPipeline RIPPLE_TRANSLUCENT_PIPELINE = coloredQuad("ripple_translucent", "core/rendertype_lightning", TRANSLUCENT, READ_DEPTH, false);
    private static final RenderPipeline RIPPLE_ELECTRIC_PIPELINE = texturedQuad("ripple_electric",
            Identifier.withDefaultNamespace("core/position_tex_color"), DefaultVertexFormat.POSITION_TEX_COLOR,
            ALPHA_ADDITIVE, READ_DEPTH, BindGroupLayouts.SAMPLER0);
    private static final RenderPipeline CHARGE_AURA_PIPELINE = texturedQuad("charge_aura", Goety.location("core/charge_aura"),
            DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, ADDITIVE, READ_DEPTH, BindGroupLayouts.SAMPLER0_SAMPLER1);
    private static final RenderPipeline WATER_STREAM_PIPELINE = RenderPipeline.builder(RenderPipelines.ENERGY_SWIRL_SNIPPET)
            .withLocation(Goety.location("pipeline/water_stream")).withDepthStencilState(DepthStencilState.DEFAULT)
            .withColorTargetState(TRANSLUCENT).withCull(false).build();

    private static final Function<Identifier, RenderType> EYES = Util.memoize(texture ->
            type("translucent_eyes", RenderSetup.builder(EYES_PIPELINE).withTexture("Sampler0", texture).sortOnUpload()));
    private static final Function<Identifier, RenderType> TRANSLUCENT_ENTITIES = Util.memoize(texture ->
            type("entity_translucent_no_depth_write", RenderSetup.builder(ENTITY_TRANSLUCENT_PIPELINE)
                    .withTexture("Sampler0", texture).useLightmap().useOverlay().sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)));
    private static final Function<Identifier, RenderType> MAGIC_BEAM = Util.memoize(texture ->
            type("magic_beam", RenderSetup.builder(BEAM_PIPELINE).withTexture("Sampler0", texture,
                    () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST))
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)));
    private static final Function<Identifier, RenderType> ENCHANTED_BEAM = Util.memoize(texture ->
            type("enchant_beam", RenderSetup.builder(ENCHANTED_BEAM_PIPELINE).withTexture("Sampler0", texture,
                    () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR))));
    private static final Function<Identifier, RenderType> WATER_STREAM = Util.memoize(texture ->
            type("water_stream", RenderSetup.builder(WATER_STREAM_PIPELINE).withTexture("Sampler0", texture,
                    () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, true)).useLightmap()
                    .sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)));

    private static final RenderType HOLE = type("hole", RenderSetup.builder(HOLE_PIPELINE)
            .withTexture("Sampler0", Identifier.withDefaultNamespace("textures/environment/end_sky.png"))
            .withTexture("Sampler1", Identifier.withDefaultNamespace("textures/entity/end_portal/end_portal.png")));
    public static final RenderType LIGHTNING = type("lightning", RenderSetup.builder(LIGHTNING_PIPELINE).sortOnUpload());
    public static final RenderType DRAGON_RAYS_QUADS = type("dragon_rays_quads", RenderSetup.builder(DRAGON_PIPELINE).sortOnUpload());
    public static final RenderType RIPPLE_ADDITIVE = type("ripple_additive", RenderSetup.builder(RIPPLE_ADDITIVE_PIPELINE));
    public static final RenderType RIPPLE_TRANSLUCENT = type("ripple_translucent", RenderSetup.builder(RIPPLE_TRANSLUCENT_PIPELINE));
    public static final RenderType RIPPLE_ELECTRIC = type("ripple_electric", RenderSetup.builder(RIPPLE_ELECTRIC_PIPELINE)
            .withTexture("Sampler0", Goety.location("textures/particle/electric_straight.png")));
    public static final RenderType CHARGE_AURA = type("charge_aura", RenderSetup.builder(CHARGE_AURA_PIPELINE)
            .withTexture("Sampler0", Goety.location("textures/particle/pixel_noise_32.png"))
            .withTexture("Sampler1", Goety.location("textures/particle/clouds_16.png"),
                    () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR)));

    private ModRenderType() {
    }

    public static RenderType wraith(Identifier texture) {
        return GoetyEntityRenderTypes.wraith(texture);
    }

    public static RenderType fire(Identifier texture) {
        return RenderTypes.entityTranslucentEmissive(texture);
    }

    public static RenderType magicBeam(Identifier texture) {
        return MAGIC_BEAM.apply(texture);
    }

    public static RenderType hole() {
        return HOLE;
    }

    public static RenderType entityTranslucentNoDepth(Identifier texture) {
        return TRANSLUCENT_ENTITIES.apply(texture);
    }

    public static RenderType getWaterStream(Identifier texture) {
        return WATER_STREAM.apply(texture);
    }

    public static RenderType eyes(Identifier texture) {
        return EYES.apply(texture);
    }

    public static RenderType enchantedBeam(Identifier texture) {
        return ENCHANTED_BEAM.apply(texture);
    }

    public static RenderType enchantSwirl(Identifier swirl, Identifier mask, float u, float v, float scaleU, float scaleV) {
        return type("enchant_swirl", RenderSetup.builder(ENCHANTED_SWIRL_PIPELINE)
                .withTexture("Sampler0", swirl).withTexture("Sampler3", mask)
                .setTextureTransform(new TextureTransform("goety:enchant_swirl",
                        () -> new Matrix4f().scale(scaleU, scaleV, 1.0F).translate(u, v, 0.0F))).sortOnUpload());
    }

    private static RenderPipeline texturedQuad(String name, Identifier shader, VertexFormat format,
                                               ColorTargetState color, DepthStencilState depth, BindGroupLayout textures) {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(Goety.location("pipeline/" + name)).withVertexShader(shader).withFragmentShader(shader)
                .withBindGroupLayout(textures).withVertexBinding(0, format).withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(color).withDepthStencilState(depth).withCull(false).build();
    }

    private static RenderPipeline coloredQuad(String name, String shader, ColorTargetState color, DepthStencilState depth, boolean cull) {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(Goety.location("pipeline/" + name)).withVertexShader(shader).withFragmentShader(shader)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(color).withDepthStencilState(depth).withCull(cull).build();
    }

    private static RenderType type(String name, RenderSetup.RenderSetupBuilder builder) {
        return RenderType.create(source(name), builder.createRenderSetup());
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        List.of(EYES_PIPELINE, ENTITY_TRANSLUCENT_PIPELINE, BEAM_PIPELINE, HOLE_PIPELINE, ENCHANTED_BEAM_PIPELINE,
                ENCHANTED_SWIRL_PIPELINE, LIGHTNING_PIPELINE, DRAGON_PIPELINE, RIPPLE_ADDITIVE_PIPELINE,
                RIPPLE_TRANSLUCENT_PIPELINE, RIPPLE_ELECTRIC_PIPELINE, CHARGE_AURA_PIPELINE, WATER_STREAM_PIPELINE)
                .forEach(event::registerPipeline);
    }

    private static String source(String name) {
        return Goety.MOD_ID + ":" + name;
    }
}
