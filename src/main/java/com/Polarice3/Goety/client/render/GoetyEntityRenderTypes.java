package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.Function;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyEntityRenderTypes {
    private static final RenderPipeline WRAITH_PIPELINE = RenderPipeline.builder(
                    RenderPipelines.ENTITY_NO_LIGHTMAP_SNIPPET, RenderPipelines.EYES_SNIPPET)
            .withLocation(Goety.location("pipeline/wraith"))
            .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withCull(false).build();
    private static final OitPipelineSet OIT_WRAITH = OitPipelineSet.builder(Goety.location("wraith"),
                    RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET, RenderPipelines.EYES_SNIPPET)
                            .withShaderDefine("OIT_ADDITIVE").withCull(false))
            .build();
    private static final Function<Identifier, RenderType> WRAITH = Util.memoize(texture ->
            RenderType.create("goety:wraith", RenderSetup.builder(WRAITH_PIPELINE)
                    .withTexture("Sampler0", texture).setOitPipelines(OIT_WRAITH).createRenderSetup()));

    private GoetyEntityRenderTypes() {
    }

    public static RenderType wraith(Identifier texture) {
        return WRAITH.apply(texture);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(WRAITH_PIPELINE);
        event.registerOitPipelineSet(OIT_WRAITH);
    }
}
