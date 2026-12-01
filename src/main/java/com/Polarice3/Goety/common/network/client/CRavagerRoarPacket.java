package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.entities.neutral.IRavager;
import net.minecraft.server.level.ServerPlayer;


public class CRavagerRoarPacket implements CustomPacketPayload {
    public static final Type<CRavagerRoarPacket> TYPE = new Type<>(Goety.location("channel/11"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CRavagerRoarPacket> CODEC =
            StreamCodec.ofMember(CRavagerRoarPacket::encode, CRavagerRoarPacket::decode);

    @Override
    public Type<CRavagerRoarPacket> type() {
        return TYPE;
    }

    public static void encode(CRavagerRoarPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CRavagerRoarPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CRavagerRoarPacket();
    }

    public static void consume(CRavagerRoarPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                if (playerEntity.getVehicle() instanceof IRavager ravager){
                    ravager.forceRoar();
                }
            }
        });

    }
}
