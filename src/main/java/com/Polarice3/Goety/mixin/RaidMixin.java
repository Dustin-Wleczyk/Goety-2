package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.EntitySpawnReason;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.BlockFinder;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import com.Polarice3.Goety.init.RaidAdditions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Raid.class)
public abstract class RaidMixin {
    @Shadow @Final private int numGroups;

    @Shadow public abstract int getGroupsSpawned();

    @Shadow private boolean shouldSpawnBonusGroup() { throw new AssertionError(); }

    @Shadow public abstract Raider getLeader(int wave);

    @Shadow public abstract void setLeader(int wave, Raider raider);

    @Shadow public abstract void joinRaid(ServerLevel level, int wave, Raider raider, BlockPos pos, boolean exists);

    @Shadow public abstract int getRaidOmenLevel();

    @Shadow public abstract void stop();

    @Shadow private BlockPos center;

    @Shadow public abstract boolean isStopped();

    @Shadow public abstract boolean isVictory();

    @Redirect(method = "spawnGroup", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityType;create(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/EntitySpawnReason;)Lnet/minecraft/world/entity/Entity;",
            ordinal = 0))
    private Entity goety$createWaveRaider(EntityType<?> type, Level level, EntitySpawnReason reason) {
        Entity raider = type.create(level, reason);
        if (raider != null && level instanceof ServerLevel serverLevel && MobsConfig.ArmoredRavagerRaid.get()
                && level.getRandom().nextFloat() < 0.25F + serverLevel.getCurrentDifficultyAt(raider.blockPosition()).getSpecialMultiplier()
                && type == EntityTypes.RAVAGER) {
            Entity armored = ModEntityType.ARMORED_RAVAGER.get().create(level, reason);
            if (armored != null) {
                return armored;
            }
        }
        return raider;
    }

    @Inject(method = "spawnGroup", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/world/entity/raid/Raid;waveSpawnPos:Ljava/util/Optional;"))
    private void goety$spawnConfiguredRaiders(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        int wave = this.getGroupsSpawned() + 1;
        int countIndex = this.shouldSpawnBonusGroup() ? this.numGroups : wave;
        for (RaidAdditions.WaveMember member : RaidAdditions.configuredRaiders()) {
            for (int i = 0; i < member.counts().get(countIndex); i++) {
                Raider raider = member.type().create(level, EntitySpawnReason.EVENT);
                if (raider == null) {
                    break;
                }
                if (this.getLeader(wave) == null && raider.canBeLeader()) {
                    raider.setPatrolLeader(true);
                    this.setLeader(wave, raider);
                }
                this.joinRaid(level, wave, raider, pos, false);
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(ServerLevel level, CallbackInfo ci) {
        if (MainConfig.ShriekObeliskRaid.get()) {
            if (level.getGameTime() % 20 == 0) {
                if (!this.isStopped() && !this.isVictory()) {
                    int cost = MainConfig.ShriekObeliskCost.get() * this.getRaidOmenLevel();
                    if (BlockFinder.findIllagerWard(level, this.center, cost)) {
                        this.stop();
                    }
                }
            }
        }
    }
}
