package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.TicketType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTicketTypes {
    public static final DeferredRegister<TicketType> TYPES = DeferredRegister.create(Registries.TICKET_TYPE, Goety.MOD_ID);
    private static final int LOAD_AND_TICK = TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION
            | TicketType.FLAG_KEEP_DIMENSION_ACTIVE | TicketType.FLAG_CAN_EXPIRE_IF_UNLOADED;
    public static final DeferredHolder<TicketType, TicketType> SERVANT = TYPES.register("servant", () -> new TicketType(40L, LOAD_AND_TICK));
    public static final DeferredHolder<TicketType, TicketType> BLOCK = TYPES.register("block", () -> new TicketType(20L, LOAD_AND_TICK));

    private ModTicketTypes() {
    }
}
