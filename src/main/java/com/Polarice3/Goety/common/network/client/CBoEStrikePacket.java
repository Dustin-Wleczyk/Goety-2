package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.equipment.BladeOfEnderItem;
import net.minecraft.server.level.ServerPlayer;


public class CBoEStrikePacket implements CustomPacketPayload {
    public static final Type<CBoEStrikePacket> TYPE = new Type<>(Goety.location("channel/14"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CBoEStrikePacket> CODEC =
            StreamCodec.ofMember(CBoEStrikePacket::encode, CBoEStrikePacket::decode);

    @Override
    public Type<CBoEStrikePacket> type() {
        return TYPE;
    }

    public static void encode(CBoEStrikePacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CBoEStrikePacket decode(RegistryFriendlyByteBuf buffer) {
        return new CBoEStrikePacket();
    }

    public static void consume(CBoEStrikePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                BladeOfEnderItem.strike(playerEntity.level(), playerEntity);
            }
        });

    }
}
