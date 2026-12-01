package com.Polarice3.Goety.common.advancements;

import com.Polarice3.Goety.Goety;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.KilledTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCriteriaTriggers {
    private static final DeferredRegister<CriterionTrigger<?>> TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, Goety.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, KilledTrigger> SERVANT_KILLED_ENTITY =
            TYPES.register("servant_killed_entity", KilledTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> SERVANT_RAID_VICTORY =
            TYPES.register("servant_raid_victory", PlayerTrigger::new);

    private ModCriteriaTriggers() {
    }

    public static void init(IEventBus bus) {
        TYPES.register(bus);
    }
}
