package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.TotemFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.player.LocalPlayer;

import java.util.UUID;

public class TotemDeathPacket implements CustomPacketPayload {
    public static final Type<TotemDeathPacket> TYPE = new Type<>(Goety.location("channel/35"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TotemDeathPacket> CODEC =
            StreamCodec.ofMember(TotemDeathPacket::encode, TotemDeathPacket::decode);

    @Override
    public Type<TotemDeathPacket> type() {
        return TYPE;
    }

    private final UUID playerId;

    public TotemDeathPacket(UUID uuid) {
        this.playerId = uuid;
    }

    public static void encode(TotemDeathPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.playerId);
    }

    public static TotemDeathPacket decode(RegistryFriendlyByteBuf buffer) {
        return new TotemDeathPacket(buffer.readUUID());
    }

    public static final class ClientHandler {
        public static void consume(TotemDeathPacket packet, IPayloadContext ctx) {

            ctx.enqueueWork(() -> {
                Minecraft minecraft = Minecraft.getInstance();
                LocalPlayer playerEntity = minecraft.player;
                if (playerEntity != null && playerEntity.getUUID().equals(packet.playerId)) {
                    minecraft.particleEngine.createTrackingEmitter(playerEntity, ParticleTypes.TOTEM_OF_UNDYING, 30);
                    playerEntity.level().playLocalSound(playerEntity.getX(), playerEntity.getY(), playerEntity.getZ(), SoundEvents.TOTEM_USE, playerEntity.getSoundSource(), 1.0F, 1.0F, false);
                    playerEntity.displayItemActivation(TotemFinder.FindTotem(playerEntity));
                }
            });

        }
    }
}
