package com.Polarice3.Goety.utils;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

public class LootingExplosion extends GoetyExplosion {
    public final Mode lootMode;

    public LootingExplosion(ServerLevel level, @Nullable Entity source, Vec3 center, float radius, boolean fire,
                            BlockInteraction interaction, Mode lootMode) {
        super(level, source, center, radius, fire, interaction, lootMode == Mode.LOOT
                ? ModDamageSource.lootExplosion(source, Explosion.getIndirectSourceEntity(source), level)
                : null);
        this.lootMode = lootMode;
    }

    @Override
    protected boolean canAffect(Entity entity) {
        var owner = this.getIndirectSourceEntity();
        return (this.lootMode != Mode.LOOT || !(entity instanceof ItemEntity))
                && (owner == null || !MobUtil.areAllies(owner, entity));
    }

    @Override
    protected Vec3 entityOrigin(Entity entity) {
        return entity instanceof PrimedTnt ? entity.position() : super.entityOrigin(entity);
    }

    @Override
    protected void affectEntities(List<Entity> entities, List<BlockPos> blocks, double diameter) {
        if (!ExplosionUtil.enterExplosion()) {
            return;
        }
        try {
            super.affectEntities(entities, blocks, diameter);
        } finally {
            ExplosionUtil.exitExplosion();
        }
    }

    @Override
    protected void affectBlocks(List<BlockPos> blocks) {
        if (this.getBlockInteraction() == BlockInteraction.KEEP) {
            return;
        }
        var drops = new ObjectArrayList<Pair<ItemStack, BlockPos>>();
        var level = this.level();
        Util.shuffle(blocks, level.getRandom());
        for (BlockPos pos : blocks) {
            var state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            if (state.canDropFromExplosion(level, pos, this)) {
                var params = new LootParams.Builder(level)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                        .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                        .withOptionalParameter(LootContextParams.BLOCK_ENTITY, state.hasBlockEntity() ? level.getBlockEntity(pos) : null)
                        .withOptionalParameter(LootContextParams.THIS_ENTITY, this.getDirectSourceEntity());
                if (this.getBlockInteraction() == BlockInteraction.DESTROY || this.getBlockInteraction() == BlockInteraction.DESTROY_WITH_DECAY) {
                    params.withParameter(LootContextParams.EXPLOSION_RADIUS, this.radius());
                }
                state.getDrops(params).forEach(drop -> addBlockDrops(drops, drop, pos.immutable()));
            }
            state.onBlockExploded(level, pos, this);
        }
        for (Pair<ItemStack, BlockPos> drop : drops) {
            Block.popResource(level, drop.getSecond(), drop.getFirst());
        }
    }

    public static void playEffects(Level level, double x, double y, double z, float radius, boolean breaksBlocks) {
        var random = level.getRandom();
        level.playLocalSound(x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
                4.0F, (1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F) * 0.7F, false);
        level.addParticle(radius >= 2.0F && breaksBlocks ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION,
                x, y, z, 1.0, 0.0, 0.0);
    }

    private static void addBlockDrops(ObjectArrayList<Pair<ItemStack, BlockPos>> pDropPositionArray, ItemStack pStack, BlockPos pPos) {
        int i = pDropPositionArray.size();

        for(int j = 0; j < i; ++j) {
            Pair<ItemStack, BlockPos> pair = pDropPositionArray.get(j);
            ItemStack itemstack = pair.getFirst();
            if (ItemEntity.areMergable(itemstack, pStack)) {
                ItemStack itemstack1 = ItemEntity.merge(itemstack, pStack, 16);
                pDropPositionArray.set(j, Pair.of(itemstack1, pair.getSecond()));
                if (pStack.isEmpty()) {
                    return;
                }
            }
        }

        pDropPositionArray.add(Pair.of(pStack, pPos));
    }

    public enum Mode {
        REGULAR,
        LOOT
    }
}
