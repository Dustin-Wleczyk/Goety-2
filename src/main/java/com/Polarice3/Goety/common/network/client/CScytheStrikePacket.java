package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.equipment.DeathScytheItem;
import net.minecraft.server.level.ServerPlayer;


public class CScytheStrikePacket implements CustomPacketPayload {
    public static final Type<CScytheStrikePacket> TYPE = new Type<>(Goety.location("channel/13"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CScytheStrikePacket> CODEC =
            StreamCodec.ofMember(CScytheStrikePacket::encode, CScytheStrikePacket::decode);

    @Override
    public Type<CScytheStrikePacket> type() {
        return TYPE;
    }

    public static void encode(CScytheStrikePacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CScytheStrikePacket decode(RegistryFriendlyByteBuf buffer) {
        return new CScytheStrikePacket();
    }

    public static void consume(CScytheStrikePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                DeathScytheItem.strike(playerEntity.level(), playerEntity);
            }
        });

    }
}
