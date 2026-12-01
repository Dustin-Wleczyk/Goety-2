package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.UUID;

public class SPlayEntitySoundPacket implements CustomPacketPayload {
    public static final Type<SPlayEntitySoundPacket> TYPE = new Type<>(Goety.location("channel/38"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPlayEntitySoundPacket> CODEC =
            StreamCodec.ofMember(SPlayEntitySoundPacket::encode, SPlayEntitySoundPacket::decode);

    @Override
    public Type<SPlayEntitySoundPacket> type() {
        return TYPE;
    }

    private UUID entity;
    private SoundEvent soundEvent;
    private float volume;
    private float pitch;

    public SPlayEntitySoundPacket(UUID uuid, SoundEvent soundEvent, float volume, float pitch){
        this.entity = uuid;
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    public static void encode(SPlayEntitySoundPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.entity);
        buffer.writeIdentifier(packet.soundEvent.location());
        buffer.writeFloat(packet.volume);
        buffer.writeFloat(packet.pitch);
    }

    public static SPlayEntitySoundPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SPlayEntitySoundPacket(buffer.readUUID(), SoundEvent.createVariableRangeEvent(buffer.readIdentifier()), buffer.readFloat(), buffer.readFloat());
    }

    public static final class ClientHandler {
        public static void consume(SPlayEntitySoundPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    Optional<? extends Entity> optionalEntity = EntityFinder.getEntityByUuiDGlobal(packet.entity);
                    if (optionalEntity.isPresent()){
                        Entity entity = optionalEntity.get();
                        clientWorld.playLocalSound(entity.blockPosition(), packet.soundEvent, entity.getSoundSource(), packet.volume, packet.pitch, false);
                    }
                }
            });

        }
    }
}
