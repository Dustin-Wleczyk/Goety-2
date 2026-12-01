package com.Polarice3.Goety.common.capabilities.witchbarter;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class WBUpdatePacket implements CustomPacketPayload {
    public static final Type<WBUpdatePacket> TYPE = new Type<>(Goety.location("channel/62"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WBUpdatePacket> CODEC =
            StreamCodec.ofMember(WBUpdatePacket::encode, WBUpdatePacket::decode);

    @Override
    public Type<WBUpdatePacket> type() {
        return TYPE;
    }

    private final int witchId;
    private final CompoundTag tag;

    public WBUpdatePacket(int witchId, CompoundTag tag) {
        this.witchId = witchId;
        this.tag = tag;
    }

    public WBUpdatePacket(LivingEntity livingEntity) {
        this.witchId = livingEntity.getId();
        this.tag = WitchBarterProvider.save(new CompoundTag(), livingEntity.getData(WitchBarterProvider.WITCH_BARTER));
    }

    public static void encode(WBUpdatePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.witchId);
        ByteBufCodecs.COMPOUND_TAG.encode(buffer, packet.tag);
    }

    public static WBUpdatePacket decode(RegistryFriendlyByteBuf buffer) {
        return new WBUpdatePacket(buffer.readInt(), ByteBufCodecs.COMPOUND_TAG.decode(buffer));
    }

    public static final class ClientHandler {
        public static void consume(WBUpdatePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientLevel) {
                        Entity entity = clientLevel.getEntity(packet.witchId);
                        if (entity instanceof LivingEntity living && WitchBarterProvider.supports(living)) {
                            WitchBarterProvider.load(packet.tag, living.getData(WitchBarterProvider.WITCH_BARTER));
                        }
                    }
                }

            });

        }
    }
}
