package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.List;

/**
 * The block previews follow the render types in Lothrazar's FLib 1.20.1.
 */
@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class BlockRenderType {
    private static final DepthStencilState OVERLAY_DEPTH = new DepthStencilState(CompareOp.ALWAYS_PASS, false);
    private static final ColorTargetState ADDITIVE = new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE));

    private static final RenderPipeline LASER_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Goety.location("pipeline/block_beam"))
            .withVertexShader("core/position_tex_color").withFragmentShader("core/position_tex_color")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS).withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withCull(false).withDepthStencilState(OVERLAY_DEPTH)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    private static final RenderPipeline BLOCK_PREVIEW_PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
            .withShaderDefine("PER_FACE_LIGHTING").withBindGroupLayout(BindGroupLayouts.SAMPLER1)
            .withLocation(Goety.location("pipeline/fake_block")).withColorTargetState(ADDITIVE)
            .withDepthStencilState(OVERLAY_DEPTH).build();
    private static final RenderPipeline COLOURED_CUBE_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(Goety.location("pipeline/coloured_cube"))
            .withVertexShader("core/position_color").withFragmentShader("core/position_color")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(true).withColorTargetState(ADDITIVE).withDepthStencilState(OVERLAY_DEPTH).build();
    private static final RenderPipeline TOMB_LINES_PIPELINE = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withLocation(Goety.location("pipeline/tomb_lines")).withDepthStencilState(OVERLAY_DEPTH)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();

    public static final Identifier BEAM = Goety.location("textures/particle/block_beam.png");
    public static final RenderType LASER_MAIN_BEAM = type("block_beam", RenderSetup.builder(LASER_PIPELINE)
            .withTexture("Sampler0", BEAM));
    public static final RenderType FAKE_BLOCK = type("fake_block", RenderSetup.builder(BLOCK_PREVIEW_PIPELINE)
            .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS).useLightmap().useOverlay());
    public static final RenderType COLOURED_CUBE = type("coloured_cube", RenderSetup.builder(COLOURED_CUBE_PIPELINE));
    public static final RenderType TOMB_LINES = type("tomb_lines", RenderSetup.builder(TOMB_LINES_PIPELINE));

    private BlockRenderType() {
    }

    private static RenderType type(String name, RenderSetup.RenderSetupBuilder setup) {
        return RenderType.create(Goety.MOD_ID + ":" + name,
                setup.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup());
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        List.of(LASER_PIPELINE, BLOCK_PREVIEW_PIPELINE, COLOURED_CUBE_PIPELINE, TOMB_LINES_PIPELINE)
                .forEach(event::registerPipeline);
    }
}
