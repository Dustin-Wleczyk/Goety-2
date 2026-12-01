package com.Polarice3.Goety.common.events;

import com.Polarice3.Goety.common.entities.ai.HuntDownPlayerGoal;
import com.Polarice3.Goety.common.entities.hostile.illagers.HuntingIllagerEntity;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.curios.OminousCharmItem;
import com.Polarice3.Goety.common.listeners.IllagerAssaultListener;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;


public class IllagerSpawner {
    private int nextTick;

    public int tick(ServerLevel pLevel) {
        if (!MobsConfig.IllagerAssault.get()) {
            return 0;
        } else {
            RandomSource random = pLevel.getRandom();
            --this.nextTick;
            if (this.nextTick > 0) {
                return 0;
            } else {
                this.nextTick += MobsConfig.IllagerAssaultSpawnFreq.get();
                if (random.nextInt(MobsConfig.IllagerAssaultSpawnChance.get()) != 0) {
                    return 0;
                } else {
                    int j = pLevel.players().size();
                    if (j < 1) {
                        return 0;
                    } else {
                        ServerPlayer pPlayer = pLevel.players().get(random.nextInt(j));
                        int soulEnergy = Mth.clamp(SEHelper.getSoulAmountInt(pPlayer), 0, MobsConfig.IllagerAssaultSELimit.get());
                        if (pPlayer.isSpectator() || pPlayer.isCreative()) {
                            return 0;
                        } else if (SEHelper.getRestPeriod(pPlayer) > 0){
                            return 0;
                        } else if (pLevel.isCloseToVillage(pPlayer.blockPosition(), 2)) {
                            return 0;
                        } else if (soulEnergy >= MobsConfig.IllagerAssaultSEThreshold.get()) {
                            int k = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                            int l = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                            BlockPos.MutableBlockPos blockpos$mutable = pPlayer.blockPosition().mutable().move(k, 0, l);
                            if (!pLevel.isLoaded(blockpos$mutable)) {
                                return 0;
                            } else if (!pLevel.environmentAttributes().getValue(EnvironmentAttributes.CAN_START_RAID, blockpos$mutable)){
                                return 0;
                            } else {
                                Holder<Biome> holder = pLevel.getBiome(blockpos$mutable);
                                if (!pLevel.environmentAttributes().getValue(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, blockpos$mutable) || holder.is(ModTags.Biomes.ILLAGER_ASSAULT_BLACKLIST)) {
                                    return 0;
                                } else if (pPlayer.blockPosition().getY() < pLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockpos$mutable).getY() - 32 && !pLevel.canSeeSky(pPlayer.blockPosition())){
                                    return 0;
                                } else if (BlockFinder.findIllagerWard(pLevel, pPlayer, soulEnergy)){
                                    return 0;
                                } else if (!pLevel.getEntitiesOfClass(LivingEntity.class,
                                        pPlayer.getBoundingBox().inflate(64.0D),
                                        entity -> entity.getType().builtInRegistryHolder().is(Tags.EntityTypes.BOSSES)
                                                || entity.getType().builtInRegistryHolder().is(ModTags.EntityTypes.MINI_BOSSES)).isEmpty()) {
                                    return 0;
                                } else if (!IllagerAssaultListener.ILLAGER_LIST.isEmpty()) {
                                    int i1 = 0;
                                    for (IllagerDataType data : IllagerAssaultListener.ILLAGER_LIST.values()){
                                        if (data != null){
                                            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(data.raider);
                                            if (entityType != null && entityType != EntityTypes.PIG) {
                                                if (soulEnergy >= MobsConfig.IllagerAssaultSEThreshold.get() * data.thresholdTimes && pLevel.getRandom().nextFloat() <= data.chance) {
                                                    ++i1;
                                                    int cost = (int) (soulEnergy / data.thresholdTimes);
                                                    int total = Mth.clamp(cost / MobsConfig.IllagerAssaultSEThreshold.get(), 1, data.maxExtraAmount) + 1;
                                                    int randomTotal = pLevel.getRandom().nextInt(total) + data.initExtraAmount;
                                                    for (int k1 = 0; k1 < randomTotal; ++k1) {
                                                        blockpos$mutable.setY(pLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockpos$mutable).getY());
                                                        if (k1 == 0) {
                                                            if (!this.spawnRaider(data, entityType, pLevel, blockpos$mutable, random, soulEnergy, pPlayer)) {
                                                                break;
                                                            }
                                                        } else {
                                                            this.spawnRaider(data, entityType, pLevel, blockpos$mutable, random, soulEnergy, pPlayer);
                                                        }

                                                        blockpos$mutable.setX(blockpos$mutable.getX() + random.nextInt(5) - random.nextInt(5));
                                                        blockpos$mutable.setZ(blockpos$mutable.getZ() + random.nextInt(5) - random.nextInt(5));
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (soulEnergy >= MobsConfig.IllagerAssaultSELimit.get() && MobsConfig.SoulEnergyBadOmen.get()) {
                                        ItemStack itemStack = CuriosFinder.findCurioInAll(pPlayer, ModItems.OMINOUS_CHARM.get());
                                        if (itemStack.is(ModItems.OMINOUS_CHARM.get())) {
                                            OminousCharmItem.increaseOmenLevel(itemStack, 1);
                                        } else if (!pPlayer.hasEffect(MobEffects.BAD_OMEN)) {
                                            pPlayer.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, 0, false, false));
                                        }
                                    }
                                    if (CuriosFinder.hasCurio(pPlayer, ModItems.ALARMING_CHARM.get())){
                                        ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.RAID_HORN.value(), 64.0F, 1.0F));
                                    }
                                    return i1;
                                } else {
                                    return 0;
                                }
                            }
                        } else {
                            return 0;
                        }
                    }
                }
            }
        }
    }

    public boolean spawnRaider(IllagerDataType dataType, EntityType<?> entityType, ServerLevel worldIn, BlockPos pos, RandomSource random, int soulAmount, ServerPlayer player){
        BlockState blockstate = worldIn.getBlockState(pos);
        if (entityType == null){
            return false;
        } else {
            Entity entity = entityType.create(worldIn, EntitySpawnReason.PATROL);
            if (!(entity instanceof PathfinderMob illager)){
                return false;
            } else if (!NaturalSpawner.isValidEmptySpawnBlock(worldIn, pos, blockstate, blockstate.getFluidState(), entityType)) {
                return false;
            } else if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(EntityTypes.RAVAGER, worldIn, EntitySpawnReason.PATROL, pos, random)) {
                return false;
            } else {
                illager.setPos(pos.getX(), pos.getY(), pos.getZ());
                EventHooks.finalizeMobSpawn(illager, worldIn, worldIn.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                illager.goalSelector.addGoal(0, new HuntDownPlayerGoal<>(illager));
                if (illager instanceof HuntingIllagerEntity huntingIllager){
                    float rawPercent = (float) SEHelper.getSoulAmountInt(player) / MainConfig.MaxArcaSouls.get();
                    int sePercent = (int) (rawPercent * 100);
                    huntingIllager.upgradeAssault(sePercent);
                    if (random.nextInt(4) == 0) {
                        huntingIllager.setRider(true);
                    }
                }
                if (EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) {
                    illager.setTarget(player);
                }
                this.upgradeIllagers(illager, soulAmount);
                if (dataType.riding != null){
                    if (worldIn.getRandom().nextFloat() <= dataType.rideChance){
                        EntityType<?> entityType1 = BuiltInRegistries.ENTITY_TYPE.getValue(dataType.riding);
                        if (entityType1 != null){
                            Entity entity1 = entityType1.create(worldIn, EntitySpawnReason.PATROL);
                            if (entity1 instanceof PathfinderMob mount) {
                                mount.setPos(pos.getX(), pos.getY(), pos.getZ());
                                EventHooks.finalizeMobSpawn(mount, worldIn, worldIn.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
                                illager.startRiding(mount);
                                if (CuriosFinder.hasCurio(player, ModItems.ALARMING_CHARM.get())){
                                    mount.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
                                }
                                worldIn.addFreshEntityWithPassengers(mount);
                            }
                        }
                    }
                }
                if (CuriosFinder.hasCurio(player, ModItems.ALARMING_CHARM.get())){
                    illager.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
                }
                worldIn.addFreshEntityWithPassengers(illager);
                return true;
            }
        }
    }

    public void upgradeIllagers(LivingEntity raider, int soulAmount) {
        if (soulAmount < MobsConfig.IllagerAssaultSEThreshold.get() * 5) {
            return;
        }
        Level level = raider.level();
        ItemStack weapon = raider.getMainHandItem().copy();
        boolean hard = level.getDifficulty() == Difficulty.HARD;
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        if (weapon.getItem() instanceof CrossbowItem) {
            enchantments.set(registry.getOrThrow(Enchantments.QUICK_CHARGE), hard ? 2 : 1);
            enchantments.set(registry.getOrThrow(Enchantments.MULTISHOT), 1);
        } else if (weapon.is(ItemTags.AXES)) {
            enchantments.set(registry.getOrThrow(Enchantments.SHARPNESS), hard ? 2 : 1);
        } else if (weapon.is(ItemTags.SWORDS)) {
            double damage = weapon.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                    .compute(Attributes.ATTACK_DAMAGE, 0.0D, EquipmentSlot.MAINHAND);
            if (level.getRandom().nextFloat() <= 0.25F && (!weapon.is(Items.DIAMOND_SWORD) || damage < 7.0D)) {
                weapon = new ItemStack(Items.DIAMOND_SWORD);
            }
            enchantments.set(registry.getOrThrow(Enchantments.SHARPNESS), hard ? 4 : 2);
            enchantments.set(registry.getOrThrow(Enchantments.FIRE_ASPECT), 2);
        } else {
            return;
        }
        EnchantmentHelper.setEnchantments(weapon, enchantments.toImmutable());
        raider.setItemSlot(EquipmentSlot.MAINHAND, weapon);
    }

    public void forceSpawn(ServerLevel pLevel, ServerPlayer pPlayer, CommandSourceStack pSource){
        RandomSource random = pLevel.getRandom();
        int soulEnergy = SEHelper.getSoulAmountInt(pPlayer);
        if (soulEnergy > MobsConfig.IllagerAssaultSEThreshold.get()) {
            int k = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
            int l = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
            BlockPos.MutableBlockPos blockpos$mutable = pPlayer.blockPosition().mutable().move(k, 0, l);
            if (pLevel.isLoaded(blockpos$mutable)) {
                if (pPlayer.blockPosition().getY() < pLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockpos$mutable).getY() - 32 && !pLevel.canSeeSky(pPlayer.blockPosition())){
                    ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F));
                    pSource.sendFailure(Component.translatable("commands.goety.illager.spawn.failure_location", pPlayer.getDisplayName()));
                } else if (BlockFinder.findIllagerWard(pLevel, pPlayer, soulEnergy)){
                    ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F));
                    pSource.sendFailure(Component.translatable("commands.goety.illager.spawn.failure_location", pPlayer.getDisplayName()));
                } else if (!IllagerAssaultListener.ILLAGER_LIST.isEmpty()){
                    for (IllagerDataType data : IllagerAssaultListener.ILLAGER_LIST.values()){
                        if (data != null){
                            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(data.raider);
                            if (entityType != null && entityType != EntityTypes.PIG) {
                                if (soulEnergy >= MobsConfig.IllagerAssaultSEThreshold.get() * data.thresholdTimes && pLevel.getRandom().nextFloat() <= data.chance) {
                                    int cost = (int) (soulEnergy / data.thresholdTimes);
                                    int total = Mth.clamp(cost / MobsConfig.IllagerAssaultSEThreshold.get(), 1, data.maxExtraAmount) + 1;
                                    int randomTotal = pLevel.getRandom().nextInt(total) + data.initExtraAmount;
                                    for (int k1 = 0; k1 < randomTotal; ++k1) {
                                        blockpos$mutable.setY(pLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockpos$mutable).getY());
                                        if (k1 == 0) {
                                            if (!this.spawnRaider(data, entityType, pLevel, blockpos$mutable, random, soulEnergy, pPlayer)) {
                                                break;
                                            }
                                        } else {
                                            this.spawnRaider(data, entityType, pLevel, blockpos$mutable, random, soulEnergy, pPlayer);
                                        }

                                        blockpos$mutable.setX(blockpos$mutable.getX() + random.nextInt(5) - random.nextInt(5));
                                        blockpos$mutable.setZ(blockpos$mutable.getZ() + random.nextInt(5) - random.nextInt(5));
                                    }
                                }
                            }
                        }
                    }
                    if (CuriosFinder.hasCurio(pPlayer, ModItems.ALARMING_CHARM.get())){
                        ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.RAID_HORN.value(), 64.0F, 1.0F));
                    }
                    this.nextTick += MobsConfig.IllagerAssaultSpawnFreq.get();
                    pSource.sendSuccess(() -> Component.translatable("commands.goety.illager.spawn.success", pPlayer.getDisplayName()), false);
                } else {
                    ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F));
                    pSource.sendFailure(Component.translatable("commands.goety.illager.spawn.empty"));
                }
            } else {
                ModNetwork.sendToClient(pPlayer, new SPlayPlayerSoundPacket(SoundEvents.FIRE_EXTINGUISH, 1.0F, 1.0F));
                pSource.sendFailure(Component.translatable("commands.goety.illager.spawn.failure_location", pPlayer.getDisplayName()));
            }
        }
    }

    public static class IllagerDataType{
        public Identifier raider;
        public float thresholdTimes;
        public int maxExtraAmount;
        public int initExtraAmount;
        public float chance;
        public Identifier riding;
        public float rideChance;

        public IllagerDataType(Identifier raider, float thresholdTimes, int maxExtraAmount, int initExtraAmount, float chance, Identifier riding, float rideChance) {
            this.raider = raider;
            this.thresholdTimes = thresholdTimes;
            this.maxExtraAmount = maxExtraAmount;
            this.initExtraAmount = initExtraAmount;
            this.chance = chance;
            this.riding = riding;
            this.rideChance = rideChance;
        }
    }

}
