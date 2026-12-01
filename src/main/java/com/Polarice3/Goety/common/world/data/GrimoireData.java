package com.Polarice3.Goety.common.world.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GrimoireData extends SavedData {
    static final Codec<GrimoireData> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, CompoundTag.CODEC)
            .optionalFieldOf("Players", Map.of())
            .xmap(GrimoireData::new, data -> data.grimoireLists)
            .codec();
    static final SavedDataType<GrimoireData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("goety", "grimoire_data"), GrimoireData::new, CODEC);

    private final Map<UUID, CompoundTag> grimoireLists;

    private GrimoireData() {
        this(Map.of());
    }

    private GrimoireData(Map<UUID, CompoundTag> lists) {
        this.grimoireLists = new HashMap<>(lists);
    }

    public static GrimoireData get(ServerLevel level) {
        var server = level.getServer();
        var storage = server.getDataStorage();
        GrimoireData data = storage.get(TYPE);
        if (data != null) {
            return data;
        }

        Path dataDirectory = server.getWorldPath(LevelResource.DATA);
        Path target = TYPE.id().withSuffix(".dat").resolveAgainst(dataDirectory);
        if (Files.exists(target)) {
            throw new IllegalStateException("Could not read Goety Grimoire data " + target);
        }
        Path legacy = dataDirectory.resolve("goety_grimoire_data.dat");
        if (!Files.exists(legacy)) {
            return storage.computeIfAbsent(TYPE);
        }

        try {
            var saved = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap());
            var original = saved.getCompound("data").orElseThrow(
                    () -> new IllegalStateException("Legacy Goety Grimoire has no data compound"));
            data = CODEC.parse(NbtOps.INSTANCE, original).getOrThrow();
            storage.set(TYPE, data);
            return data;
        } catch (IOException | IllegalStateException ex) {
            throw new IllegalStateException("Could not import Goety Grimoire data " + legacy, ex);
        }
    }

    public CompoundTag getPlayerLists(UUID playerUUID) {
        CompoundTag data = this.grimoireLists.get(playerUUID);
        return data == null ? new CompoundTag() : data.copy();
    }

    public void setPlayerLists(UUID playerUUID, CompoundTag listsData) {
        this.grimoireLists.put(playerUUID, listsData.copy());
        this.setDirty();
    }

    public void removePlayerLists(UUID playerUUID) {
        if (this.grimoireLists.remove(playerUUID) != null) {
            this.setDirty();
        }
    }

    public boolean hasPlayerData(UUID playerUUID) {
        return this.grimoireLists.containsKey(playerUUID);
    }
}
