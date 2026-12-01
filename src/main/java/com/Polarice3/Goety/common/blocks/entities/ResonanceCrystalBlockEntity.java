package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.api.blocks.entities.IWindPowered;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.blocks.ResonanceCrystalBlock;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.common.items.block.ResonanceBlockItem;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.LinkedServantData;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ResonanceCrystalBlockEntity extends ModBlockEntity implements IWindPowered {
    public static String GOLEM_LIST = ResonanceBlockItem.GOLEM_LIST;
    public static String BLOCK_LIST = "BlockList";
    public List<BlockPos> blockPosList = new ArrayList<>();
    public List<SquallGolem> squallGolems = new ArrayList<>();
    public List<UUID> uuids = new ArrayList<>();
    public int active;
    private boolean isOn;
    public boolean showBlock;

    public ResonanceCrystalBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.RESONANCE_CRYSTAL.get(), p_155229_, p_155230_);
    }

    @Override
    public boolean shouldChunkLoad() {
        return this.getBlockState().getValue(ResonanceCrystalBlock.POWERED);
    }

    public void tick(){
        if (this.level != null) {
            if (this.active > 0) {
                --this.active;
            }
            if (this.getBlockState().getValue(ResonanceCrystalBlock.POWERED)) {
                if (!this.isOn){
                    this.level.playSound(null, this.getBlockPos(), ModSounds.RESONANCE_CRYSTAL_ON.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.isOn = true;
                } else {
                    if (this.level.getGameTime() % MathHelper.secondsToTicks(6) == 0){
                        this.level.playSound(null, this.getBlockPos(), ModSounds.RESONANCE_CRYSTAL_LOOP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    }
                }
                if (this.level instanceof ServerLevel world) {
                    this.chunkLoadBlock();
                    BlockPos blockPos = this.getBlockPos();
                    ServerParticleUtil.gatheringBlockParticles(ModParticleTypes.RESONANCE_GATHER.get(), blockPos, world);
                    ServerParticleUtil.windParticle(world, ColorUtil.WHITE, 1.0F + world.getRandom().nextFloat() * 0.5F, 0.0F, -1, Vec3.atBottomCenterOf(blockPos));

                    if (!this.uuids.isEmpty()) {
                        this.squallGolems.removeIf(golem -> golem.isRemoved() || !golem.isAlive() || !this.uuids.contains(golem.getUUID()));
                        if (this.uuids.removeIf(id -> {
                            Entity entity = EntityFinder.getEntityByUuiD(world, id);
                            if (entity == null) {
                                return false;
                            }
                            if (!(entity instanceof SquallGolem golem) || !golem.isAlive()) {
                                this.squallGolems.remove(entity);
                                return true;
                            }
                            if (!this.squallGolems.contains(golem)) {
                                this.squallGolems.add(golem);
                            }
                            return false;
                        })) {
                            this.setChanged();
                        }
                    }
                    this.activateGolems();
                }
                if (!this.getBlockPosList().isEmpty()){
                    for (BlockPos blockPos1 : this.getBlockPosList()){
                        BlockEntity blockEntity = this.level.getBlockEntity(blockPos1);
                        if (blockEntity instanceof ResonanceCrystalBlockEntity crystalBlock){
                            crystalBlock.activate(20);
                        }
                    }
                }
            } else {
                if (this.isOn){
                    this.level.playSound(null, this.getBlockPos(), ModSounds.RESONANCE_CRYSTAL_OFF.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.isOn = false;
                }
            }
            this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(ResonanceCrystalBlock.POWERED, this.active > 0), 3);
        }
    }

    public void activateGolems(){
        if (!this.squallGolems.isEmpty()){
            for (SquallGolem squallGolem : this.squallGolems){
                if (squallGolem != null) {
                    squallGolem.activate(20);
                }
            }
        }
    }

    public List<BlockPos> getBlockPosList() {
        return this.blockPosList;
    }

    public void addBlockPos(BlockPos blockPos){
        if (!this.blockPosList.contains(blockPos)) {
            this.blockPosList.add(blockPos);
        }
    }

    public void removeBlockPos(BlockPos blockPos){
        this.blockPosList.remove(blockPos);
    }

    public void clearBlocks(){
        this.blockPosList.clear();
    }

    public List<SquallGolem> getSquallGolems() {
        return this.squallGolems;
    }

    public void addSquallGolem(SquallGolem squallGolem){
        this.addGolemId(squallGolem.getUUID());
    }

    public void addGolemId(UUID id) {
        if (!this.uuids.contains(id)) {
            this.uuids.add(id);
            this.setChanged();
        }
    }

    public List<UUID> getUuids(){
        return this.uuids;
    }

    @Override
    public int activeTicks() {
        return this.active;
    }

    @Override
    public void activate(int tick) {
        this.active = tick;
        this.setChanged();
    }

    public boolean isShowBlock(){
        return this.showBlock;
    }

    public void setShowBlock(boolean showBlock){
        this.showBlock = showBlock;
        this.setChanged();
    }

    @Override
    public void readNetwork(CompoundTag tag) {
        this.active = tag.getIntOr("active", 0);
        this.showBlock = tag.getBooleanOr("showBlock", false);
        this.isOn = tag.getBooleanOr("isOn", false);
        this.blockPosList.clear();
        ListTag blocks = tag.getListOrEmpty(BLOCK_LIST);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag legacy = blocks.getCompoundOrEmpty(i);
            if (legacy.contains("X") && legacy.contains("Y") && legacy.contains("Z")) {
                this.addBlockPos(new BlockPos(legacy.getIntOr("X", 0), legacy.getIntOr("Y", 0), legacy.getIntOr("Z", 0)));
            }
        }
        this.uuids.clear();
        this.uuids.addAll(LinkedServantData.read(tag, GOLEM_LIST));
    }

    @Override
    public CompoundTag writeNetwork(CompoundTag tag) {
        tag.putInt("active", this.active);
        tag.putBoolean("showBlock", this.showBlock);
        tag.putBoolean("isOn", this.isOn);
        if (!this.blockPosList.isEmpty()) {
            ListTag blocks = new ListTag();
            for (BlockPos position : this.blockPosList) {
                CompoundTag legacy = new CompoundTag();
                legacy.putInt("X", position.getX());
                legacy.putInt("Y", position.getY());
                legacy.putInt("Z", position.getZ());
                blocks.add(legacy);
            }
            tag.put(BLOCK_LIST, blocks);
        }
        LinkedServantData.write(tag, GOLEM_LIST, this.uuids);
        return tag;
    }
}
