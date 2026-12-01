package com.Polarice3.Goety.common.capabilities.soulenergy;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class SEUpdatePacket implements CustomPacketPayload {
    public static final Type<SEUpdatePacket> TYPE = new Type<>(Goety.location("channel/1"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SEUpdatePacket> CODEC =
            StreamCodec.ofMember(SEUpdatePacket::encode, SEUpdatePacket::decode);

    @Override
    public Type<SEUpdatePacket> type() {
        return TYPE;
    }

    private final UUID PlayerUUID;
    private CompoundTag tag;

    public SEUpdatePacket(UUID uuid, CompoundTag tag) {
        this.PlayerUUID = uuid;
        this.tag = tag;
    }

    public SEUpdatePacket(Player player) {
        this.PlayerUUID = player.getUUID();
        this.tag = SEHelper.save(new CompoundTag(), SEHelper.getCapability(player));
    }

    public static void encode(SEUpdatePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.PlayerUUID);
        buffer.writeNbt(packet.tag);
    }

    public static SEUpdatePacket decode(RegistryFriendlyByteBuf buffer) {
        return new SEUpdatePacket(buffer.readUUID(), buffer.readNbt());
    }

    public static final class ClientHandler {
        public static void consume(SEUpdatePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Player player = Goety.PROXY.getPlayer();
                    if (player != null && packet.tag != null && packet.PlayerUUID.equals(player.getUUID())) {
                        SEHelper.load(packet.tag, SEHelper.getCapability(player));
                    }
                }
            });

        }
    }
}
