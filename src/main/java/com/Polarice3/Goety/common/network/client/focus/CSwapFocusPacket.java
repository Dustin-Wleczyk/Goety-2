package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.transaction.Transaction;


public class CSwapFocusPacket implements CustomPacketPayload {
    public static final Type<CSwapFocusPacket> TYPE = new Type<>(Goety.location("channel/21"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSwapFocusPacket> CODEC =
            StreamCodec.ofMember(CSwapFocusPacket::encode, CSwapFocusPacket::decode);

    @Override
    public Type<CSwapFocusPacket> type() {
        return TYPE;
    }

    public int swapWith;

    public CSwapFocusPacket(int swapWith){
        this.swapWith = swapWith;
    }

    public static void encode(CSwapFocusPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.swapWith);
    }

    public static CSwapFocusPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CSwapFocusPacket(buffer.readInt());
    }

    public static void consume(CSwapFocusPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> swapFocus(packet.swapWith, (ServerPlayer) ctx.player()));
    }

    public static void swapFocus(int swapSlot, Player player) {
        ItemStack stack = TotemFinder.findBag(player);
        if (stack.getCount() <= 0) {
            return;
        }

        ItemStack wand = WandUtil.findWand(player);

        if (wand.isEmpty()) {
            return;
        }

        FocusBagItemHandler bagHandler = FocusBagItemHandler.get(stack);
        SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);

        if (swapSlot < 1 || swapSlot >= bagHandler.getSlots()) {
            return;
        }

        ItemStack wandFocus = wandHandler.getSlot();
        ItemStack bagFocus = bagHandler.getStackInSlot(swapSlot);
        try (var transaction = Transaction.openRoot()) {
            if (!bagHandler.setStackInSlot(swapSlot, wandFocus, transaction)
                    || !wandHandler.setStackInSlot(0, bagFocus, transaction)) {
                return;
            }
            transaction.commit();
        }
        if (player instanceof ServerPlayer serverPlayer){
            serverPlayer.connection.send(new ClientboundSoundPacket(ModSounds.FOCUS_PICK, SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
        }
    }
}
