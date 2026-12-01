package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.common.capabilities.soulenergy.ISoulEnergy;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class ArcaBlockEntity extends OwnedBlockEntity {
    public int tickCount;
    private float activeRotation;

    public ArcaBlockEntity(BlockPos p_155301_, BlockState p_155302_) {
        super(ModBlockEntities.ARCA.get(), p_155301_, p_155302_);
    }

    @Override
    public boolean shouldChunkLoad() {
        return true;
    }

    public void tick() {
        ++this.tickCount;
        ++this.activeRotation;
        this.chunkLoadBlock();
    }

    public float getActiveRotation(float p_205036_1_) {
        return (activeRotation + p_205036_1_) * -0.0375F;
    }

    public void generateParticles() {
        if (SEHelper.getSESouls(getPlayer()) <= 0){
            return;
        }
        BlockPos blockpos = this.getBlockPos();

        if (this.level != null) {
            if (!this.level.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel) this.level;
                double d0 = (double) blockpos.getX() + this.level.getRandom().nextDouble();
                double d1 = (double) blockpos.getY() + this.level.getRandom().nextDouble();
                double d2 = (double) blockpos.getZ() + this.level.getRandom().nextDouble();
                for (int p = 0; p < 4; ++p) {
                    serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverWorld.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 1, 0.0D, 5.0E-4D, 0.0D, 5.0E-4D);
                }
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.getPlayer() != null) {
            ISoulEnergy souls = SEHelper.getCapability(this.getPlayer());
            if (pos.equals(souls.getArcaBlock())
                    && (souls.getArcaBlockDimension() == null || this.level == null || souls.getArcaBlockDimension().equals(this.level.dimension()))) {
                souls.setSEActive(false);
                souls.setArcaBlock(null);
                souls.setArcaRevivePos(null);
                souls.setArcaBlockDimension(null);
                SEHelper.sendSEUpdatePacket(this.getPlayer());
            }
        }
        super.preRemoveSideEffects(pos, state);
    }
}
