package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.server.level.ServerPlayer;


public class CSetLichNightVisionMode implements CustomPacketPayload {
    public static final Type<CSetLichNightVisionMode> TYPE = new Type<>(Goety.location("channel/18"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSetLichNightVisionMode> CODEC =
            StreamCodec.ofMember(CSetLichNightVisionMode::encode, CSetLichNightVisionMode::decode);

    @Override
    public Type<CSetLichNightVisionMode> type() {
        return TYPE;
    }


    public static void encode(CSetLichNightVisionMode packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CSetLichNightVisionMode decode(RegistryFriendlyByteBuf buffer) {
        return new CSetLichNightVisionMode();
    }

    public static void consume(CSetLichNightVisionMode packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();
            if (playerEntity != null && LichdomHelper.isLich(playerEntity) && MainConfig.LichNightVision.get()) {
                LichdomHelper.setNightVision(playerEntity, !LichdomHelper.nightVision(playerEntity));
            }
        });

    }
}
