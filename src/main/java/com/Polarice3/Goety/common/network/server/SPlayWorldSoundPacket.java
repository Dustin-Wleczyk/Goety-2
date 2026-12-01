package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;


public class SPlayWorldSoundPacket implements CustomPacketPayload {
    public static final Type<SPlayWorldSoundPacket> TYPE = new Type<>(Goety.location("channel/37"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayWorldSoundPacket> CODEC =
            StreamCodec.ofMember(SPlayWorldSoundPacket::encode, SPlayWorldSoundPacket::decode);

    @Override
    public Type<SPlayWorldSoundPacket> type() {
        return TYPE;
    }

    private BlockPos blockPos;
    private SoundEvent soundEvent;
    private float volume;
    private float pitch;

    public SPlayWorldSoundPacket(BlockPos blockPos, SoundEvent soundEvent, float volume, float pitch){
        this.blockPos = blockPos;
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void encode(SPlayWorldSoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.blockPos);
        buffer.writeIdentifier(packet.soundEvent.location());
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
    }

    public static SPlayWorldSoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayWorldSoundPacket(buffer.readBlockPos(), SoundEvent.createVariableRangeEvent(buffer.readIdentifier()), buffer.readFloat(), buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayWorldSoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    clientWorld.playLocalSound(packet.blockPos, packet.soundEvent, SoundSource.NEUTRAL, packet.volume, packet.pitch, false);
                }
            });

        }
    }
}
