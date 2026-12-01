package com.Polarice3.Goety.common.network.server;

import net.minecraft.core.particles.SpellParticleOption;

import net.minecraft.core.particles.ColorParticleOption;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.BrewUtils;
import com.Polarice3.Goety.utils.ParticleUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;


public class SAddBrewParticlesPacket implements CustomPacketPayload {
    public static final Type<SAddBrewParticlesPacket> TYPE = new Type<>(Goety.location("channel/48"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SAddBrewParticlesPacket> CODEC =
            StreamCodec.ofMember(SAddBrewParticlesPacket::encode, SAddBrewParticlesPacket::decode);

    @Override
    public Type<SAddBrewParticlesPacket> type() {
        return TYPE;
    }

    private final ItemStack itemStack;
    private final BlockPos blockPos;
    private final boolean instant;
    private final int color;

    public SAddBrewParticlesPacket(ItemStack itemStack, BlockPos blockPos, boolean instant, int color){
        this.itemStack = itemStack;
        this.blockPos = blockPos;
        this.instant = instant;
        this.color = color;
    }

    public static void encode(SAddBrewParticlesPacket packet, RegistryFriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, packet.itemStack);
        buffer.writeBlockPos(packet.blockPos);
        buffer.writeBoolean(packet.instant);
        buffer.writeInt(packet.color);
    }

    public static SAddBrewParticlesPacket decode(RegistryFriendlyByteBuf buffer) {
        return new SAddBrewParticlesPacket(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), buffer.readBlockPos(), buffer.readBoolean(), buffer.readInt());
    }

    public static final class ClientHandler {
        public static void consume(SAddBrewParticlesPacket packet, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                Level level = Goety.PROXY.getLevel();
                if (level instanceof ClientLevel clientWorld) {
                    int area = BrewUtils.getAreaOfEffect(packet.itemStack) + 4;
                    Vec3 vec3 = Vec3.atBottomCenterOf(packet.blockPos);

                    for(int l = 0; l < 8; ++l) {
                        clientWorld.addParticle(new ItemParticleOption(ParticleTypes.ITEM, ModItems.SPLASH_BREW.get()), vec3.x, vec3.y, vec3.z, clientWorld.getRandom().nextGaussian() * 0.15D, clientWorld.getRandom().nextDouble() * 0.2D, clientWorld.getRandom().nextGaussian() * 0.15D);
                    }

                    float f0 = (float)(packet.color >> 16 & 255) / 255.0F;
                    float f1 = (float)(packet.color >> 8 & 255) / 255.0F;
                    float f2 = (float)(packet.color & 255) / 255.0F;
                    ParticleOptions particleoptions = SpellParticleOption.create(packet.instant ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT, packet.color | 0xFF000000, 1.0F);

                    for(int j3 = 0; j3 < 100 * (BrewUtils.getAreaOfEffect(packet.itemStack) + 1); ++j3) {
                        float f3 = clientWorld.getRandom().nextFloat() * area;
                        float f4 = clientWorld.getRandom().nextFloat() * (float)(Math.PI * (area / 2.0F));
                        double d1 = Math.cos(f4) * f3;
                        double d2 = 0.01D + clientWorld.getRandom().nextDouble() * 0.5D + (area / 10.0D);
                        double d3 = Math.sin(f4) * f3;
                        Particle particle = ParticleUtil.addParticleInternal(particleoptions, particleoptions.getType().getOverrideLimiter(), vec3.x + d1 * 0.1D, vec3.y + 0.3D, vec3.z + d3 * 0.1D, d1, d2, d3);
                        if (particle != null) {
                            float f5 = 0.75F + clientWorld.getRandom().nextFloat() * 0.25F;
                            if (particle instanceof SingleQuadParticle quad) {
                                quad.setColor(f0 * f5, f1 * f5, f2 * f5);
                            }
                            particle.setPower((float)f3);
                        }
                    }

                    clientWorld.playLocalSound(packet.blockPos.getX(), packet.blockPos.getY(), packet.blockPos.getZ(), SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, clientWorld.getRandom().nextFloat() * 0.1F + 0.9F, false);
                }
            });

        }
    }
}
