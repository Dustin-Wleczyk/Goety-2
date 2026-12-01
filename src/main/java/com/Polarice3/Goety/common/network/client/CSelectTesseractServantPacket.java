package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;


public class CSelectTesseractServantPacket implements CustomPacketPayload {
    public static final Type<CSelectTesseractServantPacket> TYPE = new Type<>(Goety.location("channel/27"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CSelectTesseractServantPacket> CODEC =
            StreamCodec.ofMember(CSelectTesseractServantPacket::encode, CSelectTesseractServantPacket::decode);

    @Override
    public Type<CSelectTesseractServantPacket> type() {
        return TYPE;
    }

    private final String key;

    public CSelectTesseractServantPacket(String key) {
        this.key = key;
    }

    public static void encode(CSelectTesseractServantPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(packet.key, 64);
    }

    public static CSelectTesseractServantPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CSelectTesseractServantPacket(buffer.readUtf(64));
    }

    public static void consume(CSelectTesseractServantPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player != null) {
                ItemStack stack = EsotericTesseract.getHeldTesseract(player);
                if (!stack.isEmpty()) {
                    EsotericTesseract.selectServant(stack, packet.key);
                }
            }
        });

    }
}