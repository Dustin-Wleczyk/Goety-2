package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.core.BlockPos;


public class SSoulExplodePacket implements CustomPacketPayload {
    public static final Type<SSoulExplodePacket> TYPE = new Type<>(Goety.location("channel/47"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SSoulExplodePacket> CODEC =
            StreamCodec.ofMember(SSoulExplodePacket::encode, SSoulExplodePacket::decode);

    @Override
    public Type<SSoulExplodePacket> type() {
        return TYPE;
    }

    private final BlockPos blockPos;
    private final int radius;

    public SSoulExplodePacket(BlockPos blockPos, int radius){
        this.blockPos = blockPos;
        this.radius = radius;
    }

    public static void encode(SSoulExplodePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.blockPos);
        buffer.writeInt(packet.radius);
    }

    public static SSoulExplodePacket decode(RegistryFriendlyByteBuf buffer) {
        return new SSoulExplodePacket(buffer.readBlockPos(), buffer.readInt());
    }

    public static final class ClientHandler {
        public static void consume(SSoulExplodePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Goety.PROXY.soulExplode(packet.blockPos, packet.radius);
            });

        }
    }
}
