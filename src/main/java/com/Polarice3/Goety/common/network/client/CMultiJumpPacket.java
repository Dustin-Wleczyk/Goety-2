package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerPlayer;


/**
 * Based on DoubleJumpPacket from Aether-Redux codes: <a href="https://github.com/Zepalesque/The-Aether-Redux/blob/1.20.1/src/main/java/net/zepalesque/redux/network/packet/DoubleJumpPacket.java">...</a>
 */
public class CMultiJumpPacket implements CustomPacketPayload {
    public static final Type<CMultiJumpPacket> TYPE = new Type<>(Goety.location("channel/28"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CMultiJumpPacket> CODEC =
            StreamCodec.ofMember(CMultiJumpPacket::encode, CMultiJumpPacket::decode);

    @Override
    public Type<CMultiJumpPacket> type() {
        return TYPE;
    }


    public static void encode(CMultiJumpPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CMultiJumpPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CMultiJumpPacket();
    }

    public static void consume(CMultiJumpPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();
            if (playerEntity != null) {
                SEHelper.doubleJump(playerEntity);
            }

        });

    }
}
