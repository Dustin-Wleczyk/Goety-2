package com.Polarice3.Goety.common.capabilities.misc;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.MiscCapHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;


public class MiscCapUpdatePacket implements CustomPacketPayload {
    public static final Type<MiscCapUpdatePacket> TYPE = new Type<>(Goety.location("channel/3"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MiscCapUpdatePacket> CODEC =
            StreamCodec.ofMember(MiscCapUpdatePacket::encode, MiscCapUpdatePacket::decode);

    @Override
    public Type<MiscCapUpdatePacket> type() {
        return TYPE;
    }

    private final int entityID;
    private final CompoundTag tag;

    public MiscCapUpdatePacket(int id, CompoundTag tag) {
        this.entityID = id;
        this.tag = tag;
    }

    public MiscCapUpdatePacket(LivingEntity living) {
        this.entityID = living.getId();
        this.tag = MiscCapHelper.save(new CompoundTag(), living.getData(MiscProvider.MISC));
    }

    public static void encode(MiscCapUpdatePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.entityID);
        ByteBufCodecs.COMPOUND_TAG.encode(buffer, packet.tag);
    }

    public static MiscCapUpdatePacket decode(RegistryFriendlyByteBuf buffer) {
        return new MiscCapUpdatePacket(buffer.readInt(), ByteBufCodecs.COMPOUND_TAG.decode(buffer));
    }

    public static final class ClientHandler {
        public static void consume(MiscCapUpdatePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientLevel) {
                        Entity entity = clientLevel.getEntity(packet.entityID);
                        if (entity instanceof LivingEntity living) {
                            MiscCapHelper.load(packet.tag, living.getData(MiscProvider.MISC));
                        }
                    }
                }
            });

        }
    }
}
