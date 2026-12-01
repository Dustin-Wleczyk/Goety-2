package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class CSwapFocusTwoPacket implements CustomPacketPayload {
    public static final Type<CSwapFocusTwoPacket> TYPE = new Type<>(Goety.location("channel/22"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSwapFocusTwoPacket> CODEC =
            StreamCodec.ofMember(CSwapFocusTwoPacket::encode, CSwapFocusTwoPacket::decode);

    @Override
    public Type<CSwapFocusTwoPacket> type() {
        return TYPE;
    }

    public int swapWith;

    public CSwapFocusTwoPacket(int swapWith){
        this.swapWith = swapWith;
    }

    public static void encode(CSwapFocusTwoPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.swapWith);
    }

    public static CSwapFocusTwoPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CSwapFocusTwoPacket(buffer.readInt());
    }

    public static void consume(CSwapFocusTwoPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> swapFocus(packet.swapWith, (ServerPlayer) ctx.player()));
    }

    public static void swapFocus(int swapSlot, Player player) {
        ItemStack wand = WandUtil.findWand(player);

        var inventory = player.getInventory();
        if (wand.isEmpty() || swapSlot < 0 || swapSlot >= inventory.getNonEquipmentItems().size()) {
            return;
        }
        SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);
        ItemStack wandFocus = wandHandler.getSlot();
        ItemStack invFocus = inventory.getItem(swapSlot);
        if (!wandHandler.setStackInSlot(0, invFocus)) {
            return;
        }
        inventory.setItem(swapSlot, wandFocus);
        if (player instanceof ServerPlayer serverPlayer){
            serverPlayer.connection.send(new ClientboundSoundPacket(ModSounds.FOCUS_PICK, SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
        }
    }
}
