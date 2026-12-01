package com.Polarice3.Goety.common.world.data;

import com.Polarice3.Goety.Goety;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChunkLoadData extends SavedData {
    private static final String LEGACY_FILE = "goety_chunk_load_data.dat";
    private static final Codec<Position> POSITION_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("X").forGetter(position -> position.pos().getX()),
            Codec.INT.fieldOf("Y").forGetter(position -> position.pos().getY()),
            Codec.INT.fieldOf("Z").forGetter(position -> position.pos().getZ()),
            Codec.INT.fieldOf("Radius").forGetter(Position::radius)
    ).apply(instance, (x, y, z, radius) -> new Position(new BlockPos(x, y, z), radius)));
    private static final Codec<ChunkLoadData> CODEC = POSITION_CODEC.listOf()
            .optionalFieldOf("Positions", List.of())
            .xmap(ChunkLoadData::new, ChunkLoadData::positions)
            .codec();
    private static final SavedDataType<ChunkLoadData> TYPE =
            new SavedDataType<>(Goety.location("chunk_load_data"), ChunkLoadData::new, CODEC);

    private final Map<BlockPos, Integer> ticketPositions = new HashMap<>();

    private ChunkLoadData() {
    }

    private ChunkLoadData(List<Position> positions) {
        for (Position position : positions) {
            this.ticketPositions.put(position.pos(), position.radius());
        }
    }

    private List<Position> positions() {
        return this.ticketPositions.entrySet().stream()
                .map(entry -> new Position(entry.getKey(), entry.getValue()))
                .toList();
    }

    public void addPosition(BlockPos pos, int radius) {
        this.ticketPositions.put(pos.immutable(), radius);
        this.setDirty();
    }

    public void removePosition(BlockPos pos) {
        if (this.ticketPositions.remove(pos) != null) {
            this.setDirty();
        }
    }

    public Map<BlockPos, Integer> getPositions() {
        return this.ticketPositions;
    }

    public boolean hasPosition(BlockPos pos) {
        return this.ticketPositions.containsKey(pos);
    }

    public static ChunkLoadData get(ServerLevel level) {
        var storage = level.getDataStorage();
        ChunkLoadData data = storage.get(TYPE);
        if (data != null) {
            return data;
        }

        Path world = level.getServer().getWorldPath(LevelResource.ROOT);
        Path dataDirectory = DimensionType.getStorageFolder(level.dimension(), world).resolve("data");
        Path target = TYPE.id().withSuffix(".dat").resolveAgainst(dataDirectory);
        if (Files.exists(target)) {
            throw new IllegalStateException("Could not read Goety chunk data " + target);
        }

        Path legacy = dataDirectory.resolve(LEGACY_FILE);
        if (!Files.exists(legacy)) {
            Path oldDimension = world;
            if (level.dimension().equals(Level.NETHER)) {
                oldDimension = world.resolve("DIM-1");
            } else if (level.dimension().equals(Level.END)) {
                oldDimension = world.resolve("DIM1");
            }
            legacy = oldDimension.resolve("data").resolve(LEGACY_FILE);
            if (!Files.exists(legacy) || (oldDimension.equals(world) && !level.dimension().equals(Level.OVERWORLD))) {
                return storage.computeIfAbsent(TYPE);
            }
        }

        try {
            var saved = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap());
            var original = saved.getCompound("data").orElseThrow(
                    () -> new IllegalStateException("Legacy Goety chunk data has no data compound"));
            data = CODEC.parse(NbtOps.INSTANCE, original).getOrThrow();
            storage.set(TYPE, data);
            return data;
        } catch (IOException | IllegalStateException ex) {
            throw new IllegalStateException("Could not import Goety chunk data " + legacy, ex);
        }
    }

    private record Position(BlockPos pos, int radius) {
    }
}
