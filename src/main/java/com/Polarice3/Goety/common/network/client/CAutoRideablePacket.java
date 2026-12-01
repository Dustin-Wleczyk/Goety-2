package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.api.entities.IAutoRideable;
import net.minecraft.server.level.ServerPlayer;


public class CAutoRideablePacket implements CustomPacketPayload {
    public static final Type<CAutoRideablePacket> TYPE = new Type<>(Goety.location("channel/12"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CAutoRideablePacket> CODEC =
            StreamCodec.ofMember(CAutoRideablePacket::encode, CAutoRideablePacket::decode);

    @Override
    public Type<CAutoRideablePacket> type() {
        return TYPE;
    }

    public static void encode(CAutoRideablePacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CAutoRideablePacket decode(RegistryFriendlyByteBuf buffer) {
        return new CAutoRideablePacket();
    }

    public static void consume(CAutoRideablePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                if (playerEntity.getVehicle() instanceof IAutoRideable rideable){
                    rideable.setAutonomous(!rideable.isAutonomous());
                }
            }
        });

    }
}
