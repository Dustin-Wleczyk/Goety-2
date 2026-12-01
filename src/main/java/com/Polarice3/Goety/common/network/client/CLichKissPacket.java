package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.magic.cantrips.LichKissCantrip;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.server.level.ServerPlayer;


public class CLichKissPacket implements CustomPacketPayload {
    public static final Type<CLichKissPacket> TYPE = new Type<>(Goety.location("channel/15"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CLichKissPacket> CODEC =
            StreamCodec.ofMember(CLichKissPacket::encode, CLichKissPacket::decode);

    @Override
    public Type<CLichKissPacket> type() {
        return TYPE;
    }

    public static void encode(CLichKissPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CLichKissPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CLichKissPacket();
    }

    public static void consume(CLichKissPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                if (LichdomHelper.isLich(playerEntity)) {
                    new LichKissCantrip().sendRay(playerEntity);
                }
            }
        });

    }
}
