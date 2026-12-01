package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;


public class CPrisonerMinePacket implements CustomPacketPayload {
    public static final Type<CPrisonerMinePacket> TYPE = new Type<>(Goety.location("channel/31"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CPrisonerMinePacket> CODEC =
            StreamCodec.ofMember(CPrisonerMinePacket::encode, CPrisonerMinePacket::decode);

    @Override
    public Type<CPrisonerMinePacket> type() {
        return TYPE;
    }

    public int mob;

    public CPrisonerMinePacket(int id) {
        this.mob = id;
    }

    public static void encode(CPrisonerMinePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.mob);
    }

    public static CPrisonerMinePacket decode(RegistryFriendlyByteBuf buffer) {
        return new CPrisonerMinePacket(buffer.readInt());
    }

    public static void consume(CPrisonerMinePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                Entity entity = playerEntity.level().getEntity(packet.mob);
                if (entity instanceof Prisoner prisoner) {
                    ItemHelper.hurtAndBreak(prisoner.getMainHandItem(), MobsConfig.PrisonerMiningDurability.get(), prisoner);
                    prisoner.mineTimes += 1;
                }
            }
        });

    }
}
