package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.server.level.ServerPlayer;


public class CSetLichMode implements CustomPacketPayload {
    public static final Type<CSetLichMode> TYPE = new Type<>(Goety.location("channel/17"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSetLichMode> CODEC =
            StreamCodec.ofMember(CSetLichMode::encode, CSetLichMode::decode);

    @Override
    public Type<CSetLichMode> type() {
        return TYPE;
    }


    public static void encode(CSetLichMode packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CSetLichMode decode(RegistryFriendlyByteBuf buffer) {
        return new CSetLichMode();
    }

    public static void consume(CSetLichMode packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();
            if (playerEntity != null && LichdomHelper.isLich(playerEntity)) {
                LichdomHelper.setLichMode(playerEntity, !LichdomHelper.isInLichMode(playerEntity));
            }
        });

    }
}
