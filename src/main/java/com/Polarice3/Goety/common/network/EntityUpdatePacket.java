package com.Polarice3.Goety.common.network;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

public class EntityUpdatePacket implements CustomPacketPayload {
    public static final Type<EntityUpdatePacket> TYPE = new Type<>(Goety.location("channel/0"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EntityUpdatePacket> CODEC =
            StreamCodec.ofMember(EntityUpdatePacket::encode, EntityUpdatePacket::decode);

    @Override
    public Type<EntityUpdatePacket> type() {
        return TYPE;
    }

    private final UUID LivingEntityUUID;
    private CompoundTag tag;

    public EntityUpdatePacket(UUID uuid, CompoundTag tag) {
        this.LivingEntityUUID = uuid;
        this.tag = tag;
    }

    public static void encode(EntityUpdatePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.LivingEntityUUID);
        buffer.writeNbt(packet.tag);
    }

    public static EntityUpdatePacket decode(RegistryFriendlyByteBuf buffer) {
        return new EntityUpdatePacket(buffer.readUUID(), buffer.readNbt());
    }

    public static final class ClientHandler {
        public static void consume(EntityUpdatePacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Entity entity = ctx.player().level().getEntity(packet.LivingEntityUUID);
                    if (entity instanceof LivingEntity livingEntity && packet.tag != null) {
                        livingEntity.getPersistentData().merge(packet.tag);
                    }
                }
            });

        }
    }
}
