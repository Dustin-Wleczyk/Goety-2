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


public class CWitchRobePacket implements CustomPacketPayload {
    public static final Type<CWitchRobePacket> TYPE = new Type<>(Goety.location("channel/7"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CWitchRobePacket> CODEC =
            StreamCodec.ofMember(CWitchRobePacket::encode, CWitchRobePacket::decode);

    @Override
    public Type<CWitchRobePacket> type() {
        return TYPE;
    }


    public static void encode(CWitchRobePacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CWitchRobePacket decode(RegistryFriendlyByteBuf buffer) {
        return new CWitchRobePacket();
    }

    public static void consume(CWitchRobePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findCurio(playerEntity, itemStack -> itemStack.getItem() instanceof WitchRobeItem);

                if (stack != null && !stack.isEmpty()){
                    WitchRobeInventory inventory = WitchRobeItem.getInventory(stack, playerEntity.level(), playerEntity);
                    playerEntity.openMenu(inventory);
                }
            }
        });

    }
}
