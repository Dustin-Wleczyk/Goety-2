package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;


public class CDismissServantsPacket implements CustomPacketPayload {
    public static final Type<CDismissServantsPacket> TYPE = new Type<>(Goety.location("channel/33"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CDismissServantsPacket> CODEC =
            StreamCodec.ofMember(CDismissServantsPacket::encode, CDismissServantsPacket::decode);

    @Override
    public Type<CDismissServantsPacket> type() {
        return TYPE;
    }

    public static void encode(CDismissServantsPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CDismissServantsPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CDismissServantsPacket();
    }

    public static void consume(CDismissServantsPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer playerEntity = (ServerPlayer) ctx.player();

            if (playerEntity != null) {
                if (playerEntity.level() instanceof ServerLevel serverLevel){
                    for (Entity entity : serverLevel.getAllEntities()){
                        if (entity instanceof IOwned owned && owned instanceof LivingEntity livingEntity && owned.getTrueOwner() == playerEntity){
                            if (owned.isLimitedLife() && !SEHelper.getGroundedEntities(playerEntity).contains(livingEntity) && !SEHelper.getGroundedEntityTypes(playerEntity).contains(entity.getType())) {
                                owned.dismiss();
                                entity.playSound(ModSounds.ROAR_SPELL.get(), 0.5F, 2.0F);
                            }
                        }
                    }
                }
            }
        });

    }
}
