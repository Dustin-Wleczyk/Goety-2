package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyTrampler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


public class CTramplerPacket implements CustomPacketPayload {
    public static final Type<CTramplerPacket> TYPE = new Type<>(Goety.location("channel/30"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CTramplerPacket> CODEC =
            StreamCodec.ofMember(CTramplerPacket::encode, CTramplerPacket::decode);

    @Override
    public Type<CTramplerPacket> type() {
        return TYPE;
    }

    public int mob;
    public int mode;

    public CTramplerPacket(int id, int mode) {
        this.mob = id;
        this.mode = mode;
    }

    public static void encode(CTramplerPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        buffer.writeInt(packet.mode);
    }

    public static CTramplerPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CTramplerPacket(buffer.readInt(), buffer.readInt());
    }

    public static void consume(CTramplerPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                Entity entity = playerEntity.level().getEntity(packet.mob);
                if (entity instanceof AllyTrampler trampler) {
                    if (packet.mode == 0) {
                        ++trampler.running;
                    } else if (packet.mode == 1){
                        trampler.setDashing(true);
                    } else if (packet.mode == 2){
                        trampler.setDashing(false);
                    }
                }
            }
        });

    }
}
