package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class SRemoveEffectPacket implements CustomPacketPayload {
    public static final Type<SRemoveEffectPacket> TYPE = new Type<>(Goety.location("channel/56"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SRemoveEffectPacket> CODEC =
            StreamCodec.ofMember(SRemoveEffectPacket::encode, SRemoveEffectPacket::decode);

    @Override
    public Type<SRemoveEffectPacket> type() {
        return TYPE;
    }

    private final int mob;
    private final Holder<MobEffect> effect;

    public SRemoveEffectPacket(int mob, Holder<MobEffect> effect){
        this.mob = mob;
        this.effect = effect;
    }

    public static void encode(SRemoveEffectPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
        MobEffect.STREAM_CODEC.encode(buffer, packet.effect);
    }

    public static SRemoveEffectPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SRemoveEffectPacket(buffer.readInt(), MobEffect.STREAM_CODEC.decode(buffer));
    }

    public static final class ClientHandler {
        public static void consume(SRemoveEffectPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Entity entity = clientWorld.getEntity(packet.mob);
                    if (entity instanceof LivingEntity livingEntity) {
                        livingEntity.removeEffect(packet.effect);
                    }
                }
            });

        }
    }

}
