package com.Polarice3.Goety.api.entities;

import com.Polarice3.Goety.common.world.data.ChunkLoadData;
import com.Polarice3.Goety.utils.ModTicketTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IChunkLoader {

    default int selfLoadRadius() {
        return 5;
    }

    default long getTicketTime() {
        return 0;
    }

    default void setTicketTime(long time) {

    }

    default long decreaseTicketTime() {
        long ticket = this.getTicketTime() - 1L;
        this.setTicketTime(ticket);
        return ticket;
    }

    default boolean shouldChunkLoad(){
        return false;
    }

    default void chunkLoad() {
        if (this instanceof Mob mob){
            if (mob.level() instanceof ServerLevel serverLevel) {
                if (this.shouldChunkLoad()) {
                    if (this.decreaseTicketTime() <= 0L) {
                        serverLevel.getChunkSource().addTicketWithRadius(ModTicketTypes.SERVANT.get(), mob.chunkPosition(), this.selfLoadRadius());
                        serverLevel.resetEmptyTime();
                        this.setTicketTime(ModTicketTypes.SERVANT.get().timeout() - 1L);
                    }
                } else if (this.getTicketTime() > 0) {
                    this.setTicketTime(0);
                }
            }
        }
    }

    default void forceChunkLoadSelf() {
        if (this instanceof Mob mob){
            if (mob.level() instanceof ServerLevel serverLevel) {
                serverLevel.getChunkSource().addTicketWithRadius(ModTicketTypes.SERVANT.get(), mob.chunkPosition(), this.selfLoadRadius());
                serverLevel.resetEmptyTime();
            }
        }
    }

    default void chunkLoadTarget(BlockPos blockPos) {
        if (blockPos != null) {
            if (this instanceof Mob mob) {
                if (mob.level() instanceof ServerLevel serverLevel) {
                    if (this.shouldChunkLoad()) {
                        if (this.getTicketTime() <= 0L) {
                            serverLevel.getChunkSource().addTicketWithRadius(ModTicketTypes.SERVANT.get(), ChunkPos.containing(blockPos), 9);
                            serverLevel.resetEmptyTime();
                        }
                    }
                }
            }
        }
    }

    default boolean saveDataCheck() {
        return true;
    }

    default void saveDataChecked() {
    }

    default void chunkLoadBlock() {
        if (this instanceof BlockEntity blockEntity) {
            if (this.shouldChunkLoad()) {
                if (blockEntity.getLevel() instanceof ServerLevel world) {
                    ChunkPos chunkPos = world.getChunkAt(blockEntity.getBlockPos()).getPos();
                    this.decreaseTicketTime();
                    if (this.getTicketTime() <= 0L) {
                        world.getChunkSource().addTicketWithRadius(ModTicketTypes.BLOCK.get(), chunkPos, this.selfLoadRadius());
                        this.setTicketTime(ModTicketTypes.BLOCK.get().timeout() - 1L);
                        if (this.saveDataCheck()) {
                            ChunkLoadData data = ChunkLoadData.get(world);
                            if (!data.hasPosition(blockEntity.getBlockPos())) {
                                data.addPosition(blockEntity.getBlockPos(), this.selfLoadRadius());
                                this.saveDataChecked();
                            }
                        }
                    }
                }
            }
        }
    }
}
