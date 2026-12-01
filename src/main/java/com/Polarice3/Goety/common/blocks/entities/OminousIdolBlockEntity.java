package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.OminousIdolBlock;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.items.block.OminousIdolBlockItem;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.LinkedServantData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OminousIdolBlockEntity extends OwnedBlockEntity {
    public static String ILLAGER_LIST = OminousIdolBlockItem.ILLAGER_LIST;
    public static String CLIENT_ID_LIST = "client_id_list";
    public List<RaiderServant> illagers = new ArrayList<>();
    public List<UUID> uuids = new ArrayList<>();
    public List<Integer> ids = new ArrayList<>();
    public int clientCount = 0;
    private CursedCageBlockEntity cursedCageTile;
    public boolean isEmpty = false;

    public OminousIdolBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.OMINOUS_IDOL.get(), p_155229_, p_155230_);
    }

    @Override
    public boolean shouldChunkLoad() {
        return this.level instanceof ServerLevel && !this.uuids.isEmpty();
    }

    @Override
    public int selfLoadRadius() {
        return 9;
    }

    public void tick(){
        if (this.level != null) {
            if (this.level instanceof ServerLevel serverLevel) {
                if (!this.uuids.isEmpty()) {
                    this.chunkLoadBlock();
                    this.illagers.removeIf(raider -> raider.isRemoved() || !raider.isAlive() || !this.uuids.contains(raider.getUUID()));
                    if (this.uuids.removeIf(uuid -> {
                        Entity entity = EntityFinder.getEntityByUuiD(serverLevel, uuid);
                        if (entity == null) {
                            return false;
                        }
                        if (!(entity instanceof RaiderServant raider) || !raider.isAlive()
                                || (raider.getIdol() != null && raider.getIdol() != this)) {
                            this.illagers.remove(entity);
                            return true;
                        }
                        if (!this.illagers.contains(raider)) {
                            this.illagers.add(raider);
                        }
                        return false;
                    })) {
                        this.markUpdated();
                    }
                    if (!this.getIllagers().isEmpty()) {
                        for (RaiderServant raider : this.getIllagers()) {
                            if (raider.isAlive() && raider.getIdol() == this) {
                                if (!this.ids.contains(raider.getId())) {
                                    this.ids.add(raider.getId());
                                    this.markUpdated();
                                }
                            }
                            if (!BlockFinder.samePos(raider.getRevivePos(), this.getBlockPos())) {
                                raider.setRevivePos(this.getBlockPos());
                                raider.setReviveDim(this.level.dimension());
                            }
                        }
                    }
                }
                if (!this.ids.isEmpty()) {
                    this.isEmpty = false;
                    if (this.ids.removeIf(integer -> {
                        Entity entity = serverLevel.getEntity(integer);
                        if (entity instanceof RaiderServant raider) {
                            return !raider.isAlive() || raider.isRemoved();
                        } else {
                            return true;
                        }
                    })) {
                        this.markUpdated();
                    }
                } else if (!this.isEmpty) {
                    this.markUpdated();
                    this.isEmpty = true;
                }
                this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(OminousIdolBlock.POWERED, this.checkCage() && !this.getIllagers().isEmpty()), 3);
            }
            this.clientCount = this.ids.size();
        }
    }

    public List<RaiderServant> getIllagers() {
        return this.illagers;
    }

    public void addIllager(RaiderServant raider){
        addIllagerId(raider.getUUID());
    }

    public void addIllagerId(UUID id) {
        if (!this.uuids.contains(id)) {
            this.uuids.add(id);
            this.markUpdated();
        }
    }

    public void removeIllager(RaiderServant raider) {
        if (this.uuids.remove(raider.getUUID())) {
            this.illagers.remove(raider);
            this.ids.remove(Integer.valueOf(raider.getId()));
            this.markUpdated();
        }
    }

    public boolean hasSpace() {
        return this.getIllagers().size() < MainConfig.OminousIdolLimit.get();
    }

    public List<UUID> getUuids(){
        return this.uuids;
    }

    public List<Integer> getIds(){
        return this.ids;
    }

    public int getClientCount() {
        return this.clientCount;
    }

    private boolean checkCage() {
        if (this.level != null) {
            BlockPos pos = this.getBlockPos().below();
            BlockState blockState = this.level.getBlockState(pos);
            if (blockState.is(ModBlocks.CURSED_CAGE_BLOCK.get())) {
                BlockEntity tileentity = this.level.getBlockEntity(pos);
                if (tileentity instanceof CursedCageBlockEntity) {
                    this.cursedCageTile = (CursedCageBlockEntity) tileentity;
                    return !cursedCageTile.getItem().isEmpty();
                }
            }
        }
        return false;
    }

    public int getSoulEnergy() {
        if (this.level != null) {
            if (this.cursedCageTile != null) {
                return this.cursedCageTile.getSouls();
            }
        }
        return 0;
    }

    public void siphonSoulEnergy(int souls) {
        if (this.level != null) {
            if (this.cursedCageTile != null) {
                this.cursedCageTile.decreaseSouls(souls);
            }
        }
    }

    @Override
    public void readNetwork(CompoundTag tag) {
        super.readNetwork(tag);
        this.uuids.clear();
        this.uuids.addAll(LinkedServantData.read(tag, ILLAGER_LIST));
        this.ids.clear();
        ListTag clientIds = tag.getListOrEmpty(CLIENT_ID_LIST);
        for (int i = 0; i < clientIds.size(); i++) {
            clientIds.getInt(i).filter(id -> !this.ids.contains(id)).ifPresent(this.ids::add);
        }
        this.clientCount = this.ids.size();
    }

    @Override
    public CompoundTag writeNetwork(CompoundTag tag) {
        super.writeNetwork(tag);
        LinkedServantData.write(tag, ILLAGER_LIST, this.uuids);
        if (!this.ids.isEmpty()) {
            ListTag list = new ListTag();
            this.ids.stream().distinct().map(IntTag::valueOf).forEach(list::add);
            tag.put(CLIENT_ID_LIST, list);
        }
        return tag;
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 2);
        }
    }
}
