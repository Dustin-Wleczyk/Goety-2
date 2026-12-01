package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.fluids.EndMineralFluidType;
import com.Polarice3.Goety.common.blocks.fluids.EndMudFluidType;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import com.Polarice3.Goety.common.blocks.fluids.VoidFluidType;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class ClientFluidEvents {
    private ClientFluidEvents() {
    }

    @SubscribeEvent
    public static void registerModels(RegisterFluidModelsEvent event) {
        FluidTintSource depthTint = new FluidTintSource() {
            @Override
            public int color(FluidState state) {
                return -1;
            }

            @Override
            public int colorInWorld(FluidState state, BlockState block, BlockAndTintGetter level, BlockPos pos) {
                float fade = level.getFluidState(pos.above()).getType().isSame(state.getType()) ? 1.0F : 0.5F;
                int alpha = Mth.floor(Mth.lerp(fade, 0.45F, 1.0F) * 255.0F + 0.5F);
                return alpha << 24 | 0xFFFFFF;
            }
        };
        event.register(model(EndMineralFluidType.FLUID_STILL, EndMineralFluidType.FLUID_FLOWING, true, depthTint),
                ModFluids.END_MINERAL_FLUID_SOURCE, ModFluids.END_MINERAL_FLUID_FLOWING);
        event.register(model(EndMudFluidType.FLUID_STILL, EndMudFluidType.FLUID_FLOWING, false, null),
                ModFluids.END_MUD_FLUID_SOURCE, ModFluids.END_MUD_FLUID_FLOWING);
        event.register(model(VoidFluidType.FLUID_STILL, VoidFluidType.FLUID_FLOWING, false, null),
                ModFluids.VOID_FLUID_SOURCE, ModFluids.VOID_FLUID_FLOWING);
    }

    private static FluidModel.Unbaked model(Identifier still, Identifier flowing, boolean translucent, @Nullable FluidTintSource tint) {
        return new FluidModel.Unbaked(new Material(still, translucent), new Material(flowing, translucent), null, tint);
    }

    @SubscribeEvent
    public static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new FluidView(EndMineralFluidType.OVERLAY, 0.55F, 1.0F, 0.0F, false),
                ModFluids.END_MINERAL_FLUID_TYPE);
        event.registerFluidType(new FluidView(EndMudFluidType.OVERLAY, 140.0F / 255.0F, 140.0F / 255.0F, 140.0F / 255.0F, true),
                ModFluids.END_MUD_FLUID_TYPE);
        event.registerFluidType(new FluidView(VoidFluidType.OVERLAY, 16.0F / 255.0F, 0.0F, 24.0F / 255.0F, true),
                ModFluids.VOID_FLUID_TYPE);
    }

    private record FluidView(Identifier overlay, float red, float green, float blue, boolean robeAffectsFog)
            implements IClientFluidTypeExtensions {
        @Override
        public Identifier getRenderOverlayTexture(Minecraft minecraft) {
            return this.overlay;
        }

        @Override
        public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                                   float darkenWorldAmount, Vector4f fogColor) {
            fogColor.set(this.red, this.green, this.blue, fogColor.w);
        }

        @Override
        public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance,
                                    float partialTick, FogData fog) {
            float start = 0.0F;
            float end = 3.0F;
            if (this.robeAffectsFog) {
                if (camera.entity().isSpectator()) {
                    start = -8.0F;
                    end = renderDistance * 0.5F;
                } else if (!(camera.entity() instanceof LivingEntity living && CuriosFinder.hasVoidRobe(living))) {
                    start = 0.25F;
                    end = 1.0F;
                }
            }
            fog.environmentalStart = start;
            fog.environmentalEnd = end;
            fog.skyEnd = end;
            fog.cloudEnd = end;
        }
    }
}
