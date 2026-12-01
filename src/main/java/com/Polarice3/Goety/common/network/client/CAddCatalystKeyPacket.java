package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.inventory.WitchRobeInventory;
import com.Polarice3.Goety.common.items.curios.WitchRobeItem;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;


public class CAddCatalystKeyPacket implements CustomPacketPayload {
    public static final Type<CAddCatalystKeyPacket> TYPE = new Type<>(Goety.location("channel/9"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CAddCatalystKeyPacket> CODEC =
            StreamCodec.ofMember(CAddCatalystKeyPacket::encode, CAddCatalystKeyPacket::decode);

    @Override
    public Type<CAddCatalystKeyPacket> type() {
        return TYPE;
    }

    public static void encode(CAddCatalystKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CAddCatalystKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CAddCatalystKeyPacket();
    }

    public static void consume(CAddCatalystKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findCurio(playerEntity, itemStack -> itemStack.getItem() instanceof WitchRobeItem);
                ItemStack mainHandItem = playerEntity.getMainHandItem();
                ItemStack offhandItem = playerEntity.getOffhandItem();

                if (!stack.isEmpty()){
                    WitchRobeInventory inventory = WitchRobeItem.getInventory(stack, playerEntity.level(), playerEntity);
                    if (!mainHandItem.isEmpty()){
                        inventory.addBottlesOrCatalyst(mainHandItem);
                    } else if (!offhandItem.isEmpty()){
                        inventory.addBottlesOrCatalyst(offhandItem);
                    }
                }
            }
        });

    }
}
