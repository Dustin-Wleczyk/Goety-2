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


public class CAddWitchFuelKeyPacket implements CustomPacketPayload {
    public static final Type<CAddWitchFuelKeyPacket> TYPE = new Type<>(Goety.location("channel/8"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CAddWitchFuelKeyPacket> CODEC =
            StreamCodec.ofMember(CAddWitchFuelKeyPacket::encode, CAddWitchFuelKeyPacket::decode);

    @Override
    public Type<CAddWitchFuelKeyPacket> type() {
        return TYPE;
    }

    public static void encode(CAddWitchFuelKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CAddWitchFuelKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CAddWitchFuelKeyPacket();
    }

    public static void consume(CAddWitchFuelKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findCurio(playerEntity, itemStack -> itemStack.getItem() instanceof WitchRobeItem);
                ItemStack mainHandItem = playerEntity.getMainHandItem();
                ItemStack offhandItem = playerEntity.getOffhandItem();

                if (!stack.isEmpty()){
                    WitchRobeInventory inventory = WitchRobeItem.getInventory(stack, playerEntity.level(), playerEntity);
                    if (!mainHandItem.isEmpty()){
                        inventory.addFuel(mainHandItem);
                    } else if (!offhandItem.isEmpty()){
                        inventory.addFuel(offhandItem);
                    }
                }
            }
        });

    }
}
