package com.Polarice3.Goety.common.events;

import net.neoforged.neoforge.event.enchanting.EnchantedEntityLootEvent;
import com.Polarice3.Goety.utils.WorldRules;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.blocks.IEnchanteableBlock;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.api.items.ISoulRepair;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.client.particles.ShockwaveParticleOption;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.common.items.armor.ModArmorMaterials;
import com.Polarice3.Goety.common.items.brew.BrewItem;
import com.Polarice3.Goety.common.items.curios.WitchHatItem;
import com.Polarice3.Goety.common.items.equipment.*;
import com.Polarice3.Goety.common.items.magic.DarkStaff;
import com.Polarice3.Goety.common.items.revive.ReviveServantItem;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class ItemEvents {

    public static AttributeModifier TWO_HAND_SCYTHE_SPEED_MOD = new AttributeModifier(Identifier.withDefaultNamespace("0c091f42-8c6d-4fde-96e9-148115731cbf"), 0.25F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static AttributeModifier GLOVE_SCYTHE_SPEED_MOD = new AttributeModifier(Identifier.withDefaultNamespace("d4818bbc-54ed-4ecf-95a3-a15fbf71b31d"), 0.5F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static AttributeModifier TWO_HAND_HAMMER_SPEED_MOD = new AttributeModifier(Identifier.withDefaultNamespace("3f0d53a8-f075-4d27-a0b7-a4d923542d4f"), 0.25F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static AttributeModifier GLOVE_HAMMER_SPEED_MOD = new AttributeModifier(Identifier.withDefaultNamespace("39c01496-8161-4fde-ac2c-0bea379ceb37"), 0.5F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    public static AttributeModifier STAFF_ATTACK_BOOST_MOD = new AttributeModifier(Identifier.withDefaultNamespace("6dc7952d-11a6-4bf4-954b-b527b35787c6"), 0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @SubscribeEvent
    public static void playerTickPre(PlayerTickEvent.Pre event) {
        playerTick(event.getEntity(), false);
    }

    @SubscribeEvent
    public static void playerTickPost(PlayerTickEvent.Post event) {
        playerTick(event.getEntity(), true);
    }

    private static void playerTick(Player player, boolean post) {
        if (post) {
            if (ItemHelper.findHelmet(player, ModItems.DARK_HELMET.get())){
                if (ItemConfig.DarkHelmetDarkness.get()) {
                    if (player.getEffect(MobEffects.DARKNESS) != null) {
                        player.removeEffect(MobEffects.DARKNESS);
                    }
                }
                if (ItemConfig.DarkHelmetBlindness.get()) {
                    if (player.getEffect(MobEffects.BLINDNESS) != null) {
                        player.removeEffect(MobEffects.BLINDNESS);
                    }
                }
            }

            Inventory inventory = player.getInventory();

            for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
                ItemStack stack = inventory.getItem(slot);
                Item item = stack.getItem();
                if (!stack.isEmpty() && (!(item instanceof IPersist persist) || !persist.isBroken(stack))) {
                    if (item instanceof ISoulRepair soulRepair) {
                        soulRepair.repairTick(stack, player, inventory.getSelectedSlot() == slot);
                    } else if (ModTiers.isDark(stack)) {
                        ItemHelper.repairTick(stack, player, inventory.getSelectedSlot() == slot);
                    }
                }
            }

            if (ItemHelper.armorSet(player, ModArmorMaterials.DARK)){
                if (player.getFoodData().needsFood()){
                    if (player.tickCount % 40 == 0){
                        player.heal(1.0F);
                    }
                }
            }
        }

        AttributeInstance attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        boolean scythe = player.getMainHandItem().getItem() instanceof DarkScytheItem;

        boolean flag0 = scythe && player.getOffhandItem().isEmpty();
        if (attackSpeed != null){
            if (flag0){
                if (!attackSpeed.hasModifier(TWO_HAND_SCYTHE_SPEED_MOD.id())){
                    attackSpeed.addPermanentModifier(TWO_HAND_SCYTHE_SPEED_MOD);
                }
            } else {
                if (attackSpeed.hasModifier(TWO_HAND_SCYTHE_SPEED_MOD.id())){
                    attackSpeed.removeModifier(TWO_HAND_SCYTHE_SPEED_MOD);
                }
            }
        }

        boolean flag = CuriosFinder.hasCurio(player, ModItems.GRAVE_GLOVE.get()) && (scythe || player.getMainHandItem().is(ModTags.Items.GRAVE_GLOVE_BOOST));
        if (attackSpeed != null){
            if (flag){
                if (!attackSpeed.hasModifier(GLOVE_SCYTHE_SPEED_MOD.id())){
                    attackSpeed.addPermanentModifier(GLOVE_SCYTHE_SPEED_MOD);
                }
            } else {
                if (attackSpeed.hasModifier(GLOVE_SCYTHE_SPEED_MOD.id())){
                    attackSpeed.removeModifier(GLOVE_SCYTHE_SPEED_MOD);
                }
            }
        }

        boolean hammer = player.getMainHandItem().getItem() instanceof HammerItem;

        boolean flag1 = hammer && player.getOffhandItem().isEmpty();
        if (attackSpeed != null){
            if (flag1){
                if (!attackSpeed.hasModifier(TWO_HAND_HAMMER_SPEED_MOD.id())){
                    attackSpeed.addPermanentModifier(TWO_HAND_HAMMER_SPEED_MOD);
                }
            } else {
                if (attackSpeed.hasModifier(TWO_HAND_HAMMER_SPEED_MOD.id())){
                    attackSpeed.removeModifier(TWO_HAND_HAMMER_SPEED_MOD);
                }
            }
        }

        boolean flag2 = CuriosFinder.hasCurio(player, ModItems.THRASH_GLOVE.get()) && (hammer || player.getMainHandItem().is(ModTags.Items.THRASH_GLOVE_BOOST));
        if (attackSpeed != null){
            if (flag2){
                if (!attackSpeed.hasModifier(GLOVE_HAMMER_SPEED_MOD.id())){
                    attackSpeed.addPermanentModifier(GLOVE_HAMMER_SPEED_MOD);
                }
            } else {
                if (attackSpeed.hasModifier(GLOVE_HAMMER_SPEED_MOD.id())){
                    attackSpeed.removeModifier(GLOVE_HAMMER_SPEED_MOD);
                }
            }
        }

        boolean staff = player.getOffhandItem().getItem() instanceof DarkStaff && ItemConfig.StaffOffhandBuff.get();

        AttributeInstance attackDamage = player.getAttribute(Attributes.ATTACK_DAMAGE);

        if (attackDamage != null){
            if (staff){
                if (!attackDamage.hasModifier(STAFF_ATTACK_BOOST_MOD.id())){
                    attackDamage.addPermanentModifier(STAFF_ATTACK_BOOST_MOD);
                }
            } else {
                if (attackDamage.hasModifier(STAFF_ATTACK_BOOST_MOD.id())){
                    attackDamage.removeModifier(STAFF_ATTACK_BOOST_MOD);
                }
            }
        }
        if (MobUtil.starAmuletActive(player)){
            player.getAbilities().flying &= player.isCreative();
        }
    }

    public static AttributeModifier ARMOR_INCREASE_MOD = new AttributeModifier(Identifier.withDefaultNamespace("17cb060f-0465-412e-abe7-a9c397b2e548"), 4.0D, AttributeModifier.Operation.ADD_VALUE);
    public static AttributeModifier TOUGHNESS_INCREASE_MOD = new AttributeModifier(Identifier.withDefaultNamespace("c3c510ca-76eb-4eb5-9f69-6763b7e40be2"), 4.0D, AttributeModifier.Operation.ADD_VALUE);

    @SubscribeEvent
    public static void LivingEffects(EntityTickEvent.Pre event){
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }
        if (livingEntity != null && livingEntity.isAlive()){
            AttributeInstance armor = livingEntity.getAttribute(Attributes.ARMOR);
            AttributeInstance toughness = livingEntity.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (armor != null){
                if (ItemHelper.armorSet(livingEntity, ModArmorMaterials.CURSED_KNIGHT) || ItemHelper.armorSet(livingEntity, ModArmorMaterials.CURSED_PALADIN)){
                    if (!armor.hasModifier(ARMOR_INCREASE_MOD.id())){
                        armor.addPermanentModifier(ARMOR_INCREASE_MOD);
                    }
                } else {
                    if (armor.hasModifier(ARMOR_INCREASE_MOD.id())){
                        armor.removeModifier(ARMOR_INCREASE_MOD);
                    }
                }
            }
            if (toughness != null){
                if (ItemHelper.armorSet(livingEntity, ModArmorMaterials.CURSED_PALADIN)){
                    if (!toughness.hasModifier(TOUGHNESS_INCREASE_MOD.id())){
                        toughness.addPermanentModifier(TOUGHNESS_INCREASE_MOD);
                    }
                } else {
                    if (toughness.hasModifier(TOUGHNESS_INCREASE_MOD.id())){
                        toughness.removeModifier(TOUGHNESS_INCREASE_MOD);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void amplifyFrozenBladeDamage(LivingIncomingDamageEvent event) {
        if (event.getAmount() > 0.0F && ModDamageSource.physicalAttacks(event.getSource())
                && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().is(ModItems.FROZEN_BLADE.get())
                && event.getEntity().getType().builtInRegistryHolder().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            event.setAmount(event.getAmount() * 2.0F);
        }
    }

    @SubscribeEvent
    public static void applyWeaponHitEffects(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() > 0.0F && ModDamageSource.physicalAttacks(event.getSource())
                && event.getSource().getDirectEntity() instanceof LivingEntity attacker) {
            ItemStack stack = attacker.getMainHandItem();
            ItemHelper.setItemEffect(stack, victim);
            if (stack.is(ModItems.FANGED_DAGGER.get())) {
                Holder<MobEffect> poison = CuriosFinder.hasWildRobe(attacker) ? GoetyEffects.ACID_VENOM : MobEffects.POISON;
                if (attacker.hasEffect(GoetyEffects.VENOMOUS_HANDS)) {
                    EffectsUtil.increaseDuration(victim, poison, 600);
                } else {
                    victim.addEffect(new MobEffectInstance(poison, 200));
                }
            }
            if (stack.is(ModItems.HUNGRY_DAGGER.get())) {
                int soulEater = ModEnchantments.mainHandLevel(attacker, ModEnchantments.SOUL_EATER) + 1;
                attacker.heal(event.getNewDamage() * 0.05F * soulEater);
            }
            if (stack.getItem() instanceof DarkScytheItem) {
                victim.playSound(ModSounds.SCYTHE_HIT_MEATY.get());
            }
            if (stack.getItem() instanceof DeathScytheItem && ItemConfig.DeathScytheSappedDuration.get() > 0) {
                int seconds = MathHelper.secondsToTicks(ItemConfig.DeathScytheSappedDuration.get());
                if (!victim.hasEffect(GoetyEffects.SAPPED)) {
                    victim.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, seconds));
                    victim.playSound(SoundEvents.SHIELD_BREAK.value(), 2.0F, 1.0F);
                } else if (ItemConfig.DeathScytheSappedChance.get() > 0
                        && victim.level().getRandom().nextFloat() <= ItemConfig.DeathScytheSappedChance.get() / 100.0F) {
                    EffectsUtil.amplifyEffect(victim, GoetyEffects.SAPPED, seconds);
                    victim.playSound(SoundEvents.SHIELD_BREAK.value(), 2.0F, 1.0F);
                } else {
                    EffectsUtil.resetDuration(victim, GoetyEffects.SAPPED, seconds);
                }
            }
            if (stack.is(ModTags.Items.SOUL_TAKING) && attacker instanceof Player player
                    && (!(victim instanceof OwnableEntity owned) || owned.getOwner() != player)
                    && SEHelper.getSoulGiven(victim) > 0) {
                int soulEater = Mth.clamp(ModEnchantments.level(stack, ModEnchantments.SOUL_EATER) + 1, 1, 10);
                SEHelper.increaseSouls(player, ItemConfig.DarkScytheSouls.get() * soulEater);
            }
        }
        if (victim instanceof Player player && CuriosFinder.hasCurio(player, ModItems.SPITEFUL_BELT.get())
                && !event.getSource().is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) && !event.getSource().is(DamageTypes.THORNS)
                && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != player) {
            int thorns = ModEnchantments.level(CuriosFinder.findCurio(player, ModItems.SPITEFUL_BELT.get()), Enchantments.THORNS);
            int cost = ItemConfig.SpitefulBeltUseAmount.get() * (thorns + 1);
            if (SEHelper.getSoulsAmount(player, cost)) {
                attacker.hurtOrSimulate(attacker.damageSources().thorns(player), 2.0F + thorns);
                SEHelper.decreaseSouls(player, cost);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void applyBladeOfEnderEffect(LivingDamageEvent.Post event) {
        if (event.getHealthDamage() > 0.0F && ModDamageSource.physicalAttacks(event.getSource())
                && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().is(ModItems.BLADE_OF_ENDER.get())
                && !attacker.hasEffect(GoetyEffects.VOID_TOUCHED)) {
            event.getEntity().addEffect(new MobEffectInstance(GoetyEffects.VOID_TOUCHED, MathHelper.secondsToTicks(5), 0, false, true));
        }
    }

    @SubscribeEvent
    public static void OnLivingJump(LivingEvent.LivingJumpEvent event){
        if (event.getEntity() instanceof Player player) {
            if (CuriosFinder.hasCurio(player, ModItems.WAYFARERS_BELT.get())){
                float f = 0.625F;
                if (player.hasEffect(MobEffects.JUMP_BOOST)){
                    f += 0.1F * (float)(player.getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1);
                }
                Vec3 vector3d = player.getDeltaMovement();
                player.setDeltaMovement(vector3d.x, f, vector3d.z);
            }
        }

    }

    @SubscribeEvent
    public static void OnLivingFall(LivingFallEvent event){
        if (event.getEntity() instanceof Player player) {
            if (CuriosFinder.hasCurio(player, ModItems.WAYFARERS_BELT.get())){
                event.setDistance(event.getDistance() / 2);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBreakingBlock(BreakBlockEvent event){
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.level();
        BlockState blockState = event.getState();
        Block block = blockState.getBlock();
        ItemStack tool = player.getMainHandItem();
        if (tool.getItem() instanceof PhilosophersMaceItem){
            if (block.getDescriptionId().contains("nether_gold")){
                if (!player.level().isClientSide()) {
                    Block.dropResources(Blocks.GOLD_ORE.defaultBlockState(), player.level(), event.getPos(), null, player, player.getMainHandItem());
                    block.playerWillDestroy(player.level(), event.getPos(), blockState, player);
                    player.level().setBlockAndUpdate(event.getPos(), Blocks.AIR.defaultBlockState());
                    ItemHelper.hurtAndBreak(tool, 1, player);
                    event.setNotifyClient(true);
                    event.setCanceled(true);
                }
            }
        }
        if (tool.getItem() instanceof DarkScytheItem){
            if (block.getDescriptionId().contains("sculk") && blockState.is(BlockTags.MINEABLE_WITH_HOE)){
                if (!player.level().isClientSide()) {
                    ItemStack fakeItem = new ItemStack(Items.DIAMOND_HOE);
                    copyHarvestEnchantments(level, tool, fakeItem);
                    if (block instanceof IEnchanteableBlock){
                        BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
                        block.playerDestroy(level, player, event.getPos(), blockState, blockEntity, fakeItem);
                    } else {
                        Block.dropResources(event.getState(), player.level(), event.getPos(), null, player, fakeItem);
                    }
                    player.level().levelEvent(player, 2001, event.getPos(), Block.getId(blockState));
                    player.level().setBlockAndUpdate(event.getPos(), Blocks.AIR.defaultBlockState());
                    ItemHelper.hurtAndBreak(player.getMainHandItem(), 1, player);
                    event.setNotifyClient(true);
                    event.setCanceled(true);
                }
            }
        }
        if (tool.getItem() instanceof IceAxeItem){
            if (blockState.is(BlockTags.ICE)){
                if (!player.level().isClientSide()) {
                    ItemStack fakeItem = new ItemStack(Items.IRON_PICKAXE);
                    copyHarvestEnchantments(level, tool, fakeItem);
                    if (block instanceof IEnchanteableBlock){
                        BlockEntity blockEntity = event.getLevel().getBlockEntity(event.getPos());
                        block.playerDestroy(level, player, event.getPos(), event.getState(), blockEntity, fakeItem);
                    } else {
                        Block.dropResources(event.getState(), player.level(), event.getPos(), null, player, fakeItem);
                    }
                    block.playerWillDestroy(player.level(), event.getPos(), event.getState(), player);
                    player.level().setBlockAndUpdate(event.getPos(), Blocks.AIR.defaultBlockState());
                    ItemHelper.hurtAndBreak(player.getMainHandItem(), 1, player);
                    event.setNotifyClient(true);
                    event.setCanceled(true);
                }
            }
        }
        if (tool.getItem() instanceof SickleItem){
            if (!player.isCreative()) {
                if (ModEnchantments.level(tool, Enchantments.SILK_TOUCH) == 0) {
                    if (WorldRules.get(player.level(), GameRules.BLOCK_DROPS)) {
                        if (block instanceof TallGrassBlock || blockState.is(Blocks.TALL_GRASS) || blockState.is(Blocks.LARGE_FERN)) {
                            if (!player.level().isClientSide()) {
                                boolean damage = false;
                                if (player.level().getRandom().nextFloat() < 0.125F) {
                                    int i = ModEnchantments.level(tool, Enchantments.FORTUNE);
                                    int count = 1 + RandomUtil.nextInt(player.level().getRandom(), i);
                                    Block.popResource(player.level(), event.getPos(), new ItemStack(ModBlocks.HENBANE_SEEDS.get(), count));
                                    damage = true;
                                }
                                if (player.level().getRandom().nextFloat() < 0.1F) {
                                    int i = ModEnchantments.level(tool, Enchantments.FORTUNE);
                                    int count = 1 + RandomUtil.nextInt(player.level().getRandom(), i);
                                    Block.popResource(player.level(), event.getPos(), new ItemStack(ModBlocks.NIGHTSHADE_SEEDS.get(), count));
                                    damage = true;
                                }
                                if (damage) {
                                    ItemHelper.hurtAndBreak(player.getMainHandItem(), 1, player);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (tool.getItem() instanceof IWand) {
            if (player.isCreative()) {
                if (player.level().getBlockEntity(event.getPos()) instanceof RandomizableContainerBlockEntity blockEntity) {
                    if (blockEntity.getLootTable() != null && blockEntity.getLootTableSeed() != 0L) {
                        blockEntity.setLootTableSeed(0L);
                        blockEntity.setChanged();
                        player.level().sendBlockUpdated(event.getPos(), blockState, blockState, 3);
                        player.level().playSound(player, event.getPos(), ModSounds.CAST_SPELL.get(), player.getSoundSource(), 1.0F, player.getVoicePitch());
                        event.setNotifyClient(true);
                        event.setCanceled(true);
                    }
                }
            }
        }
    }

    private static void copyHarvestEnchantments(ServerLevel level, ItemStack source, ItemStack harvestTool) {
        Holder<Enchantment> silkTouch = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        EnchantmentHelper.setEnchantments(harvestTool, EnchantmentHelper.getEnchantmentsForCrafting(source));
        EnchantmentHelper.updateEnchantments(harvestTool, enchantments -> enchantments.set(silkTouch, 1));
    }

    @SubscribeEvent
    public static void PlayerInteractBlockEvents(PlayerInteractEvent.RightClickBlock event){
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockHitResult blockHitResult = event.getHitVec();
        BlockPos blockPos = blockHitResult.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        ItemStack itemStack = event.getItemStack();
        if (BrewPotionData.hasWaterBase(itemStack)){
            if (event.getFace() != Direction.DOWN && blockState.is(ModBlocks.END_SOIL.get())) {
                level.playSound(null, blockPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(itemStack, player, new ItemStack(Items.GLASS_BOTTLE)));
                player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
                if (!level.isClientSide()) {
                    ServerLevel serverlevel = (ServerLevel)level;

                    for(int i = 0; i < 5; ++i) {
                        serverlevel.sendParticles(ParticleTypes.SPLASH, (double)blockPos.getX() + level.getRandom().nextDouble(), (double)(blockPos.getY() + 1), (double)blockPos.getZ() + level.getRandom().nextDouble(), 1, 0.0D, 0.0D, 0.0D, 1.0D);
                    }
                }

                level.playSound(null, blockPos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, blockPos);
                level.setBlockAndUpdate(blockPos, ModBlocks.END_MUD.get().defaultBlockState());
                event.setCancellationResult((level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
            }
        } else if (itemStack.is(Items.GLASS_BOTTLE)) {
            if (event.getFace() != Direction.DOWN && blockState.is(ModBlocks.END_MUD.get())) {
                level.playSound(null, blockPos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(itemStack, player, new ItemStack(ModItems.END_MUD_BOTTLE.get())));
                player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
                if (!level.isClientSide()) {
                    ServerLevel serverlevel = (ServerLevel)level;

                    for(int i = 0; i < 5; ++i) {
                        serverlevel.sendParticles(ParticleTypes.SPLASH, (double)blockPos.getX() + level.getRandom().nextDouble(), (double)(blockPos.getY() + 1), (double)blockPos.getZ() + level.getRandom().nextDouble(), 1, 0.0D, 0.0D, 0.0D, 1.0D);
                    }
                }

                level.playSound(null, blockPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PLACE, blockPos);
                level.setBlockAndUpdate(blockPos, ModBlocks.END_SOIL.get().defaultBlockState());
                event.setCancellationResult((level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
            }
        } else if (itemStack.is(ItemTags.PICKAXES)) {
            if (blockState.is(ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get())) {
                if (blockHitResult.getDirection() != Direction.DOWN) {
                    if (level.isEmptyBlock(blockPos.above())) {
                        BlockState blockstate2 = ModBlocks.COBBLED_OMINOUS_STONE_PATH_BLOCK.get().defaultBlockState();
                        level.playSound(player, blockPos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        if (!level.isClientSide()) {
                            level.setBlock(blockPos, blockstate2, 11);
                            level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, blockstate2));
                            if (player != null) {
                                ItemHelper.hurtAndBreak(itemStack, 1, player);
                                player.swing(event.getHand(), SwingAnimation.DEFAULT, false);
                            }
                        }
                        event.setCancellationResult((level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
                    }
                }
            }
        } else if (itemStack.is(ItemTags.AXES)) {
            if (blockState.is(ModBlocks.CHORUS_PLANKS.get())) {
                if (blockHitResult.getDirection() != Direction.DOWN) {
                    if (level.isEmptyBlock(blockPos.above())) {
                        BlockState blockstate2 = ModBlocks.CHORUS_PLANKS_PATH.get().defaultBlockState();
                        level.playSound(player, blockPos, SoundEvents.AXE_SCRAPE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                        if (!level.isClientSide()) {
                            level.setBlock(blockPos, blockstate2, 11);
                            level.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(player, blockstate2));
                            if (player != null) {
                                ItemHelper.hurtAndBreak(itemStack, 1, player);
                                player.swing(event.getHand(), SwingAnimation.DEFAULT, false);
                            }
                        }
                        event.setCancellationResult((level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void UseItemEvent(LivingEntityUseItemEvent.Finish event){
        if (CuriosFinder.hasCurio(event.getEntity(), ModItems.CRONE_HAT.get())){
            if (event.getEntity().level().getRandom().nextFloat() <= 0.25F){
                if (event.getItem().getItem() instanceof PotionItem){
                    event.setResultStack(event.getItem());
                }
            }
            if (event.getEntity().level().getRandom().nextFloat() <= 0.1F){
                if (event.getItem().getItem() instanceof BrewItem){
                    event.setResultStack(event.getItem());
                }
            }
        } else if (CuriosFinder.hasCurio(event.getEntity(), itemStack -> itemStack.getItem() instanceof WitchHatItem)){
            if (event.getEntity().level().getRandom().nextFloat() <= 0.1F){
                if (event.getItem().getItem() instanceof PotionItem){
                    event.setResultStack(event.getItem());
                }
            }
        }
        if (event.getEntity() instanceof Player player) {
            if (MainConfig.WandCoolItemUse.get()) {
                if (!(event.getItem().getItem() instanceof IWand)) {
                    ItemStack main = event.getEntity().getMainHandItem();
                    ItemStack off = event.getEntity().getOffhandItem();
                    if (main.getItem() instanceof IWand) {
                        player.getCooldowns().addCooldown(main, 10);
                    } else if (off.getItem() instanceof IWand) {
                        player.getCooldowns().addCooldown(off, 10);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void AxeDeath(LivingDeathEvent event){
        LivingEntity killed = event.getEntity();
        Entity killer = event.getSource().getEntity();
        Level world = killed.level();
        if (killer instanceof LivingEntity livingEntity) {
            if (ModDamageSource.physicalAttacks(event.getSource()) && livingEntity.getMainHandItem().getItem() instanceof RampagingAxeItem) {
                MobEffectInstance effectinstance1 = livingEntity.getEffect(GoetyEffects.RAMPAGE);
                if (!livingEntity.hasEffect(GoetyEffects.RAMPAGE)){
                    livingEntity.addEffect(new MobEffectInstance(GoetyEffects.RAMPAGE, MathHelper.secondsToTicks(ItemConfig.RampagingAxeDuration.get())));
                } else if (effectinstance1 != null){
                    int random = killed.getMaxHealth() >= 20 ? 0 : world.getRandom().nextInt(4);
                    if (effectinstance1.getAmplifier() < 4) {
                        if (random == 0) {
                            EffectsUtil.amplifyEffect(livingEntity, GoetyEffects.RAMPAGE, MathHelper.secondsToTicks(ItemConfig.RampagingAxeDuration.get()));
                        }
                    } else {
                        livingEntity.removeEffect(GoetyEffects.RAMPAGE);
                        if (world instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(new ShockwaveParticleOption(), livingEntity.getX(), livingEntity.getY() + 0.5F, livingEntity.getZ(), 0, 0.0D, 0.0D, 0.0D, 0);
                            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 0, 1.0D, 0.0D, 0.0D, 0.5F);
                        }
                        LootingExplosion.Mode lootMode = CuriosFinder.hasWanting(livingEntity) ? LootingExplosion.Mode.LOOT : LootingExplosion.Mode.REGULAR;
                        ExplosionUtil.lootExplode(world, livingEntity, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 3.0F, false, Explosion.BlockInteraction.KEEP, lootMode);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void HunterLoot(EnchantedEntityLootEvent event) {
        if (event.getEnchantment().is(Enchantments.LOOTING)
                && event.getEntity() instanceof Animal
                && event.getAttacker() instanceof LivingEntity hunter
                && hunter.getMainHandItem().getItem() instanceof HuntersBowItem
                && event.getDamageSource().getDirectEntity() instanceof AbstractArrow) {
            event.setEnchantmentLevel(event.getEnchantmentLevel() + 4);
        }
    }

    @SubscribeEvent
    public static void EmptyClickEvents(PlayerInteractEvent.LeftClickEmpty event){
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        if (itemStack.getItem() instanceof DeathScytheItem) {
            DeathScytheItem.emptyClick(itemStack);
        } else if (itemStack.getItem() instanceof BladeOfEnderItem && !player.getCooldowns().isOnCooldown(itemStack)) {
            BladeOfEnderItem.emptyClick(itemStack);
        }
    }

    @SubscribeEvent
    public static void PlayerAttackEvents(AttackEntityEvent event){
        Player player = event.getEntity();
        ItemStack itemStack = player.getMainHandItem();
        if (itemStack.getItem() instanceof DeathScytheItem) {
            DeathScytheItem.entityClick(player, player.level());
        } else if (itemStack.getItem() instanceof BladeOfEnderItem) {
            BladeOfEnderItem.entityClick(player, player.level());
        }
    }

    @SubscribeEvent
    public static void InteractEntityEvents(PlayerInteractEvent.EntityInteract event){
        Item item = event.getItemStack().getItem();
        if (item instanceof ReviveServantItem){
            if (SEHelper.isOnCooldown(event.getEntity(), event.getItemStack())){
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
            }
        }
    }

    @SubscribeEvent
    public static void GeneralInteractEvents(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().is(Items.GLASS_BOTTLE)) {
            InteractionResult result = ItemHelper.getVoidBottle(event.getEntity(), event.getLevel(), event.getHand());
            if (result.consumesAction()) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
        }
    }

    @SubscribeEvent
    public static void DropEvents(LivingDropsEvent event){
        if (event.getEntity() != null) {
            Entity attacker = event.getSource().getEntity();
            LivingEntity victim = event.getEntity();
            if (!event.getSource().is(ModDamageSource.DISMISSED)) {
                Player player = MobUtil.getPlayerFromEntity(attacker);
                if (player == null) {
                    player = victim.getLastHurtByPlayer();
                }
                if (player != null) {
                    if (!victim.level().isClientSide()) {
                        if (victim instanceof Mob && !victim.getType().builtInRegistryHolder().is(ModTags.EntityTypes.UNWRECKABLE)) {
                            if (CuriosFinder.hasCurio(player, ModItems.RING_OF_WRECKING.get())) {
                                boolean flag = event.getDrops().stream().anyMatch(itemEntity -> ItemHelper.isWreckable(itemEntity.getItem()));
                                if (flag) {
                                    if (!victim.isSilent()) {
                                        victim.playSound(SoundEvents.ITEM_BREAK.value(), 1.0F, 0.8F + victim.getRandom().nextFloat() * 0.4F);
                                    }
                                }
                                event.getDrops().removeIf(itemEntity -> ItemHelper.isWreckable(itemEntity.getItem()));
                            }
                        }
                    }
                }
            }
        }
    }
}
