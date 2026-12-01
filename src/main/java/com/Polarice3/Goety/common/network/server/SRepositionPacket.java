package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;


public class SRepositionPacket implements CustomPacketPayload {
    public static final Type<SRepositionPacket> TYPE = new Type<>(Goety.location("channel/59"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SRepositionPacket> CODEC =
            StreamCodec.ofMember(SRepositionPacket::encode, SRepositionPacket::decode);

    @Override
    public Type<SRepositionPacket> type() {
        return TYPE;
    }

    public int mob;
    public double x;
    public double y;
    public double z;

    public SRepositionPacket(int id, double x, double y, double z) {
        this.mob = id;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public SRepositionPacket(int id, Vec3 vec3) {
        this.mob = id;
        this.x = vec3.x;
        this.y = vec3.y;
        this.z = vec3.z;
    }

    public static void encode(SRepositionPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        buffer.writeDouble(packet.x);
        buffer.writeDouble(packet.y);
        buffer.writeDouble(packet.z);
    }

    public static SRepositionPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SRepositionPacket(buffer.readInt(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static final class ClientHandler {
        public static void consume(SRepositionPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.mob);
                    if (entity != null) {
                        entity.setPos(packet.x, packet.y, packet.z);
                        entity.xo = packet.x;
                        entity.yo = packet.y;
                        entity.zo = packet.z;
                        entity.xOld = packet.x;
                        entity.yOld = packet.y;
                        entity.zOld = packet.z;
                        entity.setDeltaMovement(Vec3.ZERO);
                        if (entity instanceof LocalPlayer) {
                            return;
                        }
                        if (entity instanceof LivingEntity living) {
                            living.snapTo(packet.x, packet.y, packet.z, entity.getYRot(), entity.getXRot());
                        }
                    }
                }
            });

        }
    }
}
