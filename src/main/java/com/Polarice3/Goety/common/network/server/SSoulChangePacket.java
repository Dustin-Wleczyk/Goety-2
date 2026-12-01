package com.Polarice3.Goety.common.network.server;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.client.gui.overlay.SoulChangePopup;


public class SSoulChangePacket implements CustomPacketPayload {
    public static final Type<SSoulChangePacket> TYPE = new Type<>(Goety.location("channel/64"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SSoulChangePacket> CODEC =
            StreamCodec.ofMember(SSoulChangePacket::encode, SSoulChangePacket::decode);

    @Override
    public Type<SSoulChangePacket> type() {
        return TYPE;
    }

    private final int amount;

    public SSoulChangePacket(int amount) {
        this.amount = amount;
    }

    public static void encode(SSoulChangePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.amount);
    }

    public static SSoulChangePacket decode(RegistryFriendlyByteBuf buffer) {
        return new SSoulChangePacket(buffer.readVarInt());
    }

    public static final class ClientHandler {
        public static void consume(SSoulChangePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    SoulChangePopup.push(packet.amount);
                }
            });

        }
    }
}
