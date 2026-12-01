package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.api.blocks.IEnchantedBlock;
import com.Polarice3.Goety.common.blocks.PlinthBlock;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

//Backported from Goety 3, made by Vivideru: https://github.com/Vivideru/Goety-3/blob/main/src/main/java/com/Vivideru/Goety/common/blocks/entities/PlinthBlockEntity.java
public class PlinthBlockEntity extends BlockEntity implements IEnchantedBlock {
    public static final int BASE_RADIUS = 4;
    public static final int RADIUS_PER_LEVEL = 6;
    private final Object2IntMap<ResourceKey<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
    @Nullable
    private UUID occupant;
    private int tickCount;

    public PlinthBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLINTH.get(), pos, state);
    }

    @Override
    public Object2IntMap<ResourceKey<Enchantment>> getEnchantments() {
        return this.enchantments;
    }

    public int getRadius() {
        return BASE_RADIUS + RADIUS_PER_LEVEL * this.getRadiusLevel();
    }

    public int getRadiusLevel() {
        return this.enchantments.getInt(ModEnchantments.RADIUS);
    }

    @Nullable
    public UUID getOccupant() {
        return this.occupant;
    }

    public void setOccupant(@Nullable UUID occupant) {
        this.occupant = occupant;
        this.setChanged();
        if (occupant == null) {
            this.setCharged(false);
        }
    }

    public void setCharged(boolean charged) {
        this.updateCharged(charged);
    }

    @Nullable
    public Mob getOccupantMob() {
        if (this.level instanceof ServerLevel serverLevel) {
            if (this.occupant != null) {
                Entity entity = serverLevel.getEntity(this.occupant);
                return entity instanceof Mob mob && mob.isAlive() ? mob : null;
            }
        }
        return null;
    }

    public Vec3 restPosition() {
        return new Vec3(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.125D, this.worldPosition.getZ() + 0.5D);
    }

    private void updateCharged(boolean charged) {
        if (this.level != null) {
            BlockState state = this.getBlockState();
            if (state.hasProperty(PlinthBlock.CHARGED) && state.getValue(PlinthBlock.CHARGED) != charged) {
                this.level.setBlock(this.worldPosition, state.setValue(PlinthBlock.CHARGED, charged), 3);
            }
        }
    }

    public void tick() {
        if (this.level instanceof ServerLevel serverLevel) {
            ++this.tickCount;
            if (this.tickCount % 10 == 0) {
                PlinthHooks.tickPlinth(serverLevel, this, this.tickCount % 20 == 0);
            }
        }
    }

    public void release() {
        if (this.level instanceof ServerLevel) {
            Mob mob = this.getOccupantMob();
            if (mob != null) {
                PlinthHooks.wake(mob, null);
                PlinthHooks.clearPlinth(mob);
            }
        }
        this.occupant = null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        this.saveEnchants(tag);
        output.store(tag);
        if (this.occupant != null) {
            output.store("Occupant", UUIDUtil.CODEC, this.occupant);
        }
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.loadEnchants(EntitySaveData.read(input));
        this.occupant = input.read("Occupant", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        this.release();
        super.preRemoveSideEffects(pos, state);
    }
}
