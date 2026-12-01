package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.Goety;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyParticleLayers {
    private static final DepthStencilState READ_DEPTH = new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false);
    private static final RenderPipeline ADDITIVE_PIPELINE = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(Goety.location("pipeline/additive_particle"))
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
            .withDepthStencilState(READ_DEPTH).build();
    private static final RenderPipeline CLOUD_PIPELINE = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(Goety.location("pipeline/translucent_cloud"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(READ_DEPTH).build();
    private static final OitPipelineSet OIT_ADDITIVE = OitPipelineSet.builder(Goety.location("additive_particle"),
            RenderPipeline.builder(RenderPipelines.OIT_PARTICLE_SNIPPET).withShaderDefine("OIT_ADDITIVE")).build();

    public static final SingleQuadParticle.Layer ADDITIVE = new SingleQuadParticle.Layer(true,
            TextureAtlas.LOCATION_PARTICLES, ADDITIVE_PIPELINE, OIT_ADDITIVE);
    public static final SingleQuadParticle.Layer CLOUD = new SingleQuadParticle.Layer(true,
            TextureAtlas.LOCATION_PARTICLES, CLOUD_PIPELINE, RenderPipelines.OIT_PARTICLE);

    private GoetyParticleLayers() {
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ADDITIVE_PIPELINE);
        event.registerPipeline(CLOUD_PIPELINE);
        event.registerOitPipelineSet(OIT_ADDITIVE);
    }
}
