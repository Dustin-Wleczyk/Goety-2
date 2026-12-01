package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.LootingExplosion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class SLootingExplosionPacket implements CustomPacketPayload {
    public static final Type<SLootingExplosionPacket> TYPE = new Type<>(Goety.location("channel/43"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SLootingExplosionPacket> CODEC =
            StreamCodec.ofMember(SLootingExplosionPacket::encode, SLootingExplosionPacket::decode);

    @Override
    public Type<SLootingExplosionPacket> type() {
        return TYPE;
    }

    private final double x;
    private final double y;
    private final double z;
    private final float power;
    private final float knockbackX;
    private final float knockbackY;
    private final float knockbackZ;

    public SLootingExplosionPacket(double p_132115_, double p_132116_, double p_132117_, float p_132118_, @Nullable Vec3 p_132120_) {
        this.x = p_132115_;
        this.y = p_132116_;
        this.z = p_132117_;
        this.power = p_132118_;
        if (p_132120_ != null) {
            this.knockbackX = (float)p_132120_.x;
            this.knockbackY = (float)p_132120_.y;
            this.knockbackZ = (float)p_132120_.z;
        } else {
            this.knockbackX = 0.0F;
            this.knockbackY = 0.0F;
            this.knockbackZ = 0.0F;
        }
    }

    public static void encode(SLootingExplosionPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeFloat((float)packet.x);
        buffer.writeFloat((float)packet.y);
        buffer.writeFloat((float)packet.z);
        buffer.writeFloat(packet.power);
        buffer.writeFloat(packet.knockbackX);
        buffer.writeFloat(packet.knockbackY);
        buffer.writeFloat(packet.knockbackZ);
    }

    public static SLootingExplosionPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SLootingExplosionPacket(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat()));
    }

    public static final class ClientHandler {
        public static void consume(SLootingExplosionPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = Goety.PROXY.getPlayer();
                if (player != null){
                    LootingExplosion.playEffects(player.level(), packet.x, packet.y, packet.z, packet.power, false);
                    player.setDeltaMovement(player.getDeltaMovement().add(packet.knockbackX, packet.knockbackY, packet.knockbackZ));
                }
            });

        }
    }
}
