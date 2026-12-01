package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.client.multiplayer.ClientLevel;
import com.Polarice3.Goety.utils.EffectsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class SPurifyEffectPacket implements CustomPacketPayload {
    public static final Type<SPurifyEffectPacket> TYPE = new Type<>(Goety.location("channel/57"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPurifyEffectPacket> CODEC =
            StreamCodec.ofMember(SPurifyEffectPacket::encode, SPurifyEffectPacket::decode);

    @Override
    public Type<SPurifyEffectPacket> type() {
        return TYPE;
    }

    private final int mob;
    private final boolean removeDebuff;

    public SPurifyEffectPacket(int mob, boolean removeDebuff){
        this.mob = mob;
        this.removeDebuff = removeDebuff;
    }

    public static void encode(SPurifyEffectPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        buffer.writeBoolean(packet.removeDebuff);
    }

    public static SPurifyEffectPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPurifyEffectPacket(buffer.readInt(), buffer.readBoolean());
    }

    public static final class ClientHandler {
        public static void consume(SPurifyEffectPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.mob);
                    if (entity instanceof LivingEntity livingEntity) {
                        EffectsUtil.purify(livingEntity, packet.removeDebuff);
                    }
                }
            });

        }
    }

}
