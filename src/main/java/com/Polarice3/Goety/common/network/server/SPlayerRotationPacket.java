package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.world.entity.player.Player;


public class SPlayerRotationPacket implements CustomPacketPayload {
    public static final Type<SPlayerRotationPacket> TYPE = new Type<>(Goety.location("channel/58"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayerRotationPacket> CODEC =
            StreamCodec.ofMember(SPlayerRotationPacket::encode, SPlayerRotationPacket::decode);

    @Override
    public Type<SPlayerRotationPacket> type() {
        return TYPE;
    }

    private final float yRot;
    private final float xRot;

    public SPlayerRotationPacket(float yRot, float xRot){
        this.yRot = yRot;
        this.xRot = xRot;
    }

    public static void encode(SPlayerRotationPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeFloat(packet.yRot);
        buffer.writeFloat(packet.xRot);
    }

    public static SPlayerRotationPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayerRotationPacket(
                buffer.readFloat(),
                buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayerRotationPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Player player = Goety.PROXY.getPlayer();
                    if (player != null){
                        player.setYRot(packet.yRot);
                        player.setXRot(packet.xRot);
                    }
                }
            });

        }
    }
}
