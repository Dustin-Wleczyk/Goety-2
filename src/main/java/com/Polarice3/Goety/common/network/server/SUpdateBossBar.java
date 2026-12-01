package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class SUpdateBossBar implements CustomPacketPayload {
    public static final Type<SUpdateBossBar> TYPE = new Type<>(Goety.location("channel/53"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SUpdateBossBar> CODEC =
            StreamCodec.ofMember(SUpdateBossBar::encode, SUpdateBossBar::decode);

    @Override
    public Type<SUpdateBossBar> type() {
        return TYPE;
    }

    private final UUID bar;
    private final int boss;
    private final boolean remove;

    public SUpdateBossBar(UUID bar, int boss, boolean remove) {
        this.bar = bar;
        this.boss = boss;
        this.remove = remove;
    }

    public SUpdateBossBar(UUID bar, Mob boss, boolean remove) {
        this.bar = bar;
        this.boss = boss.getId();
        this.remove = remove;
    }

    public static void encode(SUpdateBossBar packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.bar);
        buffer.writeInt(packet.boss);
        buffer.writeBoolean(packet.remove);
    }

    public static SUpdateBossBar decode(RegistryFriendlyByteBuf buffer) {
        return new SUpdateBossBar(buffer.readUUID(), buffer.readInt(), buffer.readBoolean());
    }

    public static final class ClientHandler {
        public static void consume(SUpdateBossBar packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = ctx.player();
                if (player != null) {
                    Entity entity = player.level().getEntity(packet.boss);
                    if (entity instanceof Mob mob) {
                        if (packet.remove) {
                            Goety.PROXY.removeBossBar(packet.bar, mob);
                        } else {
                            Goety.PROXY.addBossBar(packet.bar, mob);
                        }
                    }
                }
            });

        }
    }
}
