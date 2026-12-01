package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneCube;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;


public class SRCGlowPacket implements CustomPacketPayload {
    public static final Type<SRCGlowPacket> TYPE = new Type<>(Goety.location("channel/45"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SRCGlowPacket> CODEC =
            StreamCodec.ofMember(SRCGlowPacket::encode, SRCGlowPacket::decode);

    @Override
    public Type<SRCGlowPacket> type() {
        return TYPE;
    }

    private final int redstoneCube;
    private final float bigGlow;

    public SRCGlowPacket(int redstoneCube, float bigGlow){
        this.redstoneCube = redstoneCube;
        this.bigGlow = bigGlow;
    }

    public static void encode(SRCGlowPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.redstoneCube);
        buffer.writeFloat(packet.bigGlow);
    }

    public static SRCGlowPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SRCGlowPacket(buffer.readInt(), buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SRCGlowPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.redstoneCube);
                    if (entity instanceof RedstoneCube redstoneCube) {
                        redstoneCube.bigGlow = packet.bigGlow;
                    }
                }
            });

        }
    }

}
