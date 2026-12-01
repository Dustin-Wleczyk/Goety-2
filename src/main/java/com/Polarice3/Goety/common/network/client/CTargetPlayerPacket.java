package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;


public class CTargetPlayerPacket implements CustomPacketPayload {
    public static final Type<CTargetPlayerPacket> TYPE = new Type<>(Goety.location("channel/20"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CTargetPlayerPacket> CODEC =
            StreamCodec.ofMember(CTargetPlayerPacket::encode, CTargetPlayerPacket::decode);

    @Override
    public Type<CTargetPlayerPacket> type() {
        return TYPE;
    }

    private final int aggressor;

    public CTargetPlayerPacket(Mob aggressor) {
        this.aggressor = aggressor.getId();
    }

    public CTargetPlayerPacket(int target) {
        this.aggressor = target;
    }

    public static void encode(CTargetPlayerPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.aggressor);
    }

    public static CTargetPlayerPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CTargetPlayerPacket(buffer.readInt());
    }

    public static void consume(CTargetPlayerPacket packet, IPayloadContext ctx) {
        if (packet != null) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = (ServerPlayer) ctx.player();

                if (player != null) {
                    Entity entity = player.level().getEntity(packet.aggressor);
                    if (entity instanceof Mob mob){
                        mob.setTarget(player);
                    }
                }
            });

        }
    }
}
