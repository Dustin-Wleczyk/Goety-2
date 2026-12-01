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


public class CExtractPotionKeyPacket implements CustomPacketPayload {
    public static final Type<CExtractPotionKeyPacket> TYPE = new Type<>(Goety.location("channel/10"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CExtractPotionKeyPacket> CODEC =
            StreamCodec.ofMember(CExtractPotionKeyPacket::encode, CExtractPotionKeyPacket::decode);

    @Override
    public Type<CExtractPotionKeyPacket> type() {
        return TYPE;
    }

    public static void encode(CExtractPotionKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CExtractPotionKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CExtractPotionKeyPacket();
    }

    public static void consume(CExtractPotionKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findCurio(playerEntity, itemStack -> itemStack.getItem() instanceof WitchRobeItem);

                if (!stack.isEmpty()){
                    WitchRobeInventory inventory = WitchRobeItem.getInventory(stack, playerEntity.level(), playerEntity);
                    inventory.extractPotions();
                }
            }
        });

    }
}
