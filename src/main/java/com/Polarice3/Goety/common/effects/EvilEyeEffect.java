package com.Polarice3.Goety.common.effects;

import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.event.EventHooks;

public class EvilEyeEffect extends BrewMobEffect {

    public EvilEyeEffect(MobEffectCategory p_19451_, int p_19452_, boolean curable) {
        super(p_19451_, p_19452_, curable);
    }

    public boolean applyEffectTick(ServerLevel effectLevel, LivingEntity living, int amplify) {
        if (living.level() instanceof ServerLevel serverLevel){
            int i = 64 >> amplify;
            if (i == 0){
                i = 2;
            }
            if (serverLevel.getRandom().nextInt(i) == 0) {
                int j = serverLevel.getNearbyEntities(Mob.class, TargetingConditions.DEFAULT, living, living.getBoundingBox().inflate(16.0D, 8.0D, 16.0D)).size();
                if (j < 16){
                    WeightedList<MobSpawnSettings.SpawnerData> spawners = MobUtil.mobsAt(serverLevel, MobCategory.MONSTER, living.blockPosition());
                    if (!spawners.isEmpty()) {
                        MobSpawnSettings.SpawnerData spawner = spawners.getRandom(serverLevel.getRandom()).orElse(null);
                        if (spawner != null) {
                            if (SpawnPlacements.checkSpawnRules(spawner.type(), serverLevel, EntitySpawnReason.SPAWNER, living.blockPosition(), serverLevel.getRandom())) {
                                Entity entity = spawner.type().create(serverLevel, EntitySpawnReason.SPAWNER);
                                if (entity instanceof Mob mob) {
                                    BlockPos blockPos = BlockFinder.SummonRadius(living.blockPosition(), mob, serverLevel, 16);
                                    mob.setPos(blockPos.getX() + 0.5F, blockPos.getY(), blockPos.getZ() + 0.5F);
                                    EventHooks.finalizeMobSpawn(mob, serverLevel, serverLevel.getCurrentDifficultyAt(blockPos), EntitySpawnReason.SPAWNER, (SpawnGroupData) null);
                                    if (serverLevel.addFreshEntity(mob)) {
                                        ServerParticleUtil.addParticlesAroundMiddleSelf(serverLevel, ParticleTypes.FLAME, mob);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int tick, int amplify) {
        return true;
    }
}
