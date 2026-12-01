package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;


public class SInstaLookAtPacket implements CustomPacketPayload {
    public static final Type<SInstaLookAtPacket> TYPE = new Type<>(Goety.location("channel/61"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SInstaLookAtPacket> CODEC =
            StreamCodec.ofMember(SInstaLookAtPacket::encode, SInstaLookAtPacket::decode);

    @Override
    public Type<SInstaLookAtPacket> type() {
        return TYPE;
    }

    public int looker;
    public Vec3 target;

    public SInstaLookAtPacket(int lookerId, Vec3 vec3){
        this.looker = lookerId;
        this.target = vec3;
    }

    public SInstaLookAtPacket(Mob looker, Vec3 vec3){
        this.looker = looker.getId();
        this.target = vec3;
    }

    public static void encode(SInstaLookAtPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.looker);
        buffer.writeVector3f(packet.target.toVector3f());
    }

    public static SInstaLookAtPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SInstaLookAtPacket(
                buffer.readInt(),
                new Vec3(buffer.readVector3f()));
    }

    public static final class ClientHandler {
        public static void consume(SInstaLookAtPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        Entity looker = clientWorld.getEntity(packet.looker);
                        if (looker instanceof Mob mob && packet.target != null) {
                            MobUtil.instaLook(mob, packet.target);
                        }
                    }
                }
            });

        }
    }
}
