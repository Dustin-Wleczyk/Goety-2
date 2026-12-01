package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.neutral.GulfTentacle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;


public class STentacleRangePacket implements CustomPacketPayload {
    public static final Type<STentacleRangePacket> TYPE = new Type<>(Goety.location("channel/46"));
    public static final StreamCodec<RegistryFriendlyByteBuf, STentacleRangePacket> CODEC =
            StreamCodec.ofMember(STentacleRangePacket::encode, STentacleRangePacket::decode);

    @Override
    public Type<STentacleRangePacket> type() {
        return TYPE;
    }

    private final int mob;
    private final float range;

    public STentacleRangePacket(int mob, float range){
        this.mob = mob;
        this.range = range;
    }

    public static void encode(STentacleRangePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        buffer.writeFloat(packet.range);
    }

    public static STentacleRangePacket decode(RegistryFriendlyByteBuf buffer) {
        return new STentacleRangePacket(buffer.readInt(), buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(STentacleRangePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.mob);
                    if (entity instanceof GulfTentacle tentacle) {
                        tentacle.setRange(packet.range);
                    }
                }
            });

        }
    }
}
