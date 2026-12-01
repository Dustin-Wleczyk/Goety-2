package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.capabilities.soulenergy.FocusCooldown;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class SFocusSpecificCooldownPacket implements CustomPacketPayload {
    public static final Type<SFocusSpecificCooldownPacket> TYPE = new Type<>(Goety.location("channel/55"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SFocusSpecificCooldownPacket> CODEC =
            StreamCodec.ofMember(SFocusSpecificCooldownPacket::encode, SFocusSpecificCooldownPacket::decode);

    @Override
    public Type<SFocusSpecificCooldownPacket> type() {
        return TYPE;
    }

    private final ItemStack itemStack;
    private final String key;
    private final int duration;

    public SFocusSpecificCooldownPacket(ItemStack itemStack, int duration) {
        this.itemStack = itemStack;
        this.key = FocusCooldown.keyOf(itemStack);
        this.duration = duration;
    }

    public SFocusSpecificCooldownPacket(String key, int duration) {
        this.itemStack = ItemStack.EMPTY;
        this.key = key;
        this.duration = duration;
    }

    public static void encode(SFocusSpecificCooldownPacket packet, RegistryFriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, packet.itemStack);
        buffer.writeUtf(packet.key);
        buffer.writeVarInt(packet.duration);
    }

    public static SFocusSpecificCooldownPacket decode(RegistryFriendlyByteBuf buffer) {
        ItemStack stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
        String key = buffer.readUtf();
        int duration = buffer.readVarInt();
        return new SFocusSpecificCooldownPacket(stack, key, duration);
    }

    private SFocusSpecificCooldownPacket(ItemStack itemStack, String key, int duration) {
        this.itemStack = itemStack;
        this.key = key;
        this.duration = duration;
    }

    public static final class ClientHandler {
        public static void consume(SFocusSpecificCooldownPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = Goety.PROXY.getPlayer();
                if (player != null) {
                    if (packet.duration == 0) {
                        SEHelper.getFocusCoolDown(player).removeSpecificCooldown(player, player.level(), packet.key);
                    } else {
                        SEHelper.addSpecificCooldown(player, packet.itemStack, packet.duration);
                    }
                }
            });

        }
    }
}
