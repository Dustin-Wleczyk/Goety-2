package com.Polarice3.Goety.common.inventory;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Code based from @cnlimiter's Portable-Craft mod
 */
public class ModSaveInventory extends SavedData {
    private static final String BREWING = "WITCH_ROBE_BREW";
    private static final String LEGACY_FILE = "GoetySavedData.dat";
    static final Codec<ModSaveInventory> CODEC = WitchRobeInventory.State.CODEC.listOf()
            .optionalFieldOf(BREWING, List.of())
            .xmap(ModSaveInventory::new, ModSaveInventory::snapshot)
            .codec();
    static final SavedDataType<ModSaveInventory> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("goety", "inventory"), ModSaveInventory::new, CODEC);

    private final List<WitchRobeInventory> robes = new ArrayList<>();
    private int lastRobeId;

    private ModSaveInventory() {
    }

    private ModSaveInventory(List<WitchRobeInventory.State> states) {
        for (WitchRobeInventory.State state : states) {
            this.robes.add(new WitchRobeInventory(this::setDirty, state));
            this.lastRobeId = Math.max(this.lastRobeId, state.inventoryId());
        }
    }

    private List<WitchRobeInventory.State> snapshot() {
        return this.robes.stream().map(WitchRobeInventory::snapshot).toList();
    }

    public static ModSaveInventory get(ServerLevel level) {
        return get(level.getServer());
    }

    public static ModSaveInventory get(MinecraftServer server) {
        var storage = server.getDataStorage();
        ModSaveInventory data = storage.get(TYPE);
        if (data != null) {
            return data;
        }

        Path dataDirectory = server.getWorldPath(LevelResource.DATA);
        Path target = TYPE.id().withSuffix(".dat").resolveAgainst(dataDirectory);
        if (Files.exists(target)) {
            throw new IllegalStateException("Could not read Goety inventory " + target);
        }
        Path legacy = dataDirectory.resolve(LEGACY_FILE);
        if (!Files.exists(legacy)) {
            return storage.computeIfAbsent(TYPE);
        }

        try {
            CompoundTag original = NbtIo.readCompressed(legacy, NbtAccounter.unlimitedHeap());
            CompoundTag fixed = upgradeLegacy(original, server.getFixerUpper());
            var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            data = CODEC.parse(ops, fixed).getOrThrow();
            storage.set(TYPE, data);
            return data;
        } catch (IOException | IllegalStateException ex) {
            throw new IllegalStateException("Could not import Goety inventory " + legacy, ex);
        }
    }

    static CompoundTag upgradeLegacy(CompoundTag original, DataFixer fixer) {
        int fromVersion = NbtUtils.getDataVersion(original, 3465);
        int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        CompoundTag data = original.getCompound("data").orElseThrow(
                () -> new IllegalStateException("Legacy Goety inventory has no data compound")).copy();
        for (Tag entry : data.getListOrEmpty(BREWING)) {
            if (!(entry instanceof CompoundTag robe)) {
                throw new IllegalStateException("Invalid legacy Goety robe inventory");
            }
            var items = robe.getListOrEmpty("Items");
            for (int slot = 0; slot < items.size(); slot++) {
                CompoundTag stack = items.getCompound(slot).orElseThrow();
                int slotNumber = stack.getIntOr("Slot", 0);
                Tag fixed = fixer.update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, stack), fromVersion, currentVersion).getValue();
                if (!(fixed instanceof CompoundTag fixedStack)) {
                    throw new IllegalStateException("Invalid legacy Goety brewing item in slot " + slotNumber);
                }
                fixedStack.putByte("Slot", (byte) slotNumber);
                items.set(slot, fixedStack);
            }
        }
        return data;
    }

    public int addAndCreateWitchRobe() {
        int id = Math.incrementExact(this.lastRobeId);
        this.createRobe(id);
        return id;
    }

    public WitchRobeInventory getWitchRobeInventory(int id, LivingEntity wearer) {
        for (WitchRobeInventory robe : this.robes) {
            if (robe.getInventoryNum() == id) {
                robe.setLivingEntity(wearer);
                return robe;
            }
        }
        WitchRobeInventory robe = this.createRobe(id);
        robe.setLivingEntity(wearer);
        return robe;
    }

    private WitchRobeInventory createRobe(int id) {
        WitchRobeInventory robe = new WitchRobeInventory(this::setDirty);
        robe.setInventoryNum(id);
        this.robes.add(robe);
        this.lastRobeId = Math.max(this.lastRobeId, id);
        this.setDirty();
        return robe;
    }
}
