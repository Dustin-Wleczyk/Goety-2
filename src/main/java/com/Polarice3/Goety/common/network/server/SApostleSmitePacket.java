package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;


public class SApostleSmitePacket implements CustomPacketPayload {
    public static final Type<SApostleSmitePacket> TYPE = new Type<>(Goety.location("channel/44"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SApostleSmitePacket> CODEC =
            StreamCodec.ofMember(SApostleSmitePacket::encode, SApostleSmitePacket::decode);

    @Override
    public Type<SApostleSmitePacket> type() {
        return TYPE;
    }

    private final int apostle;
    private final int antiRegen;

    public SApostleSmitePacket(int apostle, int antiRegen){
        this.apostle = apostle;
        this.antiRegen = antiRegen;
    }

    public static void encode(SApostleSmitePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.apostle);
        buffer.writeInt(packet.antiRegen);
    }

    public static SApostleSmitePacket decode(RegistryFriendlyByteBuf buffer) {
        return new SApostleSmitePacket(buffer.readInt(), buffer.readInt());
    }

    public static final class ClientHandler {
        public static void consume(SApostleSmitePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.apostle);
                    if (entity instanceof Apostle apostle) {
                        apostle.antiRegenTotal = packet.antiRegen;
                        apostle.antiRegen = packet.antiRegen;
                    }
                }
            });

        }
    }

}
