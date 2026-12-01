package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.audio.LoopSoundPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class SPlayEffectLoopSoundPacket implements CustomPacketPayload {
    public static final Type<SPlayEffectLoopSoundPacket> TYPE = new Type<>(Goety.location("channel/41"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayEffectLoopSoundPacket> CODEC =
            StreamCodec.ofMember(SPlayEffectLoopSoundPacket::encode, SPlayEffectLoopSoundPacket::decode);

    @Override
    public Type<SPlayEffectLoopSoundPacket> type() {
        return TYPE;
    }

    private final SoundEvent soundEvent;
    private final int entity;
    private final Holder<MobEffect> effect;
    private final float volume;
    private final float pitch;

    public SPlayEffectLoopSoundPacket(Entity entity, SoundEvent soundEvent, Holder<MobEffect> mobEffect, float volume, float pitch){
        this.entity = entity.getId();
        this.soundEvent = soundEvent;
        this.effect = mobEffect;
        this.volume = volume;
        this.pitch = pitch;
    }

    public SPlayEffectLoopSoundPacket(int entity, SoundEvent soundEvent, Holder<MobEffect> mobEffect, float volume, float pitch){
        this.entity = entity;
        this.soundEvent = soundEvent;
        this.effect = mobEffect;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void encode(SPlayEffectLoopSoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.entity);
        buffer.writeIdentifier(packet.soundEvent.location());
        MobEffect.STREAM_CODEC.encode(buffer, packet.effect);
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
    }

    public static SPlayEffectLoopSoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayEffectLoopSoundPacket(
                buffer.readInt(),
                SoundEvent.createVariableRangeEvent(buffer.readIdentifier()),
                MobEffect.STREAM_CODEC.decode(buffer),
                buffer.readFloat(),
                buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayEffectLoopSoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        if (packet.entity >= 0) {
                            Entity entity = clientWorld.getEntity(packet.entity);
                            if (entity instanceof LivingEntity livingEntity) {
                                LoopSoundPlayer.playEffectSound(livingEntity, packet.soundEvent, packet.effect, packet.volume, packet.pitch);
                            }
                        }
                    }
                }
            });

        }
    }
}
