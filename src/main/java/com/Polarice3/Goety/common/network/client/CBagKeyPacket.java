package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.client.inventory.container.FocusBagContainer;
import com.Polarice3.Goety.client.inventory.container.FocusPackContainer;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.magic.FocusPack;
import com.Polarice3.Goety.utils.TotemFinder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;


public class CBagKeyPacket implements CustomPacketPayload {
    public static final Type<CBagKeyPacket> TYPE = new Type<>(Goety.location("channel/5"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CBagKeyPacket> CODEC =
            StreamCodec.ofMember(CBagKeyPacket::encode, CBagKeyPacket::decode);

    @Override
    public Type<CBagKeyPacket> type() {
        return TYPE;
    }


    public static void encode(CBagKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CBagKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CBagKeyPacket();
    }

    public static void consume(CBagKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = TotemFinder.findBag(playerEntity);

                if (!stack.isEmpty()){
                    SimpleMenuProvider provider = new SimpleMenuProvider(
                            (id, inventory, player) -> new FocusBagContainer(id, inventory, FocusBagItemHandler.get(stack), stack), stack.getHoverName());
                    if (stack.getItem() instanceof FocusPack){
                        provider = new SimpleMenuProvider(
                                (id, inventory, player) -> new FocusPackContainer(id, inventory, FocusBagItemHandler.get(stack), stack), stack.getHoverName());
                    }
                    playerEntity.openMenu(provider, (buffer) -> {});
                }
            }
        });

    }
}
