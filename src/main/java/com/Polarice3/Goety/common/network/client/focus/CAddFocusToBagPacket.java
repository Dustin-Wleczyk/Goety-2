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


public class CAddFocusToBagPacket implements CustomPacketPayload {
    public static final Type<CAddFocusToBagPacket> TYPE = new Type<>(Goety.location("channel/23"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CAddFocusToBagPacket> CODEC =
            StreamCodec.ofMember(CAddFocusToBagPacket::encode, CAddFocusToBagPacket::decode);

    @Override
    public Type<CAddFocusToBagPacket> type() {
        return TYPE;
    }

    public CAddFocusToBagPacket(){
    }

    public static void encode(CAddFocusToBagPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CAddFocusToBagPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CAddFocusToBagPacket();
    }

    public static void consume(CAddFocusToBagPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = (ServerPlayer) ctx.player();
            if (player != null) {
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

                ItemStack wandFocus = wandHandler.getSlot();
                if (wandFocus.isEmpty()) {
                    return;
                }
                boolean moved = false;
                for (int i = 1; i < bagHandler.getSlots(); ++i) {
                    ItemStack itemStack = bagHandler.getStackInSlot(i);
                    if (itemStack.isEmpty()) {
                        try (var transaction = Transaction.openRoot()) {
                            if (bagHandler.setStackInSlot(i, wandFocus, transaction)
                                    && wandHandler.setStackInSlot(0, ItemStack.EMPTY, transaction)) {
                                transaction.commit();
                                moved = true;
                            }
                        }
                        break;
                    }
                }
                if (moved && player instanceof ServerPlayer serverPlayer){
                    serverPlayer.connection.send(new ClientboundSoundPacket(ModSounds.FOCUS_PICK, SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
                }
            }
        });
    }
}
