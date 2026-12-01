package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.capabilities.misc.MiscProvider;
import com.Polarice3.Goety.common.capabilities.witchbarter.WitchBarterProvider;
import com.Polarice3.Goety.mixin.AttachmentHolderAccess;
import com.Polarice3.Goety.mixin.EntitySaveDataAccess;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;

public final class EntitySaveData {
    public static final Codec<BlockPos> SAVED_BLOCK_POS = Codec.withAlternative(BlockPos.CODEC,
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.INT.fieldOf("X").forGetter(BlockPos::getX),
                    Codec.INT.fieldOf("Y").forGetter(BlockPos::getY),
                    Codec.INT.fieldOf("Z").forGetter(BlockPos::getZ)
            ).apply(instance, BlockPos::new)));
    private static final MapCodec<CompoundTag> FIELDS = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);
    private static final int ANY_NUMERIC_TAG = 99;

    private EntitySaveData() {
    }

    @SuppressWarnings("deprecation")
    public static CompoundTag read(ValueInput input) {
        return input.read(FIELDS).orElseGet(CompoundTag::new);
    }

    public static boolean contains(CompoundTag tag, String key, int type) {
        Tag found = tag.get(key);
        return found != null && (found.getId() == type || type == ANY_NUMERIC_TAG && found instanceof NumericTag);
    }

    public static void saveAdditional(Entity entity, CompoundTag target) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        ((EntitySaveDataAccess) entity).goety$addAdditionalSaveData(output);
        target.merge(output.buildResult());
    }

    public static void loadAdditional(Entity entity, CompoundTag source) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), source);
        ((EntitySaveDataAccess) entity).goety$readAdditionalSaveData(input);
    }

    public static void saveAttachments(Entity entity, CompoundTag target) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.serializeAttachments(output);
        if (!output.isEmpty()) {
            target.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, output.buildResult());
        }
    }

    public static void loadAttachments(LivingEntity entity, CompoundTag source) {
        var input = TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), source);
        input.child(AttachmentHolder.ATTACHMENTS_NBT_KEY).ifPresent(((AttachmentHolderAccess) entity)::goety$deserializeAttachments);
        MiscProvider.loadLegacy(entity, input);
        WitchBarterProvider.loadLegacy(entity, input);
    }
}
