package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Based on @TeamTwilight's <a href="https://github.com/TeamTwilight/twilightforest/blob/1.20.x/src/main/java/twilightforest/client/model/block/leaves/BakedLeavesModel.java">leaves model</a>.
 */
public class BakedLeavesModel extends DelegateBlockStateModel {
    private final boolean alwaysCutout;
    private final Map<BlockStateModelPart, LeavesPart> parts = Collections.synchronizedMap(new IdentityHashMap<>());

    public BakedLeavesModel(BlockStateModel model, boolean alwaysCutout) {
        super(model);
        this.alwaysCutout = alwaysCutout;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
        int start = output.size();
        super.collectParts(level, pos, state, random, output);
        this.replaceParts(output, start);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        int start = output.size();
        super.collectParts(random, output);
        this.replaceParts(output, start);
    }

    private void replaceParts(List<BlockStateModelPart> output, int start) {
        boolean cutout = this.alwaysCutout || Minecraft.getInstance().options.cutoutLeaves().get();
        for (int i = start; i < output.size(); i++) {
            LeavesPart part = this.parts.computeIfAbsent(output.get(i), LeavesPart::new);
            output.set(i, cutout ? part.cutout : part.solid);
        }
    }

    @Override
    public int materialFlags() {
        return super.materialFlags() & ~BakedQuad.FLAG_TRANSLUCENT;
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return super.materialFlags(level, pos, state) & ~BakedQuad.FLAG_TRANSLUCENT;
    }

    private static class LeavesPart {
        final BlockStateModelPart solid;
        final BlockStateModelPart cutout;

        LeavesPart(BlockStateModelPart source) {
            this.solid = new LayerPart(source, ChunkSectionLayer.SOLID);
            this.cutout = new LayerPart(source, ChunkSectionLayer.CUTOUT);
        }
    }

    private static final class LayerPart implements BlockStateModelPart {
        private final BlockStateModelPart source;
        private final List<List<BakedQuad>> quads;

        LayerPart(BlockStateModelPart source, ChunkSectionLayer layer) {
            this.source = source;
            this.quads = java.util.stream.IntStream.rangeClosed(0, Direction.values().length)
                    .mapToObj(index -> index == Direction.values().length ? null : Direction.values()[index])
                    .map(direction -> source.getQuads(direction).stream().map(quad -> withLayer(quad, layer)).toList()).toList();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return this.quads.get(direction == null ? Direction.values().length : direction.ordinal());
        }

        @Override
        public boolean useAmbientOcclusion() {
            return this.source.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion() {
            return this.source.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial() {
            return this.source.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return this.source.materialFlags() & ~BakedQuad.FLAG_TRANSLUCENT;
        }

        private static BakedQuad withLayer(BakedQuad quad, ChunkSectionLayer layer) {
            BakedQuad.MaterialInfo original = quad.materialInfo();
            BakedQuad.MaterialInfo material = new BakedQuad.MaterialInfo(original.sprite(), layer,
                    original.itemRenderType(), original.itemGlintRenderType(), original.itemGlintSpecialRenderType(),
                    original.tintIndex(), original.shadeDirectionOverride(), original.lightEmission(), original.ambientOcclusion());
            return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                    quad.direction(), material, quad.bakedNormals(), quad.bakedColors());
        }
    }
}
