package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.client.inventory.container.SoulItemContainer;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;


public class CWandKeyPacket implements CustomPacketPayload {
    public static final Type<CWandKeyPacket> TYPE = new Type<>(Goety.location("channel/4"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CWandKeyPacket> CODEC =
            StreamCodec.ofMember(CWandKeyPacket::encode, CWandKeyPacket::decode);

    @Override
    public Type<CWandKeyPacket> type() {
        return TYPE;
    }


    public static void encode(CWandKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CWandKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CWandKeyPacket();
    }

    public static void consume(CWandKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = playerEntity.getMainHandItem();
                ItemStack stack2 = playerEntity.getOffhandItem();

                if (!stack.isEmpty() && stack.getItem() instanceof IWand) {
                    SimpleMenuProvider provider = new SimpleMenuProvider(
                            (id, inventory, player) -> new SoulItemContainer(id, inventory, SoulUsingItemHandler.get(stack), stack, playerEntity.getUsedItemHand()), stack.getHoverName());
                    playerEntity.openMenu(provider, (buffer) -> buffer.writeBoolean(playerEntity.getUsedItemHand() == InteractionHand.MAIN_HAND));
                } else if (!stack2.isEmpty() && stack2.getItem() instanceof IWand){
                    SimpleMenuProvider provider = new SimpleMenuProvider(
                            (id, inventory, player) -> new SoulItemContainer(id, inventory, SoulUsingItemHandler.get(stack2), stack2, playerEntity.getUsedItemHand()), stack2.getHoverName());
                    playerEntity.openMenu(provider, (buffer) -> buffer.writeBoolean(playerEntity.getUsedItemHand() == InteractionHand.OFF_HAND));
                }
            }
        });

    }
}
