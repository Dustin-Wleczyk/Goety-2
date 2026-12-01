package com.Polarice3.Goety.common.network.server;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.FungusExplosion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class SFungusExplosionPacket implements CustomPacketPayload {
    public static final Type<SFungusExplosionPacket> TYPE = new Type<>(Goety.location("channel/42"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SFungusExplosionPacket> CODEC =
            StreamCodec.ofMember(SFungusExplosionPacket::encode, SFungusExplosionPacket::decode);

    @Override
    public Type<SFungusExplosionPacket> type() {
        return TYPE;
    }

    private final double x;
    private final double y;
    private final double z;
    private final float power;
    private final float knockbackX;
    private final float knockbackY;
    private final float knockbackZ;

    public SFungusExplosionPacket(double p_132115_, double p_132116_, double p_132117_, float p_132118_, @Nullable Vec3 p_132120_) {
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

    public static void encode(SFungusExplosionPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeFloat((float)packet.x);
        buffer.writeFloat((float)packet.y);
        buffer.writeFloat((float)packet.z);
        buffer.writeFloat(packet.power);
        buffer.writeFloat(packet.knockbackX);
        buffer.writeFloat(packet.knockbackY);
        buffer.writeFloat(packet.knockbackZ);
    }

    public static SFungusExplosionPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SFungusExplosionPacket(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat()));
    }

    public static final class ClientHandler {
        public static void consume(SFungusExplosionPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Player player = Goety.PROXY.getPlayer();
                if (player != null){
                    FungusExplosion.playEffects(player.level(), packet.x, packet.y, packet.z, packet.power);
                    player.setDeltaMovement(player.getDeltaMovement().add(packet.knockbackX, packet.knockbackY, packet.knockbackZ));
                }
            });

        }
    }
}
