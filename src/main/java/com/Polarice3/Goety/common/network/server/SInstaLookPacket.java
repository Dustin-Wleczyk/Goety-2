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


public class SInstaLookPacket implements CustomPacketPayload {
    public static final Type<SInstaLookPacket> TYPE = new Type<>(Goety.location("channel/60"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SInstaLookPacket> CODEC =
            StreamCodec.ofMember(SInstaLookPacket::encode, SInstaLookPacket::decode);

    @Override
    public Type<SInstaLookPacket> type() {
        return TYPE;
    }

    public int looker;
    public int target;

    public SInstaLookPacket(int lookerId, int targetId){
        this.looker = lookerId;
        this.target = targetId;
    }

    public SInstaLookPacket(Mob looker, Entity target){
        this.looker = looker.getId();
        this.target = target.getId();
    }

    public static void encode(SInstaLookPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.looker);
        buffer.writeInt(packet.target);
    }

    public static SInstaLookPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SInstaLookPacket(
                buffer.readInt(),
                buffer.readInt());
    }

    public static final class ClientHandler {
        public static void consume(SInstaLookPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        Entity looker = clientWorld.getEntity(packet.looker);
                        Entity target = clientWorld.getEntity(packet.target);
                        if (looker instanceof Mob mob && target != null) {
                            MobUtil.instaLook(mob, target);
                        }
                    }
                }
            });

        }
    }
}
