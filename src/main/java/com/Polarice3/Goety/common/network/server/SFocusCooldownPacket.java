package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;


public class SFocusCooldownPacket implements CustomPacketPayload {
    public static final Type<SFocusCooldownPacket> TYPE = new Type<>(Goety.location("channel/54"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SFocusCooldownPacket> CODEC =
            StreamCodec.ofMember(SFocusCooldownPacket::encode, SFocusCooldownPacket::decode);

    @Override
    public Type<SFocusCooldownPacket> type() {
        return TYPE;
    }

    private final Item item;
    private final int duration;

    public SFocusCooldownPacket(Item p_132000_, int p_132001_) {
        this.item = p_132000_;
        this.duration = p_132001_;
    }

    public static void encode(SFocusCooldownPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(BuiltInRegistries.ITEM.getId(packet.item));
        buffer.writeVarInt(packet.duration);
    }

    public static SFocusCooldownPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SFocusCooldownPacket(BuiltInRegistries.ITEM.byIdOrThrow(buffer.readVarInt()), buffer.readVarInt());
    }

    public static final class ClientHandler {
        public static void consume(SFocusCooldownPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = Goety.PROXY.getPlayer();
                if (player != null) {
                    if (packet.duration == 0) {
                        SEHelper.getFocusCoolDown(player).removeCooldown(player, player.level(), packet.item);
                    } else {
                        SEHelper.addCooldown(player, packet.item, packet.duration);
                    }
                }
            });

        }
    }
}
