package com.Polarice3.Goety.common.blocks.entities;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.client.particles.PortalShockwaveParticleOption;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.MathHelper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.List;

public class NightBeaconBlockEntity extends ChunkLoadBlockEntity {
    List<BeaconBeamSection> beamSections = Lists.newArrayList();
    private List<BeaconBeamSection> checkingBeamSections = Lists.newArrayList();
    private boolean daylightTrue;
    private boolean isNight;
    private boolean hasPortal;
    private boolean isActive;
    private int lastCheckY;

    public NightBeaconBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.NIGHT_BEACON.get(), p_155229_, p_155230_);
    }

    @Override
    public boolean shouldChunkLoad() {
        return this.isActive && !this.beamSections.isEmpty();
    }

    public static void tick(Level p_155108_, BlockPos p_155109_, BlockState p_155110_, NightBeaconBlockEntity p_155111_) {
        p_155111_.chunkLoadBlock();
        int i = p_155109_.getX();
        int j = p_155109_.getY();
        int k = p_155109_.getZ();
        BlockPos blockpos;
        if (p_155111_.lastCheckY < j) {
            blockpos = p_155109_;
            p_155111_.checkingBeamSections = Lists.newArrayList();
            p_155111_.lastCheckY = p_155109_.getY() - 1;
        } else {
            blockpos = new BlockPos(i, p_155111_.lastCheckY + 1, k);
        }

        BeaconBeamSection beaconblockentity$beaconbeamsection = p_155111_.checkingBeamSections.isEmpty() ? null : p_155111_.checkingBeamSections.get(p_155111_.checkingBeamSections.size() - 1);
        int l = p_155108_.getHeight(Heightmap.Types.WORLD_SURFACE, i, k);

        for(int i1 = 0; i1 < 10 && blockpos.getY() <= l; ++i1) {
            BlockState blockstate = p_155108_.getBlockState(blockpos);
            Integer beamColor = blockstate.getBeaconColorMultiplier(p_155108_, blockpos, p_155109_);
            if (beamColor != null) {
                if (p_155111_.checkingBeamSections.size() <= 1) {
                    beaconblockentity$beaconbeamsection = new BeaconBeamSection();
                    p_155111_.checkingBeamSections.add(beaconblockentity$beaconbeamsection);
                } else if (beaconblockentity$beaconbeamsection != null) {
                    beaconblockentity$beaconbeamsection.increaseHeight();
                }
            } else {
                if (beaconblockentity$beaconbeamsection == null || blockstate.getLightDampening() >= 15 && !blockstate.is(Blocks.BEDROCK)) {
                    p_155111_.checkingBeamSections.clear();
                    p_155111_.lastCheckY = l;
                    break;
                }

                beaconblockentity$beaconbeamsection.increaseHeight();
            }

            blockpos = blockpos.above();
            ++p_155111_.lastCheckY;
        }

        if (p_155108_.getGameTime() % 20L == 0L){
            if (!p_155111_.beamSections.isEmpty()) {
                p_155111_.hasPortal = hasPortal(p_155108_, p_155109_);
            }
        }

        if (p_155108_.getGameTime() % 80L == 0L) {
            if (p_155111_.isActive && !p_155111_.beamSections.isEmpty()) {
                playSound(p_155108_, p_155109_, SoundEvents.BEACON_AMBIENT);
            }
        }

        if (p_155108_ instanceof ServerLevel serverLevel && p_155111_.isActive
                && !p_155111_.beamSections.isEmpty()) {
            setClockTime(serverLevel, 18000, true);
        }

        if (p_155111_.lastCheckY >= l) {
            p_155111_.lastCheckY = p_155108_.getMinY() - 1;
            p_155111_.beamSections = p_155111_.checkingBeamSections;
        }

        if (!p_155108_.isClientSide() && p_155108_ instanceof ServerLevel serverLevel) {
            if (!p_155111_.isActive && !serverLevel.dimensionType().hasFixedTime() && !p_155111_.getBeamSections().isEmpty()) {
                playSound(p_155108_, p_155109_, SoundEvents.BEACON_ACTIVATE);
                serverLevel.sendParticles(new PortalShockwaveParticleOption(), i + 0.5F, j, k + 0.5F, 0, 0, 0, 0, 0);
                p_155111_.isActive = true;
                p_155111_.setChanged();
            } else if (p_155111_.isActive && p_155111_.getBeamSections().isEmpty()){
                playSound(p_155108_, p_155109_, SoundEvents.BEACON_DEACTIVATE);
                p_155111_.isActive = false;
                p_155111_.setChanged();
            }
        }
    }

    private static boolean hasPortal(Level level, BlockPos blockPos){
        return level.getBlockState(blockPos.below().below()).is(Blocks.NETHER_PORTAL) && MainConfig.EnableNightBeacon.get();
    }

    public void setDayLight(boolean daylightTrue){
        this.daylightTrue = daylightTrue;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel serverLevel) {
            playSound(serverLevel, this.worldPosition, SoundEvents.BEACON_DEACTIVATE);
            if (MainConfig.EnableNightBeacon.get() && this.isActive && !this.beamSections.isEmpty()) {
                setClockTime(serverLevel, 23000, false);
            }
        }
        super.preRemoveSideEffects(pos, state);
    }

    private static void setClockTime(ServerLevel origin, long timeOfDay, boolean advanceMoon) {
        var clockManager = origin.getServer().clockManager();
        var clocks = new HashSet<Holder<WorldClock>>();
        for (ServerLevel level : origin.getServer().getAllLevels()) {
            level.dimensionType().defaultClock().ifPresent(clocks::add);
        }
        for (Holder<WorldClock> clock : clocks) {
            long previous = clockManager.getInstance(clock).totalTicks();
            long day = previous / 24000L;
            if (advanceMoon && day % 8 != 0) {
                ++day;
            }
            long target = MathHelper.setDayNumberAndTime(day, timeOfDay);
            if (target != previous) {
                clockManager.setTotalTicks(clock, target);
            }
        }
    }

    public static void playSound(Level p_155104_, BlockPos p_155105_, SoundEvent p_155106_) {
        p_155104_.playSound((Player)null, p_155105_, p_155106_, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public List<BeaconBeamSection> getBeamSections() {
        return !this.hasPortal ? ImmutableList.of() : this.beamSections;
    }

    protected void loadAdditional(ValueInput p_155113_) {
        super.loadAdditional(p_155113_);
        this.daylightTrue = p_155113_.getBooleanOr("daylightTrue", false);
        this.isNight = p_155113_.getBooleanOr("isNight", false);
        this.hasPortal = p_155113_.getBooleanOr("hasPortal", false);
        this.isActive = p_155113_.getBooleanOr("isActive", false);
    }

    protected void saveAdditional(ValueOutput p_187463_) {
        super.saveAdditional(p_187463_);
        p_187463_.putBoolean("daylightTrue", this.daylightTrue);
        p_187463_.putBoolean("isNight", this.isNight);
        p_187463_.putBoolean("hasPortal", this.hasPortal);
        p_187463_.putBoolean("isActive", this.isActive);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public void setLevel(Level p_155091_) {
        super.setLevel(p_155091_);
        this.lastCheckY = p_155091_.getMinY() - 1;
    }

    public static class BeaconBeamSection {
        private int height;

        public BeaconBeamSection() {
            this.height = 1;
        }

        protected void increaseHeight() {
            ++this.height;
        }

        public int getHeight() {
            return this.height;
        }
    }
}
