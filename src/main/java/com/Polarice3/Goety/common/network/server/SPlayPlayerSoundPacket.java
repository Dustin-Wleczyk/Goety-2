package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;


public class SPlayPlayerSoundPacket implements CustomPacketPayload {
    public static final Type<SPlayPlayerSoundPacket> TYPE = new Type<>(Goety.location("channel/36"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayPlayerSoundPacket> CODEC =
            StreamCodec.ofMember(SPlayPlayerSoundPacket::encode, SPlayPlayerSoundPacket::decode);

    @Override
    public Type<SPlayPlayerSoundPacket> type() {
        return TYPE;
    }

    private SoundEvent soundEvent;
    private float volume;
    private float pitch;

    public SPlayPlayerSoundPacket(SoundEvent soundEvent, float volume, float pitch){
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void encode(SPlayPlayerSoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeIdentifier(packet.soundEvent.location());
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
    }

    public static SPlayPlayerSoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayPlayerSoundPacket(SoundEvent.createVariableRangeEvent(buffer.readIdentifier()), buffer.readFloat(), buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayPlayerSoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = Goety.PROXY.getPlayer();
                if (player != null){
                    player.playSound(packet.soundEvent, packet.volume, packet.pitch);
                }
            });

        }
    }
}
