package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.entities.vehicle.HauntedBroom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


public class CBroomCollisionPacket implements CustomPacketPayload {
    public static final Type<CBroomCollisionPacket> TYPE = new Type<>(Goety.location("channel/34"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CBroomCollisionPacket> CODEC =
            StreamCodec.ofMember(CBroomCollisionPacket::encode, CBroomCollisionPacket::decode);

    @Override
    public Type<CBroomCollisionPacket> type() {
        return TYPE;
    }

    private final int entityId;
    private final double speed;

    public CBroomCollisionPacket(int entityId, double speed) {
        this.entityId = entityId;
        this.speed = speed;
    }

    public static void encode(CBroomCollisionPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.entityId);
        buffer.writeDouble(packet.speed);
    }

    public static CBroomCollisionPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CBroomCollisionPacket(buffer.readVarInt(), buffer.readDouble());
    }

    public static void consume(CBroomCollisionPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();
            if (playerEntity != null) {
                Entity entity = playerEntity.level().getEntity(packet.entityId);
                if (entity instanceof HauntedBroom broom) {
                    if (broom.getControllingPassenger() == playerEntity) {
                        broom.applyCollisionDamage(packet.speed);
                    }
                }
            }
        });

    }
}
