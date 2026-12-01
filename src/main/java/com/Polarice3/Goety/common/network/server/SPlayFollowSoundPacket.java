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


public class SPlayFollowSoundPacket implements CustomPacketPayload {
    public static final Type<SPlayFollowSoundPacket> TYPE = new Type<>(Goety.location("channel/39"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayFollowSoundPacket> CODEC =
            StreamCodec.ofMember(SPlayFollowSoundPacket::encode, SPlayFollowSoundPacket::decode);

    @Override
    public Type<SPlayFollowSoundPacket> type() {
        return TYPE;
    }

    private final SoundEvent soundEvent;
    private final int entity;
    private final float volume;
    private final float pitch;
    private final boolean loop;

    public SPlayFollowSoundPacket(Entity entity, SoundEvent soundEvent, float volume, float pitch, boolean loop){
        this.entity = entity.getId();
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
        this.loop = loop;
    }

    public SPlayFollowSoundPacket(int entity, SoundEvent soundEvent, float volume, float pitch, boolean loop){
        this.entity = entity;
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
        this.loop = loop;
    }

    public static void encode(SPlayFollowSoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.entity);
        buffer.writeIdentifier(packet.soundEvent.location());
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
        buffer.writeBoolean(packet.loop);
    }

    public static SPlayFollowSoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayFollowSoundPacket(
                buffer.readInt(),
                SoundEvent.createVariableRangeEvent(buffer.readIdentifier()),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readBoolean());
    }

    public static final class ClientHandler {
        public static void consume(SPlayFollowSoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        if (packet.entity >= 0) {
                            Entity entity = clientWorld.getEntity(packet.entity);
                            if (entity != null) {
                                LoopSoundPlayer.playFollowSound(entity, packet.soundEvent, packet.volume, packet.pitch, packet.loop);
                            }
                        }
                    }
                }
            });

        }
    }
}
