package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class SSetPlayerOwnerPacket implements CustomPacketPayload {
    public static final Type<SSetPlayerOwnerPacket> TYPE = new Type<>(Goety.location("channel/52"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SSetPlayerOwnerPacket> CODEC =
            StreamCodec.ofMember(SSetPlayerOwnerPacket::encode, SSetPlayerOwnerPacket::decode);

    @Override
    public Type<SSetPlayerOwnerPacket> type() {
        return TYPE;
    }

    private final UUID summoned;

    public SSetPlayerOwnerPacket(Entity summoned){
        this.summoned = summoned.getUUID();
    }

    public SSetPlayerOwnerPacket(UUID summoned){
        this.summoned = summoned;
    }

    public static void encode(SSetPlayerOwnerPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.summoned);
    }

    public static SSetPlayerOwnerPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SSetPlayerOwnerPacket(buffer.readUUID());
    }

    public static final class ClientHandler {
        public static void consume(SSetPlayerOwnerPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.flow() == PacketFlow.CLIENTBOUND) {
                    Level level = Goety.PROXY.getLevel();
                    if (level instanceof ClientLevel clientWorld) {
                        Entity entity = EntityFinder.getEntityByUuiDGlobal(packet.summoned).isPresent() ? EntityFinder.getEntityByUuiDGlobal(packet.summoned).get() : null;
                        Player playerEntity = Goety.PROXY.getPlayer();
                        if (entity != null && playerEntity != null) {
                            if (entity instanceof IOwned owned) {
                                owned.setTrueOwner(playerEntity);
                            }
                        }
                    }
                }
            });

        }
    }
}
