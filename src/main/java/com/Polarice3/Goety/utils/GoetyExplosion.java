package com.Polarice3.Goety.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

abstract class GoetyExplosion extends ServerExplosion {
    private final ExplosionDamageCalculator calculator;
    private final boolean fire;

    protected GoetyExplosion(ServerLevel level, @Nullable Entity source, Vec3 center, float radius,
                             boolean fire, BlockInteraction interaction, @Nullable DamageSource damageSource) {
        super(level, source, damageSource, null, center, radius, fire, interaction);
        this.calculator = source == null ? new ExplosionDamageCalculator() : new EntityBasedExplosionDamageCalculator(source);
        this.fire = fire;
    }

    @Override
    public int explode() {
        List<BlockPos> blocks = this.affectedBlocks();
        Vec3 center = this.center();
        double diameter = this.radius() * 2.0;
        double bound = diameter + 1.0;
        var bounds = new AABB(Mth.floor(center.x - bound), Mth.floor(center.y - bound), Mth.floor(center.z - bound),
                Mth.floor(center.x + bound), Mth.floor(center.y + bound), Mth.floor(center.z + bound));
        var entities = this.level().getEntities(this.getDirectSourceEntity(), bounds);
        EventHooks.onExplosionDetonate(this.level(), this, entities, blocks);

        this.affectEntities(entities, blocks, diameter);
        this.affectBlocks(blocks);
        if (this.fire) {
            for (BlockPos pos : blocks) {
                if (this.level().getRandom().nextInt(3) == 0 && this.level().getBlockState(pos).isAir()
                        && this.level().getBlockState(pos.below()).isSolidRender()) {
                    this.level().setBlockAndUpdate(pos, BaseFireBlock.getState(this.level(), pos));
                }
            }
        }
        return blocks.size();
    }

    protected void affectEntities(List<Entity> entities, List<BlockPos> blocks, double diameter) {
        if (diameter <= 0) {
            return;
        }
        for (Entity entity : entities) {
            if (entity.ignoreExplosion(this) || !this.canAffect(entity)) {
                continue;
            }
            double distance = Math.sqrt(entity.distanceToSqr(this.center())) / diameter;
            if (distance > 1.0) {
                continue;
            }
            Vec3 offset = this.entityOrigin(entity).subtract(this.center());
            if (offset.lengthSqr() == 0.0) {
                continue;
            }
            double impact = (1.0 - distance) * getSeenPercent(this.center(), entity);
            float damage = (int) ((impact * impact + impact) * 0.5 * 7.0 * diameter + 1.0);
            entity.hurtServer(this.level(), this.getDamageSource(), damage);
            double resistance = entity instanceof LivingEntity living ? living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE) : 0.0;
            Vec3 knockback = offset.normalize().scale(impact * (1.0 - resistance));
            knockback = EventHooks.getExplosionKnockback(this.level(), this, entity, knockback, blocks);
            entity.setDeltaMovement(entity.getDeltaMovement().add(knockback));
            if (entity instanceof Player player && !player.isSpectator() && (!player.isCreative() || !player.getAbilities().flying)) {
                this.getHitPlayers().put(player, knockback);
            }
        }
    }

    protected abstract boolean canAffect(Entity entity);

    protected Vec3 entityOrigin(Entity entity) {
        return entity.getEyePosition();
    }

    protected void affectBlocks(List<BlockPos> blocks) {
    }

    private List<BlockPos> affectedBlocks() {
        var blocks = new HashSet<BlockPos>();
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    if (x != 0 && x != 15 && y != 0 && y != 15 && z != 0 && z != 15) {
                        continue;
                    }
                    Vec3 step = new Vec3(x / 15.0F * 2.0F - 1.0F, y / 15.0F * 2.0F - 1.0F, z / 15.0F * 2.0F - 1.0F)
                            .normalize().scale(0.3F);
                    var ray = this.center();
                    double rayX = ray.x;
                    double rayY = ray.y;
                    double rayZ = ray.z;
                    float power = this.radius() * (0.7F + this.level().getRandom().nextFloat() * 0.6F);
                    while (power > 0.0F) {
                        BlockPos pos = BlockPos.containing(rayX, rayY, rayZ);
                        if (!this.level().isInWorldBounds(pos)) {
                            break;
                        }
                        var state = this.level().getBlockState(pos);
                        var fluid = this.level().getFluidState(pos);
                        var resistance = this.calculator.getBlockExplosionResistance(this, this.level(), pos, state, fluid);
                        if (resistance.isPresent()) {
                            power -= (resistance.get() + 0.3F) * 0.3F;
                        }
                        if (power > 0.0F && this.calculator.shouldBlockExplode(this, this.level(), pos, state, power)) {
                            blocks.add(pos);
                        }
                        rayX += step.x;
                        rayY += step.y;
                        rayZ += step.z;
                        power -= 0.22500001F;
                    }
                }
            }
        }
        return new ArrayList<>(blocks);
    }
}
