package com.Polarice3.Goety.common.entities.ally;

import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.utils.ModLootTables;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class CryptSlimeServant extends SlimeServant{
    public CryptSlimeServant(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.2F);
    }

    protected ParticleOptions getParticleType() {
        return new ItemParticleOption(ParticleTypes.ITEM, Items.BONE);
    }

    @Override
    public Optional<ResourceKey<LootTable>> goety$getDefaultLootTable() {
        return EntityTypes.SLIME.getDefaultLootTable();
    }

    protected void dropCustomDeathLoot(ServerLevel lootLevel, DamageSource p_33574_, boolean p_33576_) {
        super.dropCustomDeathLoot(lootLevel, p_33574_, p_33576_);
        if (this.level().getServer() != null) {
            LootTable loottable = ModLootTables.get(this.level().getServer(), ModLootTables.CRYPT_SLIME);
            LootParams.Builder lootparams$builder = (new LootParams.Builder((ServerLevel) this.level())).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ORIGIN, this.position()).withParameter(LootContextParams.DAMAGE_SOURCE, p_33574_).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, p_33574_.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, p_33574_.getDirectEntity());
            if (this.getLastHurtByPlayerMemoryTime() > 0 && this.getLastHurtByPlayer() instanceof net.minecraft.server.level.ServerPlayer player) {
                lootparams$builder = lootparams$builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
            }

            LootParams lootparams = lootparams$builder.create(LootContextParamSets.ENTITY);
            loottable.getRandomItems(lootparams, this.getLootTableSeed(), stack -> this.spawnAtLocation(lootLevel, stack));
        }
    }


    public boolean causeFallDamage(float p_149717_, float p_149718_, DamageSource p_149719_) {
        return false;
    }

    protected boolean isDealsDamage() {
        return this.isEffectiveAi();
    }

    protected void postAttackEffect(LivingEntity livingEntity) {
        super.postAttackEffect(livingEntity);
        livingEntity.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, 60, this.getSize()));
    }
}
