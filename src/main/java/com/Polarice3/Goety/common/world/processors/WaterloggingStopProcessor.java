package com.Polarice3.Goety.common.world.processors;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * Based from @TelepathicGrunt's codes "<a href="https://github.com/TelepathicGrunt/RepurposedStructures/blob/1.19.0-Forge/src/main/java/com/telepathicgrunt/repurposedstructures/world/processors/WaterloggingFixProcessor.java">...</a>".
 */
public class WaterloggingStopProcessor implements StructureProcessor {

    public static final MapCodec<WaterloggingStopProcessor> CODEC = MapCodec.unit(WaterloggingStopProcessor::new);

    private WaterloggingStopProcessor() {
    }

    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader levelReader, BlockPos pos, BlockPos pos2, StructureTemplate.StructureBlockInfo infoIn1, StructureTemplate.StructureBlockInfo infoIn2, StructurePlaceSettings settings, StructureTemplate template) {
        if(!infoIn2.state().getFluidState().isEmpty()) {
            if(levelReader instanceof WorldGenRegion worldGenRegion && !worldGenRegion.getCenter().equals(ChunkPos.containing(infoIn2.pos()))) {
                return infoIn2;
            }

            ChunkAccess chunk = levelReader.getChunk(infoIn2.pos());
            int minY = chunk.getMinY();
            int maxY = (chunk.getMaxY() + 1);
            int currentY = infoIn2.pos().getY();
            if(currentY >= minY && currentY <= maxY) {
                ((LevelAccessor) levelReader).scheduleTick(infoIn2.pos(), infoIn2.state().getBlock(), 0);
            }
        }
        return infoIn2;
    }

    @Override
    public MapCodec<WaterloggingStopProcessor> codec() {
        return CODEC;
    }
}
