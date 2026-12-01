package com.Polarice3.Goety.common.network.client.brew;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.client.inventory.container.BrewBagContainer;
import com.Polarice3.Goety.common.items.handler.BrewBagItemHandler;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;


public class CBrewBagKeyPacket implements CustomPacketPayload {
    public static final Type<CBrewBagKeyPacket> TYPE = new Type<>(Goety.location("channel/25"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CBrewBagKeyPacket> CODEC =
            StreamCodec.ofMember(CBrewBagKeyPacket::encode, CBrewBagKeyPacket::decode);

    @Override
    public Type<CBrewBagKeyPacket> type() {
        return TYPE;
    }


    public static void encode(CBrewBagKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CBrewBagKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CBrewBagKeyPacket();
    }

    public static void consume(CBrewBagKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findBrewBag(playerEntity);

                if (!stack.isEmpty()){
                    SimpleMenuProvider provider = new SimpleMenuProvider(
                            (id, inventory, player) -> new BrewBagContainer(id, inventory, BrewBagItemHandler.get(stack), stack), stack.getHoverName());
                    playerEntity.openMenu(provider, (buffer) -> {});
                }
            }
        });

    }
}
