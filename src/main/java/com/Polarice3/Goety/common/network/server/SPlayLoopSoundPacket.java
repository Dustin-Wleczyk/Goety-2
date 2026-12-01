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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;


public class SPlayLoopSoundPacket implements CustomPacketPayload {
    public static final Type<SPlayLoopSoundPacket> TYPE = new Type<>(Goety.location("channel/40"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayLoopSoundPacket> CODEC =
            StreamCodec.ofMember(SPlayLoopSoundPacket::encode, SPlayLoopSoundPacket::decode);

    @Override
    public Type<SPlayLoopSoundPacket> type() {
        return TYPE;
    }

    private final SoundEvent soundEvent;
    private final int entity;
    private final float volume;
    private final float pitch;

    public SPlayLoopSoundPacket(Entity entity, SoundEvent soundEvent, float volume, float pitch){
        this.entity = entity.getId();
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    public SPlayLoopSoundPacket(int entity, SoundEvent soundEvent, float volume, float pitch){
        this.entity = entity;
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void encode(SPlayLoopSoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.entity);
        buffer.writeIdentifier(packet.soundEvent.location());
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
    }

    public static SPlayLoopSoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayLoopSoundPacket(
                buffer.readInt(),
                SoundEvent.createVariableRangeEvent(buffer.readIdentifier()),
                buffer.readFloat(),
                buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayLoopSoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        if (packet.entity >= 0) {
                            Entity entity = clientWorld.getEntity(packet.entity);
                            if (entity != null) {
                                LoopSoundPlayer.playSound(entity, packet.soundEvent, packet.volume, packet.pitch);
                            }
                        }
                    }
                }
            });

        }
    }
}
