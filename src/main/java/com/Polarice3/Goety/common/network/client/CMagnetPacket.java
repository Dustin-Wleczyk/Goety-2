package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.magic.cantrips.MagnetCantrip;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.server.level.ServerPlayer;


public class CMagnetPacket implements CustomPacketPayload {
    public static final Type<CMagnetPacket> TYPE = new Type<>(Goety.location("channel/16"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CMagnetPacket> CODEC =
            StreamCodec.ofMember(CMagnetPacket::encode, CMagnetPacket::decode);

    @Override
    public Type<CMagnetPacket> type() {
        return TYPE;
    }

    public static void encode(CMagnetPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CMagnetPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CMagnetPacket();
    }

    public static void consume(CMagnetPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                if (LichdomHelper.isLich(playerEntity)) {
                    new MagnetCantrip().callItems(playerEntity);
                }
            }
        });

    }
}
