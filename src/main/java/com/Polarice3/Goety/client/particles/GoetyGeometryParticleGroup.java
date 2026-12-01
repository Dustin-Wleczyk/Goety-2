package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModRenderType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyGeometryParticleGroup extends ParticleGroup<Particle> {
    public static final ParticleRenderType SOUL = new ParticleRenderType("goety:soul", "S");
    public static final ParticleRenderType DITHER_SMOKE = new ParticleRenderType("goety:dither_smoke", "D");
    public static final ParticleRenderType GOD_RAY = new ParticleRenderType("goety:god_ray", "G");
    public static final ParticleRenderType DRAGON_RAY = new ParticleRenderType("goety:dragon_ray", "R");

    public static final ParticleRenderType SPRITE_MESH = new ParticleRenderType("goety:sprite_mesh", "M");
    public static final ParticleRenderType WIND_TRAIL = new ParticleRenderType("goety:wind_trail", "T");
    public static final ParticleRenderType GATHERING_TRAIL = new ParticleRenderType("goety:gathering_trail", "C");
    public static final ParticleRenderType WATER_STREAM = new ParticleRenderType("goety:water_stream", "W");

    private static final DepthStencilState READ_DEPTH = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    private static final BindGroupLayout SAMPLER3 = BindGroupLayout.builder()
            .withUniform("Sampler3", UniformType.COMBINED_IMAGE_SAMPLER).build();
    private static final RenderPipeline SOUL_PIPELINE = particlePipeline("soul_particle")
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
            .withDepthStencilState(READ_DEPTH).build();
    private static final RenderPipeline SMOKE_PIPELINE = particlePipeline("dither_smoke")
            .withBindGroupLayout(SAMPLER3).withDepthStencilState(DepthStencilState.DEFAULT).build();
    private static final RenderPipeline GOD_RAY_PIPELINE = RenderPipeline.builder(RenderPipelines.LIGHTNING_SNIPPET)
            .withLocation(Goety.location("pipeline/god_ray")).withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(new BlendFunction(
                    BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE)))
            .withDepthStencilState(READ_DEPTH).withCull(false).build();

    private static final RenderType SOUL_RENDER = RenderType.create("goety:soul_particle", RenderSetup.builder(SOUL_PIPELINE)
            .withTexture("Sampler0", texture("soul_leader")).withTexture("Sampler1", texture("soul_trail"))
            .createRenderSetup());
    private static final RenderType SMOKE_RENDER = RenderType.create("goety:dither_smoke", RenderSetup.builder(SMOKE_PIPELINE)
            .withTexture("Sampler0", texture("clouds_64")).withTexture("Sampler1", texture("clouds_64_skull"))
            .withTexture("Sampler3", texture("tiling_noise_high_freq")).createRenderSetup());
    private static final RenderType GOD_RAY_RENDER = RenderType.create("goety:god_ray",
            RenderSetup.builder(GOD_RAY_PIPELINE).createRenderSetup());

    private static final RenderType SPRITE_MESH_RENDER = RenderType.create("goety:sprite_mesh",
            RenderSetup.builder(RenderPipelines.OPAQUE_PARTICLE)
                    .withTexture("Sampler0", TextureAtlas.LOCATION_PARTICLES).useLightmap().createRenderSetup());

    private enum Format {
        COLOR, PARTICLE, ENTITY
    }

    interface Drawable {
        default boolean shouldCull() {
            return true;
        }

        void render(VertexConsumer vertices, Camera camera, float partialTick);
    }

    private final RenderType renderType;
    private final Format format;

    private GoetyGeometryParticleGroup(ParticleEngine engine, RenderType renderType, Format format) {
        super(engine);
        this.renderType = renderType;
        this.format = format;
    }

    @SubscribeEvent
    public static void registerGroups(RegisterParticleGroupsEvent event) {
        event.register(SOUL, engine -> new GoetyGeometryParticleGroup(engine, SOUL_RENDER, Format.PARTICLE));
        event.register(DITHER_SMOKE, engine -> new GoetyGeometryParticleGroup(engine, SMOKE_RENDER, Format.PARTICLE));
        event.register(GOD_RAY, engine -> new GoetyGeometryParticleGroup(engine, GOD_RAY_RENDER, Format.COLOR));
        event.register(DRAGON_RAY, engine -> new GoetyGeometryParticleGroup(engine, ModRenderType.DRAGON_RAYS_QUADS, Format.COLOR));
        event.register(SPRITE_MESH, engine -> new GoetyGeometryParticleGroup(engine, SPRITE_MESH_RENDER, Format.PARTICLE));
        event.register(WIND_TRAIL, engine -> new GoetyGeometryParticleGroup(engine,
                RenderTypes.entityTranslucent(texture("trail")), Format.ENTITY));
        event.register(GATHERING_TRAIL, engine -> new GoetyGeometryParticleGroup(engine,
                RenderTypes.entityTranslucent(texture("gathering_trail")), Format.ENTITY));
        event.register(WATER_STREAM, engine -> new GoetyGeometryParticleGroup(engine,
                ModRenderType.getWaterStream(texture("water_stream")), Format.ENTITY));
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SOUL_PIPELINE);
        event.registerPipeline(SMOKE_PIPELINE);
        event.registerPipeline(GOD_RAY_PIPELINE);
    }

    @Override
    public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float delta) {
        var capture = new Geometry();
        for (Particle particle : this.particles) {
            Drawable drawable = (Drawable) particle;
            if (!drawable.shouldCull() || frustum.isVisible(particle.getBoundingBox())) {
                drawable.render(capture, camera, delta);
            }
        }
        List<Vertex> vertices = List.copyOf(capture.vertices);
        return (collector, cameraState) -> {
            if (!vertices.isEmpty()) {
                collector.submitCustomGeometry(new PoseStack(), this.renderType, (pose, consumer) -> {
                    for (Vertex vertex : vertices) {
                        consumer.addVertex(pose, vertex.x, vertex.y, vertex.z).setColor(vertex.color);
                        if (this.format != Format.COLOR) {
                            consumer.setUv(vertex.u, vertex.v).setUv2(vertex.lightU, vertex.lightV);
                        }
                        if (this.format == Format.ENTITY) {
                            consumer.setUv1(vertex.overlayU, vertex.overlayV)
                                    .setNormal(vertex.normalX, vertex.normalY, vertex.normalZ);
                        }
                    }
                });
            }
        };
    }

    private static Identifier texture(String name) {
        return Goety.location("textures/particle/" + name + ".png");
    }

    private static RenderPipeline.Builder particlePipeline(String shaderName) {
        Identifier shader = Goety.location("core/" + shaderName);
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(Goety.location("pipeline/" + shaderName)).withVertexShader(shader).withFragmentShader(shader)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1).withCull(false)
                .withVertexBinding(0, DefaultVertexFormat.PARTICLE).withPrimitiveTopology(PrimitiveTopology.QUADS);
    }

    private static final class Vertex {
        private final float x;
        private final float y;
        private final float z;
        private int color = -1;
        private float u;
        private float v;
        private int lightU;
        private int lightV;
        private int overlayU;
        private int overlayV;
        private float normalX;
        private float normalY;
        private float normalZ;

        private Vertex(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class Geometry implements VertexConsumer {
        private final List<Vertex> vertices = new ArrayList<>();
        private Vertex last;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.last = new Vertex(x, y, z);
            this.vertices.add(this.last);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return setColor(ARGB.color(alpha, red, green, blue));
        }

        @Override
        public VertexConsumer setColor(int color) {
            this.last.color = color;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.last.u = u;
            this.last.v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.last.lightU = u;
            this.last.lightV = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.last.overlayU = u;
            this.last.overlayV = v;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            throw new UnsupportedOperationException("Particle geometry has no UV3");
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.last.normalX = x;
            this.last.normalY = y;
            this.last.normalZ = z;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            throw new UnsupportedOperationException("Particle geometry has no line width");
        }
    }
}
