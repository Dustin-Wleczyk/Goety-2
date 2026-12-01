package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


public class CSetDeltaMovement implements CustomPacketPayload {
    public static final Type<CSetDeltaMovement> TYPE = new Type<>(Goety.location("channel/29"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSetDeltaMovement> CODEC =
            StreamCodec.ofMember(CSetDeltaMovement::encode, CSetDeltaMovement::decode);

    @Override
    public Type<CSetDeltaMovement> type() {
        return TYPE;
    }

    public int mob;
    public double x;
    public double y;
    public double z;

    public CSetDeltaMovement(int id, double x, double y, double z) {
        this.mob = id;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static void encode(CSetDeltaMovement packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        buffer.writeDouble(packet.x);
        buffer.writeDouble(packet.y);
        buffer.writeDouble(packet.z);
    }

    public static CSetDeltaMovement decode(RegistryFriendlyByteBuf buffer) {
        return new CSetDeltaMovement(buffer.readInt(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static void consume(CSetDeltaMovement packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                Entity entity = playerEntity.level().getEntity(packet.mob);
                if (entity != null) {
                    entity.setDeltaMovement(packet.x, packet.y, packet.z);
                    entity.needsSync = true;
                }
            }
        });

    }
}
