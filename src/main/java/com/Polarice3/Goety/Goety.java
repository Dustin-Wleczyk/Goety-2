package com.Polarice3.Goety;

import com.Polarice3.Goety.utils.ModTicketTypes;
import com.Polarice3.Goety.client.ClientProxy;
import com.Polarice3.Goety.client.inventory.container.ModContainerType;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.CommonProxy;
import com.Polarice3.Goety.common.advancements.ModCriteriaTriggers;
import com.Polarice3.Goety.common.blocks.*;
import com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.ModBlockEntities;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import com.Polarice3.Goety.common.crafting.ModRecipeSerializer;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.*;
import com.Polarice3.Goety.common.entities.ally.ender.BlastlingServant;
import com.Polarice3.Goety.common.entities.ally.ender.SnarelingServant;
import com.Polarice3.Goety.common.entities.ally.ender.WatchlingServant;
import com.Polarice3.Goety.common.entities.ally.golem.*;
import com.Polarice3.Goety.common.entities.ally.illager.*;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.*;
import com.Polarice3.Goety.common.entities.ally.illager.raider.*;
import com.Polarice3.Goety.common.entities.ally.spider.*;
import com.Polarice3.Goety.common.entities.ally.undead.*;
import com.Polarice3.Goety.common.entities.ally.undead.bound.*;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.*;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.*;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.common.entities.deco.HauntedArmorStand;
import com.Polarice3.Goety.common.entities.hostile.*;
import com.Polarice3.Goety.common.entities.hostile.cultists.*;
import com.Polarice3.Goety.common.entities.hostile.ender.Blastling;
import com.Polarice3.Goety.common.entities.hostile.ender.Endersent;
import com.Polarice3.Goety.common.entities.hostile.ender.Snareling;
import com.Polarice3.Goety.common.entities.hostile.ender.Watchling;
import com.Polarice3.Goety.common.entities.hostile.illagers.*;
import com.Polarice3.Goety.common.entities.hostile.servants.*;
import com.Polarice3.Goety.common.entities.neutral.*;
import com.Polarice3.Goety.common.entities.projectiles.*;
import com.Polarice3.Goety.common.inventory.ModSaveInventory;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.ModPotions;
import com.Polarice3.Goety.common.items.ModSpawnEggs;
import com.Polarice3.Goety.common.items.ServantSpawnEggs;
import com.Polarice3.Goety.common.ritual.ModRituals;
import com.Polarice3.Goety.common.world.ModMobSpawnBiomeModifier;
import com.Polarice3.Goety.common.world.ModMobSpawnStructureModifier;
import com.Polarice3.Goety.common.world.features.ModFeatures;
import com.Polarice3.Goety.common.world.features.trees.trunkplacers.ModTrunkPlacerTypes;
import com.Polarice3.Goety.common.world.placements.ModPlacementType;
import com.Polarice3.Goety.common.world.processors.ModProcessors;
import com.Polarice3.Goety.common.world.processors.ruletest.ModRuleTests;
import com.Polarice3.Goety.common.world.structures.ModStructurePieces;
import com.Polarice3.Goety.common.world.structures.ModStructureTypes;
import com.Polarice3.Goety.compat.OtherModCompat;
import com.Polarice3.Goety.config.*;
import com.Polarice3.Goety.init.*;
import com.Polarice3.Goety.mixin.FireBlockAccessor;
import com.Polarice3.Goety.utils.SpellItemCache;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


@Mod(Goety.MOD_ID)
public class Goety {
    public static final String MOD_ID = "goety";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static ModProxy PROXY = FMLEnvironment.getDist().isClient() ? new ClientProxy() : new CommonProxy();
    public static SidedInit SIDED_INIT = FMLEnvironment.getDist().isClient() ? new ClientSideInit() : new SidedInit();

    public static Identifier location(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public Goety(IEventBus modEventBus, ModContainer container) {
        // Item and entity factories read these values during registration.
        container.registerConfig(ModConfig.Type.STARTUP, MainConfig.SPEC, "goety/goety.toml");
        container.registerConfig(ModConfig.Type.STARTUP, AttributesConfig.SPEC, "goety/goety-attributes.toml");
        container.registerConfig(ModConfig.Type.STARTUP, SpellConfig.SPEC, "goety/goety-spells.toml");
        container.registerConfig(ModConfig.Type.STARTUP, BrewConfig.SPEC, "goety/goety-brews.toml");
        container.registerConfig(ModConfig.Type.STARTUP, MobsConfig.SPEC, "goety/goety-mobs.toml");
        container.registerConfig(ModConfig.Type.STARTUP, ItemConfig.SPEC, "goety/goety-items.toml");

        ModEntityType.ENTITY_TYPE.addAlias(location("ally_vex"), ModEntityType.VEX_SERVANT.getId());
        ModEntityType.ENTITY_TYPE.addAlias(location("ally_irk"), ModEntityType.IRK_SERVANT.getId());
        ModEntityType.ENTITY_TYPE.addAlias(location("ally_trampler"), ModEntityType.TRAMPLER_SERVANT.getId());
        ModItems.ITEMS.addAlias(location("bubble_stream_focus"), ModItems.WATER_JET_FOCUS.getId());
        ModBlocks.BLOCKS.addAlias(location("soiled_oak_planks"), ModBlocks.SOILED_SPRUCE_PLANKS.getId());
        ModBlocks.BLOCKS.addAlias(location("soiled_oak_planks_heavy"), ModBlocks.SOILED_SPRUCE_PLANKS_HEAVY.getId());

        ModAttachments.TYPES.register(modEventBus);
        ModTicketTypes.TYPES.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITY.register(modEventBus);
        ModEntityType.ENTITY_TYPE.register(modEventBus);
        ModEntityDataSerializers.SERIALIZERS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModTrunkPlacerTypes.TRUNK_PLACER_TYPES.register(modEventBus);
        ModParticleTypes.PARTICLE_TYPES.register(modEventBus);
        ModContainerType.CONTAINER_TYPE.register(modEventBus);
        ModLootModifier.GLOBAL_LOOT_MODIFIER.register(modEventBus);
        ModRituals.RITUALS.register(modEventBus);
        ModStructureTypes.STRUCTURE_TYPE.register(modEventBus);
        ModStructurePieces.STRUCTURE_PIECE.register(modEventBus);
        ModPlacementType.STRUCTURE_PLACEMENT_TYPE.register(modEventBus);
        ModRuleTests.RULE_TESTS.register(modEventBus);
        ModProcessors.STRUCTURE_PROCESSOR.register(modEventBus);
        ModCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModCauldronInteraction::registerDispatchers);
        modEventBus.addListener(ModCauldronInteraction::registerInteractions);
        modEventBus.addListener(this::setupEntityAttributeCreation);
        modEventBus.addListener(this::SpawnPlacementEvent);
        modEventBus.addListener(EventPriority.LOWEST, this::finalLoad);

        ModMobSpawnBiomeModifier.register(modEventBus);
        ModMobSpawnStructureModifier.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        ModItems.init(modEventBus);
        ModAttributes.init(modEventBus);
        ModBlocks.init(modEventBus);
        ModFluids.init(modEventBus);
        ModRecipeSerializer.init(modEventBus);
        ModSpawnEggs.init(modEventBus);
        ServantSpawnEggs.init(modEventBus);
        GoetyEffects.init(modEventBus);
        ModPotions.init(modEventBus);
        ModSounds.init(modEventBus);
        ModCriteriaTriggers.init(modEventBus);
        SIDED_INIT.init(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        OtherModCompat.setup(event);
        event.enqueueWork(() -> {
            SpellItemCache.build();
            DispenserBlock.registerBehavior(ModBlocks.TALL_SKULL_ITEM.get(), new OptionalDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    this.setSuccess(EquipmentDispenseItemBehavior.dispenseEquipment(source, stack));
                    return stack;
                }
            });
            DispenserBlock.registerBehavior(ModItems.OMINOUS_SADDLE.get(), new OptionalDispenseItemBehavior() {
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    boolean flag = false;
                    BlockPos blockpos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                    List<LivingEntity> list = source.level().getEntitiesOfClass(LivingEntity.class, new AABB(blockpos), EntitySelector.NO_SPECTATORS);
                    if (!list.isEmpty()) {
                        LivingEntity livingentity = list.get(0);
                        if (livingentity instanceof ModRavager ravager) {
                            if (!ravager.hasSaddle()){
                                ravager.equipSaddle(true);
                                flag = true;
                            }
                        }
                    }
                    this.setSuccess(flag);
                    return stack;
                }
            });
            DispenserBlock.registerProjectileBehavior(ModItems.ILL_BOMB.get());
            DispenserBlock.registerProjectileBehavior(ModItems.SNAP_FUNGUS.get());
            DispenserBlock.registerProjectileBehavior(ModItems.BLAST_FUNGUS.get());
            DispenserBlock.registerProjectileBehavior(ModItems.BERSERK_FUNGUS.get());
            DispenserBlock.registerProjectileBehavior(ModItems.SPLASH_BREW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.LINGERING_BREW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.GAS_BREW.get());
            DispenserBlock.registerBehavior(ModItems.HAUNTED_ARMOR_STAND.get(), new DefaultDispenseItemBehavior() {
                public ItemStack execute(BlockSource p_123461_, ItemStack p_123462_) {
                    Direction direction = p_123461_.state().getValue(DispenserBlock.FACING);
                    BlockPos blockpos = p_123461_.pos().relative(direction);
                    Level level = p_123461_.level();
                    HauntedArmorStand armorstand = new HauntedArmorStand(level, (double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D);
                    var data = p_123462_.get(DataComponents.ENTITY_DATA);
                    if (data != null) {
                        EntityType.updateCustomEntityTag(level, null, armorstand, data);
                    }
                    armorstand.setYRot(direction.toYRot());
                    level.addFreshEntity(armorstand);
                    p_123462_.shrink(1);
                    return p_123462_;
                }
            });
            DispenserBlock.registerBehavior(ModItems.QUICK_GROWING_SEED.get(), new DefaultDispenseItemBehavior() {
                public ItemStack execute(BlockSource p_123461_, ItemStack p_123462_) {
                    Direction direction = p_123461_.state().getValue(DispenserBlock.FACING);
                    BlockPos blockpos = p_123461_.pos().relative(direction);
                    Level level = p_123461_.level();
                    AbstractVine vine = ModEntityType.QUICK_GROWING_VINE.get().create(level, EntitySpawnReason.DISPENSER);
                    if (vine != null){
                        EntityType<?> entityType = vine.getVariant(null, level, blockpos);
                        if (entityType != null){
                            vine = (AbstractVine) entityType.create(level, EntitySpawnReason.DISPENSER);
                        }
                        if (vine != null){
                            Vec3 vec3 = new Vec3((double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D);
                            vine.setPos(vec3);
                            if (level instanceof ServerLevel serverLevel) {
                                vine.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(blockpos), EntitySpawnReason.MOB_SUMMONED, null);
                            }
                            vine.setPerpetual(true);
                            if (level.addFreshEntity(vine)){
                                p_123462_.shrink(1);
                            }
                        }
                    }
                    return p_123462_;
                }
            });
            DispenserBlock.registerBehavior(ModItems.POISON_QUILL_SEED.get(), new DefaultDispenseItemBehavior() {
                public ItemStack execute(BlockSource p_123461_, ItemStack p_123462_) {
                    Direction direction = p_123461_.state().getValue(DispenserBlock.FACING);
                    BlockPos blockpos = p_123461_.pos().relative(direction);
                    Level level = p_123461_.level();
                    AbstractVine vine = ModEntityType.POISON_QUILL_VINE.get().create(level, EntitySpawnReason.DISPENSER);
                    if (vine != null){
                        EntityType<?> entityType = vine.getVariant(null, level, blockpos);
                        if (entityType != null){
                            vine = (AbstractVine) entityType.create(level, EntitySpawnReason.DISPENSER);
                        }
                        if (vine != null){
                            Vec3 vec3 = new Vec3((double)blockpos.getX() + 0.5D, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5D);
                            vine.setPos(vec3);
                            if (level instanceof ServerLevel serverLevel) {
                                vine.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(blockpos), EntitySpawnReason.MOB_SUMMONED, null);
                            }
                            vine.setPerpetual(true);
                            if (level.addFreshEntity(vine)){
                                p_123462_.shrink(1);
                            }
                        }
                    }
                    return p_123462_;
                }
            });
            DispenserBlock.registerBehavior(ModItems.VOID_BUCKET.get(), new DefaultDispenseItemBehavior() {
                private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

                public ItemStack execute(BlockSource p_123561_, ItemStack p_123562_) {
                    DispensibleContainerItem dispensiblecontaineritem = (DispensibleContainerItem)p_123562_.getItem();
                    BlockPos blockpos = p_123561_.pos().relative(p_123561_.state().getValue(DispenserBlock.FACING));
                    Level level = p_123561_.level();
                    if (dispensiblecontaineritem.emptyContents((Player)null, level, blockpos, (BlockHitResult)null, p_123562_)) {
                        dispensiblecontaineritem.checkExtraContent((Player)null, level, p_123562_, blockpos);
                        return new ItemStack(Items.BUCKET);
                    } else {
                        return this.defaultDispenseItemBehavior.dispense(p_123561_, p_123562_);
                    }
                }
            });
            ModDispenserRegister.registerAlternativeDispenseBehavior(new ModDispenserRegister.AlternativeDispenseBehavior(
                    Goety.MOD_ID, Items.WATER_BUCKET,
                    (blockSource, itemStack) -> blockSource.level().getBlockState(ModDispenserRegister.offsetPos(blockSource)).is(ModBlocks.BREWING_CAULDRON.get()),
                    new OptionalDispenseItemBehavior() {
                        protected ItemStack execute(BlockSource source, ItemStack stack) {
                            BlockPos blockpos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                            BlockState blockState = source.level().getBlockState(blockpos);
                            if (blockState.is(ModBlocks.BREWING_CAULDRON.get())) {
                                if (blockState.getValue(BrewCauldronBlock.LEVEL) < 3) {
                                    this.setSuccess(source.level().setBlockAndUpdate(blockpos, blockState.setValue(BrewCauldronBlock.LEVEL, 3)));
                                    return new ItemStack(Items.BUCKET);
                                }
                            }
                            return stack;
                        }
                    }));
            ModDispenserRegister.registerAlternativeDispenseBehavior(new ModDispenserRegister.AlternativeDispenseBehavior(
                    Goety.MOD_ID, Items.BUCKET,
                    (blockSource, itemStack) -> blockSource.level().getBlockState(ModDispenserRegister.offsetPos(blockSource)).is(ModBlocks.BREWING_CAULDRON.get()),
                    new OptionalDispenseItemBehavior() {
                        protected ItemStack execute(BlockSource source, ItemStack stack) {
                            BlockPos blockpos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                            BlockState blockState = source.level().getBlockState(blockpos);
                            if (blockState.is(ModBlocks.BREWING_CAULDRON.get())) {
                                if (blockState.getValue(BrewCauldronBlock.LEVEL) == 3) {
                                    if (source.level().getBlockEntity(blockpos) instanceof BrewCauldronBlockEntity blockEntity){
                                        blockEntity.fullReset();
                                    }
                                    this.setSuccess(source.level().setBlockAndUpdate(blockpos, blockState.setValue(BrewCauldronBlock.LEVEL, 0)));
                                    return new ItemStack(Items.WATER_BUCKET);
                                }
                            }
                            return stack;
                        }
                    }));
            WoodType.register(ModWoodType.HAUNTED);
            WoodType.register(ModWoodType.ROTTEN);
            WoodType.register(ModWoodType.WINDSWEPT);
            WoodType.register(ModWoodType.PINE);

            FireBlockAccessor fireBlockAccessor = (FireBlockAccessor) Blocks.FIRE;

            Collection<Block> blocks = new ArrayList<>();
            ModBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::get).forEach(block -> {
                if (block.defaultBlockState().ignitedByLava()){
                    blocks.add(block);
                }
            });
            for (Block block : blocks){
                if (block.defaultBlockState().ignitedByLava()){
                    if (!(block instanceof PressurePlateBlock) && !(block instanceof AbstractChestBlock<?>)
                    && !(block instanceof DoorBlock) && !(block instanceof SignBlock)
                    && !(block instanceof SpiderNestBlock) && !(block instanceof WitchPoleBlock)) {
                        fireBlockAccessor.callSetFlammable(block, 5, 20);
                    }
                }
            }
        });
    }

    private void finalLoad(FMLLoadCompleteEvent event){
        event.enqueueWork(() -> {
            ModDispenserRegister.getSortedAlternativeDispenseBehaviors().forEach(ModDispenserRegister.AlternativeDispenseBehavior::register);
            ModFluids.interactionInit();
        });
    }

    private void setupEntityAttributeCreation(final EntityAttributeCreationEvent event) {
        event.put(ModEntityType.APOSTLE.get(), Apostle.setCustomAttributes().build());
        event.put(ModEntityType.OBSIDIAN_MONOLITH.get(), ObsidianMonolith.setCustomAttributes().build());
        event.put(ModEntityType.WARLOCK.get(), Warlock.setCustomAttributes().build());
        event.put(ModEntityType.WARTLING.get(), Wartling.setCustomAttributes().build());
        event.put(ModEntityType.HERETIC.get(), Heretic.setCustomAttributes().build());
        event.put(ModEntityType.MAVERICK.get(), Maverick.setCustomAttributes().build());
        event.put(ModEntityType.REPROBATE.get(), Reprobate.setCustomAttributes().build());
        event.put(ModEntityType.CRONE.get(), Crone.setCustomAttributes().build());
        event.put(ModEntityType.HERESIARCH.get(), Heresiarch.setCustomAttributes().build());
        event.put(ModEntityType.SKELETON_VILLAGER_SERVANT.get(), SkeletonVillagerServant.setCustomAttributes().build());
        event.put(ModEntityType.ZPIGLIN_SERVANT.get(), ZPiglinServant.setCustomAttributes().build());
        event.put(ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(), ZPiglinBruteServant.setCustomAttributes().build());
        event.put(ModEntityType.MALGHAST.get(), Malghast.setCustomAttributes().build());
        event.put(ModEntityType.INFERNO.get(), Inferno.setCustomAttributes().build());
        event.put(ModEntityType.DAMNED.get(), Damned.setCustomAttributes().build());
        event.put(ModEntityType.VAMPIRE_BAT.get(), VampireBat.setCustomAttributes().build());
        event.put(ModEntityType.HOSTILE_BLACK_WOLF.get(), HostileBlackWolf.setCustomAttributes().build());
        event.put(ModEntityType.FRAYED.get(), Frayed.setCustomAttributes().build());
        event.put(ModEntityType.RATTLED.get(), Rattled.setCustomAttributes().build());
        event.put(ModEntityType.ZOMBIE_VINDICATOR.get(), HostileZombieVindicator.setCustomAttributes().build());
        event.put(ModEntityType.SKELETON_PILLAGER.get(), HostileSkeletonPillager.setCustomAttributes().build());
        event.put(ModEntityType.REAPER.get(), Reaper.setCustomAttributes().build());
        event.put(ModEntityType.WRAITH.get(), Wraith.setCustomAttributes().build());
        event.put(ModEntityType.BORDER_WRAITH.get(), BorderWraith.setCustomAttributes().build());
        event.put(ModEntityType.MUCK_WRAITH.get(), MuckWraith.setCustomAttributes().build());
        event.put(ModEntityType.CRYPT_SLIME.get(), CryptSlime.setCustomAttributes().build());
        event.put(ModEntityType.WEB_SPIDER.get(), WebSpider.setCustomAttributes().build());
        event.put(ModEntityType.ICY_SPIDER.get(), IcySpider.setCustomAttributes().build());
        event.put(ModEntityType.BONE_SPIDER.get(), BoneSpider.setCustomAttributes().build());
        event.put(ModEntityType.BROOD_MOTHER.get(), AbstractBroodMother.setCustomAttributes().build());
        event.put(ModEntityType.NECROMANCER.get(), HostileNecromancer.setCustomAttributes().build());
        event.put(ModEntityType.CAIRN_NECROMANCER.get(), CairnNecromancer.setCustomAttributes().build());
        event.put(ModEntityType.MOSSY_NECROMANCER.get(), MossyNecromancer.setCustomAttributes().build());
        event.put(ModEntityType.HAUNTED_ARMOR.get(), HauntedArmor.setCustomAttributes().build());
        event.put(ModEntityType.WATCHLING.get(), Watchling.setCustomAttributes().build());
        event.put(ModEntityType.BLASTLING.get(), Blastling.setCustomAttributes().build());
        event.put(ModEntityType.SNARELING.get(), Snareling.setCustomAttributes().build());
        event.put(ModEntityType.ENDERSENT.get(), Endersent.setCustomAttributes().build());
        event.put(ModEntityType.ENDER_KEEPER.get(), EnderKeeper.setCustomAttributes().build());
        event.put(ModEntityType.VEX_SERVANT.get(), AllyVex.setCustomAttributes().build());
        event.put(ModEntityType.IRK_SERVANT.get(), AllyIrk.setCustomAttributes().build());
        event.put(ModEntityType.ZOMBIE_SERVANT.get(), ZombieServant.setCustomAttributes().build());
        event.put(ModEntityType.ZOMBIE_VILLAGER_SERVANT.get(), ZombieVillagerServant.setCustomAttributes().build());
        event.put(ModEntityType.HUSK_SERVANT.get(), HuskServant.setCustomAttributes().build());
        event.put(ModEntityType.DROWNED_SERVANT.get(), DrownedServant.setCustomAttributes().build());
        event.put(ModEntityType.FROZEN_ZOMBIE_SERVANT.get(), FrozenZombieServant.setCustomAttributes().build());
        event.put(ModEntityType.JUNGLE_ZOMBIE_SERVANT.get(), JungleZombieServant.setCustomAttributes().build());
        event.put(ModEntityType.FRAYED_SERVANT.get(), FrayedServant.setCustomAttributes().build());
        event.put(ModEntityType.BLACKGUARD_SERVANT.get(), BlackguardServant.setCustomAttributes().build());
        event.put(ModEntityType.BLACKGUARD_VARIANT_SERVANT.get(), ZombieRoyalGuardServant.setCustomAttributes().build());
        event.put(ModEntityType.SKELETON_SERVANT.get(), SkeletonServant.setCustomAttributes().build());
        event.put(ModEntityType.STRAY_SERVANT.get(), StrayServant.setCustomAttributes().build());
        event.put(ModEntityType.WITHER_SKELETON_SERVANT.get(), WitherSkeletonServant.setCustomAttributes().build());
        event.put(ModEntityType.MOSSY_SKELETON_SERVANT.get(), MossySkeletonServant.setCustomAttributes().build());
        event.put(ModEntityType.SUNKEN_SKELETON_SERVANT.get(), SunkenSkeletonServant.setCustomAttributes().build());
        event.put(ModEntityType.RATTLED_SERVANT.get(), RattledServant.setCustomAttributes().build());
        event.put(ModEntityType.NECROMANCER_SERVANT.get(), NecromancerServant.setCustomAttributes().build());
        event.put(ModEntityType.CAIRN_NECROMANCER_SERVANT.get(), CairnNecromancerServant.setCustomAttributes().build());
        event.put(ModEntityType.MOSSY_NECROMANCER_SERVANT.get(), MossyNecromancerServant.setCustomAttributes().build());
        event.put(ModEntityType.DROWNED_NECROMANCER_SERVANT.get(), DrownedNecromancer.setCustomAttributes().build());
        event.put(ModEntityType.WITHER_NECROMANCER_SERVANT.get(), WitherNecromancerServant.setCustomAttributes().build());
        event.put(ModEntityType.REAPER_SERVANT.get(), ReaperServant.setCustomAttributes().build());
        event.put(ModEntityType.WRAITH_SERVANT.get(), WraithServant.setCustomAttributes().build());
        event.put(ModEntityType.BORDER_WRAITH_SERVANT.get(), BorderWraithServant.setCustomAttributes().build());
        event.put(ModEntityType.MUCK_WRAITH_SERVANT.get(), MuckWraithServant.setCustomAttributes().build());
        event.put(ModEntityType.PHANTOM_SERVANT.get(), PhantomServant.setCustomAttributes().build());
        event.put(ModEntityType.VANGUARD_SERVANT.get(), VanguardServant.setCustomAttributes().build());
        event.put(ModEntityType.SKELETON_PILLAGER_SERVANT.get(), SkeletonPillagerServant.setCustomAttributes().build());
        event.put(ModEntityType.ROGUEGUARD_SERVANT.get(), RogueguardServant.setCustomAttributes().build());
        event.put(ModEntityType.ZOMBIE_VINDICATOR_SERVANT.get(), ZombieVindicatorServant.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_EVOKER.get(), BoundEvoker.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_GEOMANCER.get(), BoundGeomancer.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_ICEOLOGER.get(), BoundIceologer.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_CRYOLOGER.get(), BoundCryologer.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_WIND_CALLER.get(), BoundWindCaller.setCustomAttributes().build());
        event.put(ModEntityType.BOUND_STORM_CASTER.get(), BoundStormCaster.setCustomAttributes().build());
        event.put(ModEntityType.HAUNTED_ARMOR_SERVANT.get(), HauntedArmorServant.setCustomAttributes().build());
        event.put(ModEntityType.HAUNTED_SKULL.get(), HauntedSkull.setCustomAttributes().build());
        event.put(ModEntityType.SPRITE.get(), SpriteMob.setCustomAttributes().build());
        event.put(ModEntityType.BURNING_HOGLIN.get(), BurningHoglin.setCustomAttributes().build());
        event.put(ModEntityType.DOPPELGANGER.get(), Doppelganger.setCustomAttributes().build());
        event.put(ModEntityType.MINI_GHAST.get(), MiniGhast.setCustomAttributes().build());
        event.put(ModEntityType.GHAST_SERVANT.get(), GhastServant.setCustomAttributes().build());
        event.put(ModEntityType.BLAZE_SERVANT.get(), BlazeServant.setCustomAttributes().build());
        event.put(ModEntityType.WILDFIRE.get(), Wildfire.setCustomAttributes().build());
        event.put(ModEntityType.SLIME_SERVANT.get(), SlimeServant.setCustomAttributes().build());
        event.put(ModEntityType.MAGMA_CUBE_SERVANT.get(), MagmaCubeServant.setCustomAttributes().build());
        event.put(ModEntityType.CRYPT_SLIME_SERVANT.get(), CryptSlimeServant.setCustomAttributes().build());
        event.put(ModEntityType.TROPICAL_SLIME_SERVANT.get(), TropicalSlimeServant.setCustomAttributes().build());
        event.put(ModEntityType.SPIDER_SERVANT.get(), SpiderServant.setCustomAttributes().build());
        event.put(ModEntityType.CAVE_SPIDER_SERVANT.get(), CaveSpiderServant.setCustomAttributes().build());
        event.put(ModEntityType.WEB_SPIDER_SERVANT.get(), WebSpiderServant.setCustomAttributes().build());
        event.put(ModEntityType.ICY_SPIDER_SERVANT.get(), IcySpiderServant.setCustomAttributes().build());
        event.put(ModEntityType.BONE_SPIDER_SERVANT.get(), BoneSpiderServant.setCustomAttributes().build());
        event.put(ModEntityType.BROOD_MOTHER_SERVANT.get(), AbstractBroodMother.setCustomAttributes().build());
        event.put(ModEntityType.PRISONER.get(), Villager.createAttributes().build());
        event.put(ModEntityType.NEOLLAGER.get(), Neollager.setCustomAttributes().build());
        event.put(ModEntityType.PILLAGER_SERVANT.get(), PillagerServant.setCustomAttributes().build());
        event.put(ModEntityType.IMPERIAL_GUARD_SERVANT.get(), ImperialGuardServant.setCustomAttributes().build());
        event.put(ModEntityType.PIKER_SERVANT.get(), PikerServant.setCustomAttributes().build());
        event.put(ModEntityType.SIGNALER_SERVANT.get(), SignalerServant.setCustomAttributes().build());
        event.put(ModEntityType.VINDICATOR_SERVANT.get(), VindicatorServant.setCustomAttributes().build());
        event.put(ModEntityType.VINDICATOR_CHEF_SERVANT.get(), VindicatorChefServant.setCustomAttributes().build());
        event.put(ModEntityType.MOUNTAINEER_SERVANT.get(), MountaineerServant.setCustomAttributes().build());
        event.put(ModEntityType.CRUSHER_SERVANT.get(), CrusherServant.setCustomAttributes().build());
        event.put(ModEntityType.ROYAL_GUARD_SERVANT.get(), RoyalGuardServant.setCustomAttributes().build());
        event.put(ModEntityType.EVOKER_SERVANT.get(), EvokerServant.setCustomAttributes().build());
        event.put(ModEntityType.ENCHANTER_SERVANT.get(), EnchanterServant.setCustomAttributes().build());
        event.put(ModEntityType.GEOMANCER_SERVANT.get(), GeomancerServant.setCustomAttributes().build());
        event.put(ModEntityType.ICEOLOGER_SERVANT.get(), IceologerServant.setCustomAttributes().build());
        event.put(ModEntityType.CRYOLOGER_SERVANT.get(), CryologerServant.setCustomAttributes().build());
        event.put(ModEntityType.WIND_CALLER_SERVANT.get(), WindCallerServant.setCustomAttributes().build());
        event.put(ModEntityType.STORM_CASTER_SERVANT.get(), StormCasterServant.setCustomAttributes().build());
        event.put(ModEntityType.RIPPER_SERVANT.get(), RipperServant.setCustomAttributes().build());
        event.put(ModEntityType.TRAMPLER_SERVANT.get(), AllyTrampler.setCustomAttributes().build());
        event.put(ModEntityType.RAVAGED.get(), Ravaged.setCustomAttributes().build());
        event.put(ModEntityType.MOD_RAVAGER.get(), ModRavager.setCustomAttributes().build());
        event.put(ModEntityType.ARMORED_RAVAGER.get(), Ravager.createAttributes().build());
        event.put(ModEntityType.ZOMBIE_RAVAGER.get(), ZombieRavager.setCustomAttributes().build());
        event.put(ModEntityType.WITCH_SERVANT.get(), WitchServant.setCustomAttributes().build());
        event.put(ModEntityType.WARLOCK_SERVANT.get(), WarlockServant.setCustomAttributes().build());
        event.put(ModEntityType.HERETIC_SERVANT.get(), HereticServant.setCustomAttributes().build());
        event.put(ModEntityType.MAVERICK_SERVANT.get(), MaverickServant.setCustomAttributes().build());
        event.put(ModEntityType.REPROBATE_SERVANT.get(), ReprobateServant.setCustomAttributes().build());
        event.put(ModEntityType.BLACK_WOLF.get(), BlackWolf.setCustomAttributes().build());
        event.put(ModEntityType.SKELETON_WOLF.get(), SkeletonWolf.setCustomAttributes().build());
        event.put(ModEntityType.WINTER_WOLF.get(), WinterWolf.setCustomAttributes().build());
        event.put(ModEntityType.STORMHOUND.get(), Stormhound.setCustomAttributes().build());
        event.put(ModEntityType.HELLHOUND.get(), Hellhound.setCustomAttributes().build());
        event.put(ModEntityType.TWILIGHT_GOAT.get(), TwilightGoat.setCustomAttributes().build());
        event.put(ModEntityType.SNAPPER.get(), Snapper.setCustomAttributes().build());
        event.put(ModEntityType.GNASHER.get(), Gnasher.setCustomAttributes().build());
        event.put(ModEntityType.GUARDIAN_SERVANT.get(), GuardianServant.setCustomAttributes().build());
        event.put(ModEntityType.ELDER_GUARDIAN_SERVANT.get(), ElderGuardianServant.setCustomAttributes().build());
        event.put(ModEntityType.BEAR_SERVANT.get(), BearServant.setCustomAttributes().build());
        event.put(ModEntityType.POLAR_BEAR_SERVANT.get(), BearServant.setCustomAttributes().build());
        event.put(ModEntityType.HOGLIN_SERVANT.get(), HoglinServant.setCustomAttributes().build());
        event.put(ModEntityType.BLACK_BEAST.get(), BlackBeast.setCustomAttributes().build());
        event.put(ModEntityType.WHISPERER.get(), Whisperer.setCustomAttributes().build());
        event.put(ModEntityType.WAVEWHISPERER.get(), Wavewhisperer.setCustomAttributes().build());
        event.put(ModEntityType.LEAPLEAF.get(), Leapleaf.setCustomAttributes().build());
        event.put(ModEntityType.STONE_MINISTROSITY.get(), StoneMinistrosity.setCustomAttributes().build());
        event.put(ModEntityType.REDSTONE_MINISTROSITY.get(), RedstoneMinistrosity.setCustomAttributes().build());
        event.put(ModEntityType.FLAME_CONSTRUCT.get(), FlameConstruct.setCustomAttributes().build());
        event.put(ModEntityType.ICE_GOLEM.get(), IceGolem.setCustomAttributes().build());
        event.put(ModEntityType.SQUALL_GOLEM.get(), SquallGolem.setCustomAttributes().build());
        event.put(ModEntityType.REDSTONE_GOLEM.get(), RedstoneGolem.setCustomAttributes().build());
        event.put(ModEntityType.GRAVE_GOLEM.get(), GraveGolem.setCustomAttributes().build());
        event.put(ModEntityType.HAUNT.get(), Haunt.setCustomAttributes().build());
        event.put(ModEntityType.REDSTONE_MONSTROSITY.get(), RedstoneMonstrosity.setCustomAttributes().build());
        event.put(ModEntityType.REDSTONE_CUBE.get(), RedstoneCube.setCustomAttributes().build());
        event.put(ModEntityType.GRAVE_MONSTROSITY.get(), GraveMonstrosity.setCustomAttributes().build());
        event.put(ModEntityType.GRAVE_CUBE.get(), GraveCube.setCustomAttributes().build());
        event.put(ModEntityType.WATCHLING_SERVANT.get(), WatchlingServant.setCustomAttributes().build());
        event.put(ModEntityType.BLASTLING_SERVANT.get(), BlastlingServant.setCustomAttributes().build());
        event.put(ModEntityType.SNARELING_SERVANT.get(), SnarelingServant.setCustomAttributes().build());
        event.put(ModEntityType.TOTEMIC_WALL.get(), TotemicWall.setCustomAttributes().build());
        event.put(ModEntityType.TOTEMIC_BOMB.get(), TotemicBomb.setCustomAttributes().build());
        event.put(ModEntityType.GLACIAL_WALL.get(), GlacialWall.setCustomAttributes().build());
        event.put(ModEntityType.QUICK_GROWING_VINE.get(), QuickGrowingVine.setCustomAttributes().build());
        event.put(ModEntityType.QUICK_GROWING_KELP.get(), QuickGrowingKelp.setCustomAttributes().build());
        event.put(ModEntityType.POISON_QUILL_VINE.get(), PoisonQuillVine.setCustomAttributes().build());
        event.put(ModEntityType.POISON_ANEMONE.get(), PoisonAnemone.setCustomAttributes().build());
        event.put(ModEntityType.SPIDER_EGG.get(), SpiderEgg.setCustomAttributes().build());
        event.put(ModEntityType.INSECT_SWARM.get(), InsectSwarm.setCustomAttributes().build());
        event.put(ModEntityType.BEAST_HEAD.get(), BeastHead.setCustomAttributes().build());
        event.put(ModEntityType.GULF_TENTACLE.get(), GulfTentacle.setCustomAttributes().build());
        event.put(ModEntityType.VOLCANO.get(), Volcano.setCustomAttributes().build());
        event.put(ModEntityType.SORCERER.get(), Sorcerer.setCustomAttributes().build());
        event.put(ModEntityType.ENVIOKER.get(), Envioker.setCustomAttributes().build());
        event.put(ModEntityType.TORMENTOR.get(), Tormentor.setCustomAttributes().build());
        event.put(ModEntityType.INQUILLAGER.get(), Inquillager.setCustomAttributes().build());
        event.put(ModEntityType.CONQUILLAGER.get(), Conquillager.setCustomAttributes().build());
        event.put(ModEntityType.PIKER.get(), Piker.setCustomAttributes().build());
        event.put(ModEntityType.RIPPER.get(), Ripper.setCustomAttributes().build());
        event.put(ModEntityType.TRAMPLER.get(), Trampler.setCustomAttributes().build());
        event.put(ModEntityType.CRUSHER.get(), Crusher.setCustomAttributes().build());
        event.put(ModEntityType.STORM_CASTER.get(), StormCaster.setCustomAttributes().build());
        event.put(ModEntityType.CRYOLOGER.get(), Cryologer.setCustomAttributes().build());
        event.put(ModEntityType.PREACHER.get(), Preacher.setCustomAttributes().build());
        event.put(ModEntityType.MINISTER.get(), Minister.setCustomAttributes().build());
        event.put(ModEntityType.HOSTILE_REDSTONE_GOLEM.get(), HostileRedstoneGolem.setCustomAttributes().build());
        event.put(ModEntityType.HOSTILE_REDSTONE_MONSTROSITY.get(), HostileRedstoneMonstrosity.setCustomAttributes().build());
        event.put(ModEntityType.VIZIER.get(), Vizier.setCustomAttributes().build());
        event.put(ModEntityType.VIZIER_CLONE.get(), VizierClone.setCustomAttributes().build());
        event.put(ModEntityType.IRK.get(), Irk.setCustomAttributes().build());
        event.put(ModEntityType.WIGHT.get(), Wight.setCustomAttributes().build());
        event.put(ModEntityType.CARRION_MAGGOT.get(), CarrionMaggot.setCustomAttributes().build());
        event.put(ModEntityType.CARRION_FLY.get(), CarrionFly.setCustomAttributes().build());
        event.put(ModEntityType.SKULL_LORD.get(), SkullLord.setCustomAttributes().build());
        event.put(ModEntityType.BONE_LORD.get(), BoneLord.setCustomAttributes().build());
        event.put(ModEntityType.WITHER_NECROMANCER.get(), WitherNecromancer.setCustomAttributes().build());
        event.put(ModEntityType.RAID_BOSS_SUMMON.get(), Monster.createMobAttributes().build());
        event.put(ModEntityType.SURVEY_EYE.get(), Mob.createMobAttributes().build());
        event.put(ModEntityType.HAUNTED_ARMOR_STAND.get(), LivingEntity.createLivingAttributes().build());
    }

    private void SpawnPlacementEvent(RegisterSpawnPlacementsEvent event){
        event.register(ModEntityType.WARLOCK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.HERETIC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.MAVERICK.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.REPROBATE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.OBSIDIAN_MONOLITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ObsidianMonolith::checkOMSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.HOSTILE_BLACK_WOLF.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkDayMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.FRAYED.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Frayed::checkFrayedSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.RATTLED.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Rattled::checkRattledSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.ZOMBIE_VINDICATOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.SKELETON_PILLAGER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.REAPER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.BORDER_WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.MUCK_WRAITH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.CRYPT_SLIME.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CryptSlime::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.WEB_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.ICY_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.BONE_SPIDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.NECROMANCER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.CAIRN_NECROMANCER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.MOSSY_NECROMANCER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.HAUNTED_ARMOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.WATCHLING.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.BLASTLING.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.SNARELING.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(ModEntityType.ENDERSENT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Owned::checkHostileSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        ModSaveInventory.get(event.getServer());
    }

}
