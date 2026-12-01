package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity;
import com.Polarice3.Goety.common.blocks.properties.ModStateProperties;
import com.Polarice3.Goety.utils.MathHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class BrewCauldronRenderer implements BlockEntityRenderer<BrewCauldronBlockEntity, BlockEntityRenderState> {
    public static final Identifier WATER = Identifier.parse("block/water_still");

    public BrewCauldronRenderer(BlockEntityRendererProvider.Context p_i226007_1_) {
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
    }

    @Override
    public void extractRenderState(BrewCauldronBlockEntity entity, BlockEntityRenderState state, float partialTick,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        if (entity.getLevel() instanceof ClientLevel world) {
            BlockPos pos = entity.getBlockPos();
            int level = entity.getBlockState().getValue(ModStateProperties.LEVEL_BREW);
            if (level > 0) {
                if (entity.isHeated() && !Minecraft.getInstance().isPaused()) {
                    float fluidHeight = 0;
                    float width = 0.35f;
                    switch (entity.getBlockState().getValue(ModStateProperties.LEVEL_BREW)) {
                        case 1 -> fluidHeight = 0.225f;
                        case 2 -> {
                            fluidHeight = 0.425f;
                            width = 0.3f;
                        }
                        case 3 -> fluidHeight = 0.625f;
                    }
                    if (fluidHeight > 0) {
                        double[] rgb = MathHelper.rgbParticle(entity.getColor());
                        if (entity.mode == BrewCauldronBlockEntity.Mode.BREWING) {
                            if (entity.isBrewing){
                                world.addParticle(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + fluidHeight, pos.getZ() + 0.5, 0.0F, 0.0F, 0.0F);
                            } else if (entity.getLevel().getGameTime() % 20 == 0){
                                world.addParticle(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + fluidHeight, pos.getZ() + 0.5, 0.0F, 0.0F, 0.0F);
                            }
                        } else if (entity.mode == BrewCauldronBlockEntity.Mode.COMPLETED){
                            world.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                                            (float) rgb[0], (float) rgb[1], (float) rgb[2]),
                                    pos.getX() + 0.5, pos.getY() + fluidHeight, pos.getZ() + 0.5, 0, 0, 0);
                        } else if (entity.mode == BrewCauldronBlockEntity.Mode.FAILED){
                            world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + fluidHeight, pos.getZ() + 0.5, 0.0F, 0.0F, 0.0F);
                        }
                        world.addParticle(ModParticleTypes.BREW_BUBBLE.get(), pos.getX() + 0.5 + Mth.nextDouble(world.getRandom(), -width, width), pos.getY() + fluidHeight, pos.getZ() + 0.5 + Mth.nextDouble(world.getRandom(), -width, width), rgb[0], rgb[1], rgb[2]);
                    }
                }
            }
        }
    }
}
