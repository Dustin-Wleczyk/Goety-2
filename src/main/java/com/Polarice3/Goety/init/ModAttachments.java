package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.capabilities.lichdom.ILichdom;
import com.Polarice3.Goety.common.capabilities.lichdom.LichImp;
import com.Polarice3.Goety.common.capabilities.misc.IMisc;
import com.Polarice3.Goety.common.capabilities.misc.MiscImp;
import com.Polarice3.Goety.common.capabilities.soulenergy.ISoulEnergy;
import com.Polarice3.Goety.common.capabilities.soulenergy.SEImp;
import com.Polarice3.Goety.common.capabilities.witchbarter.IWitchBarter;
import com.Polarice3.Goety.common.capabilities.witchbarter.WitchBarterImp;
import com.Polarice3.Goety.common.capabilities.witchbarter.WitchBarterProvider;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Goety.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ISoulEnergy>> SOUL_ENERGY =
            register("soulenergy", SEImp::new, SEHelper::load, SEHelper::save);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ILichdom>> LICHDOM =
            register("lichdom", LichImp::new, LichdomHelper::load, LichdomHelper::save);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IMisc>> MISC =
            register("misc", MiscImp::new, MiscCapHelper::load, MiscCapHelper::save);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<IWitchBarter>> WITCH_BARTER =
            register("witchbarter", WitchBarterImp::new, WitchBarterProvider::load, WitchBarterProvider::save);

    private static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> register(
            String id, Supplier<T> factory, BiConsumer<CompoundTag, T> read, BiFunction<CompoundTag, T, CompoundTag> write) {
        return TYPES.register(id, () -> AttachmentType.builder(factory)
                .serialize(new IAttachmentSerializer<T>() {
                    @Override
                    public T read(IAttachmentHolder holder, ValueInput input) {
                        T value = factory.get();
                        input.read("data", CompoundTag.CODEC).ifPresent(tag -> read.accept(tag, value));
                        return value;
                    }

                    @Override
                    public boolean write(T value, ValueOutput output) {
                        output.store("data", CompoundTag.CODEC, write.apply(new CompoundTag(), value));
                        return true;
                    }
                }).build());
    }

    public static <T> void loadLegacy(Entity entity, ValueInput input,
                                      DeferredHolder<AttachmentType<?>, AttachmentType<T>> type,
                                      BiConsumer<CompoundTag, T> read) {
        if (!entity.hasData(type)) {
            input.child("ForgeCaps").flatMap(caps -> caps.read(type.getId().toString(), CompoundTag.CODEC))
                    .ifPresent(tag -> read.accept(tag, entity.getData(type)));
        }
    }

    private ModAttachments() {
    }
}
