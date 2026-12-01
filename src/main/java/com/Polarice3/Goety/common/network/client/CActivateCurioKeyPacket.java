package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.api.items.curios.IActivatable;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;


public class CActivateCurioKeyPacket implements CustomPacketPayload {
    public static final Type<CActivateCurioKeyPacket> TYPE = new Type<>(Goety.location("channel/32"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CActivateCurioKeyPacket> CODEC =
            StreamCodec.ofMember(CActivateCurioKeyPacket::encode, CActivateCurioKeyPacket::decode);

    @Override
    public Type<CActivateCurioKeyPacket> type() {
        return TYPE;
    }

    public static void encode(CActivateCurioKeyPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CActivateCurioKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CActivateCurioKeyPacket();
    }

    public static void consume(CActivateCurioKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                ItemStack stack = CuriosFinder.findCurio(playerEntity, itemStack -> itemStack.getItem() instanceof IActivatable);

                if (!stack.isEmpty() && stack.getItem() instanceof IActivatable activatable){
                    activatable.activate(playerEntity.level(), playerEntity, stack);
                }
            }
        });

    }
}
