package com.Polarice3.Goety.common.capabilities.lichdom;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class LichUpdatePacket implements CustomPacketPayload {
    public static final Type<LichUpdatePacket> TYPE = new Type<>(Goety.location("channel/2"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LichUpdatePacket> CODEC =
            StreamCodec.ofMember(LichUpdatePacket::encode, LichUpdatePacket::decode);

    @Override
    public Type<LichUpdatePacket> type() {
        return TYPE;
    }

    private final UUID PlayerUUID;
    private final CompoundTag tag;

    public LichUpdatePacket(UUID uuid, CompoundTag tag) {
        this.PlayerUUID = uuid;
        this.tag = tag;
    }

    public LichUpdatePacket(Player player) {
        this.PlayerUUID = player.getUUID();
        this.tag = LichdomHelper.save(new CompoundTag(), player.getData(LichProvider.LICHDOM));
    }

    public static void encode(LichUpdatePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.PlayerUUID);
        ByteBufCodecs.COMPOUND_TAG.encode(buffer, packet.tag);
    }

    public static LichUpdatePacket decode(RegistryFriendlyByteBuf buffer) {
        return new LichUpdatePacket(buffer.readUUID(), ByteBufCodecs.COMPOUND_TAG.decode(buffer));
    }

    public static final class ClientHandler {
        public static void consume(LichUpdatePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level != null) {
                        Player player = level.getPlayerByUUID(packet.PlayerUUID);
                        if (player != null) {
                            LichdomHelper.load(packet.tag, player.getData(LichProvider.LICHDOM));
                        }
                    }
                }
            });

        }
    }
}
