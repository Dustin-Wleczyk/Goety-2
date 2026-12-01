package com.Polarice3.Goety.common.capabilities.witchbarter;

import com.Polarice3.Goety.common.entities.hostile.cultists.Cultist;
import com.Polarice3.Goety.init.ModAttachments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class WitchBarterProvider {
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IWitchBarter>> WITCH_BARTER =
            ModAttachments.WITCH_BARTER;

    public static boolean supports(LivingEntity entity) {
        return entity instanceof Witch || entity instanceof Cultist;
    }

    public static void loadLegacy(LivingEntity entity, ValueInput input) {
        if (supports(entity)) {
            ModAttachments.loadLegacy(entity, input, WITCH_BARTER, WitchBarterProvider::load);
        }
    }

    public static CompoundTag save(CompoundTag tag, IWitchBarter barter) {
        tag.putInt("barterTimer", barter.getTimer());
        tag.putInt("barterTraderID", barter.getTraderID());
        return tag;
    }

    public static IWitchBarter load(CompoundTag tag, IWitchBarter barter) {
        tag.getInt("barterTimer").ifPresent(barter::setTimer);
        tag.getInt("barterTraderID").ifPresent(barter::setTraderID);
        return barter;
    }

    private WitchBarterProvider() {
    }
}
