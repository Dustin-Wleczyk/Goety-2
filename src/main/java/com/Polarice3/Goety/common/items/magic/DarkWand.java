package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.magic.*;
import com.Polarice3.Goety.common.blocks.BrewCauldronBlock;
import com.Polarice3.Goety.common.blocks.HauntedJugBlock;
import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.BrewCauldronBlockEntity;
import com.Polarice3.Goety.common.entities.neutral.AbstractVine;
import com.Polarice3.Goety.common.events.spell.GoetyEventFactory;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayEntitySoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.init.ModKeybindings;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.*;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Learned item capabilities from codes made by @vemerion & @MrCrayfish
 */
public class DarkWand extends Item implements IWand {
    public SpellType spellType;
    public List<SpellType> list = new ArrayList<>();

    public DarkWand(Properties properties, SpellType... spellTypes){
        super(properties.rarity(Rarity.RARE).stacksTo(1));
        Optional<SpellType> first = Arrays.stream(spellTypes).findFirst();
        first.ifPresent(type -> this.spellType = type);
        this.list = List.of(spellTypes);
    }

    public DarkWand(Properties properties, SpellType spellType){
        super(properties.rarity(Rarity.RARE).stacksTo(1));
        this.spellType = spellType;
        this.list.add(spellType);
    }

    public DarkWand(Properties properties) {
        this(properties, SpellType.NONE);
    }

    public SpellType getSpellType(){
        return this.spellType;
    }

    @Override
    public List<SpellType> getSpellTypes() {
        return this.list;
    }

    @Override
    public float getWandVisualHeight(Level level, LivingEntity entity, ItemStack stack) {
        return 0.4F;
    }

    private static CompoundTag readData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void writeData(ItemStack stack, CompoundTag data) {
        stack.set(DataComponents.CUSTOM_DATA, data.isEmpty() ? null : CustomData.of(data));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (entity instanceof LivingEntity livingEntity) {
            CompoundTag data = readData(stack);
            if (!data.contains(SOULUSE)) {
                data.putInt(SOULCOST, 0);
                data.putInt(COOL, 0);
                data.putInt(SHOTS, 0);
                data.putInt(SECONDS, 0);
            }
            data.putInt(SOULUSE, SoulUse(livingEntity, stack));
            data.putInt(CASTTIME, CastDuration(stack));
            writeData(stack, data);
            this.setSpellConditions(this.getSpell(stack), stack, livingEntity);

            ItemStack focus = IWand.getFocus(stack);
            if (focus.getItem() instanceof IFocus) {
                focus.inventoryTick(level, entity, slot);
                IWand.setFocus(stack, focus);
            }
        }
        super.inventoryTick(stack, level, entity, slot);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        CompoundTag data = readData(stack);
        data.putInt(SOULUSE, SoulUse(player, stack));
        data.putInt(SOULCOST, 0);
        data.putInt(CASTTIME, CastDuration(stack));
        data.putInt(COOL, 0);
        data.putInt(SECONDS, 0);
        data.putInt(SHOTS, 0);
        writeData(stack, data);
        this.setSpellConditions(null, stack, player);
    }

    public int SoulUse(LivingEntity entityLiving, ItemStack stack){
        if (IWand.getFocus(stack).isEnchanted() && SpellConfig.EnchantMultiCost.get()){
            return (int) (SoulCost(stack) * 2 * SEHelper.soulDiscount(entityLiving));
        } else {
            return (int) (SoulCost(stack) * SEHelper.soulDiscount(entityLiving));
        }
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        boolean flag = false;
        if (entity instanceof LivingEntity target && target instanceof IOwned owned && (owned.getTrueOwner() == player || (owned.getTrueOwner() instanceof IOwned owned1 && owned1.getTrueOwner() == player))) {
            if (player.level() instanceof ServerLevel serverLevel) {
                ItemStack focus = IWand.getFocus(stack);
                if (focus.getItem() instanceof CallFocus && !CallFocus.hasSummon(focus)) {
                    CompoundTag compoundTag = readData(focus);
                    CallFocus.setSummon(compoundTag, target);
                    writeData(focus, compoundTag);
                    player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                    flag = true;
                } else if (focus.getItem() instanceof TroopFocus && !TroopFocus.hasSummonType(focus)) {
                    CompoundTag compoundTag = readData(focus);
                    TroopFocus.setSummonType(compoundTag, target.getType());
                    writeData(focus, compoundTag);
                    player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                    flag = true;
                } else if (focus.getItem() instanceof CommandFocus && owned instanceof IServant servant && servant.canBeCommanded() && !CommandFocus.hasServant(focus)) {
                    CompoundTag compoundTag = readData(focus);
                    CommandFocus.setServant(compoundTag, target);
                    writeData(focus, compoundTag);
                    player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                    flag = true;
                } else if (focus.getItem() instanceof OrderFocus && owned instanceof IServant servant && servant.canBeCommanded()) {
                    List<LivingEntity> list = OrderFocus.getServants(focus);
                    if (list.isEmpty() || list.size() < 8) {
                        if (!list.contains(target)) {
                            OrderFocus.setServants(focus, player, target);
                            player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                            ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                            flag = true;
                        }
                    }
                }
                if (flag) {
                    IWand.setFocus(stack, focus);
                }
                if (!flag){
                    if (owned instanceof IServant summonedEntity) {
                        if (player.isShiftKeyDown() || player.isCrouching()) {
                            if (SpellConfig.OwnerHitKill.get() == 0) {
                                summonedEntity.tryKill(player);
                            }
                        } else {
                            if (SpellConfig.OwnerHitCommand.get()) {
                                if (summonedEntity.canUpdateMove()) {
                                    summonedEntity.updateMoveMode(player);
                                }
                            }
                        }
                    } else if (owned instanceof AbstractVine vine){
                        if (player.isShiftKeyDown() || player.isCrouching()) {
                            if (SpellConfig.OwnerHitKill.get() == 0) {
                                vine.kill(serverLevel);
                            }
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }

    @Nonnull
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand){
        if (IWand.getFocus(stack).getItem() instanceof CommandFocus) {
            if (CommandFocus.getServant(IWand.getFocus(stack)) instanceof IServant summoned && summoned != target){
                if (summoned.getTrueOwner() == player && target.distanceTo(player) <= 64){
                    summoned.setCommandPosEntity(target);
                    player.playSound(ModSounds.COMMAND.get(), 1.0F, 0.45F);
                    if (!player.level().isClientSide()) {
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(ModSounds.COMMAND.get(), 1.0F, 0.45F));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        } else if (IWand.getFocus(stack).getItem() instanceof OrderFocus) {
            if (!OrderFocus.getServants(IWand.getFocus(stack)).isEmpty()) {
                int i = 0;
                for (LivingEntity livingEntity : OrderFocus.getServants(IWand.getFocus(stack))) {
                    if (livingEntity instanceof IServant summoned && summoned != target) {
                        if (summoned.getTrueOwner() == player && target.distanceTo(player) <= 64) {
                            summoned.setCommandPosEntityOrder(target);
                            ++i;
                        }
                    }
                }
                if (i > 0){
                    player.playSound(ModSounds.COMMAND.get(), 1.0F, 0.45F);
                    if (!player.level().isClientSide()) {
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(ModSounds.COMMAND.get(), 1.0F, 0.45F));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        if (target instanceof IOwned owned) {
            if (owned.getTrueOwner() == player || (owned.getTrueOwner() instanceof IOwned owned1 && owned1.getTrueOwner() == player)) {
                if (owned instanceof IServant summonedEntity) {
                    if (player.isShiftKeyDown() || player.isCrouching()) {
                        if (SpellConfig.OwnerHitKill.get() == 1) {
                            summonedEntity.tryKill(player);
                            return InteractionResult.SUCCESS;
                        }
                    } else {
                        if (!SpellConfig.OwnerHitCommand.get()) {
                            if (summonedEntity.canUpdateMove()) {
                                summonedEntity.updateMoveMode(player);
                                return InteractionResult.SUCCESS;
                            }
                        }
                    }
                } else if (owned instanceof AbstractVine vine) {
                    if (player.isShiftKeyDown() || player.isCrouching()) {
                        if (SpellConfig.OwnerHitKill.get() == 1) {
                            if (player.level() instanceof ServerLevel serverLevel) {
                                vine.kill(serverLevel);
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }
        }
        if (this.getSpell(stack) instanceof ITouchSpell touchSpells){
            if (this.canCastTouch(stack, player.level(), player, target)) {
                if (player.level() instanceof ServerLevel serverLevel) {
                    touchSpells.touchResult(serverLevel, player, target, stack, WandUtil.getStats(player, touchSpells));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.interactLivingEntity(stack, player, target, hand);

    }

    public InteractionResult useOn(UseOnContext pContext) {
        Level level = pContext.getLevel();
        BlockPos blockpos = pContext.getClickedPos();
        Player player = pContext.getPlayer();
        InteractionHand hand = pContext.getHand();
        ItemStack stack = pContext.getItemInHand();
        BlockState blockState = level.getBlockState(blockpos);
        ItemStack focus = IWand.getFocus(stack);
        if (player != null) {
            if (focus.getItem() instanceof RecallFocus recallFocus){
                CompoundTag compoundTag = readData(focus);
                if (!RecallFocus.hasRecall(focus)){
                    BlockEntity tileEntity = level.getBlockEntity(blockpos);
                    if (tileEntity instanceof ArcaBlockEntity arcaTile) {
                        if (pContext.getPlayer() == arcaTile.getPlayer() && arcaTile.getLevel() != null) {
                            recallFocus.addRecallTags(arcaTile.getLevel().dimension(), arcaTile.getBlockPos(), compoundTag);
                            if (!level.isClientSide()) {
                                writeData(focus, compoundTag);
                                IWand.setFocus(stack, focus);
                            }
                            player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                            if (!level.isClientSide()) {
                                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                            }
                            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                        }
                    }
                    if (blockState.is(ModTags.Blocks.RECALL_BLOCKS)) {
                        recallFocus.addRecallTags(level.dimension(), blockpos, compoundTag);
                        if (!level.isClientSide()) {
                                writeData(focus, compoundTag);
                                IWand.setFocus(stack, focus);
                            }
                        player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                        if (!level.isClientSide()) {
                            ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                        }
                        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                    }
                }
            } else if (focus.getItem() instanceof CommandFocus){
                if (CommandFocus.hasServant(focus) && CommandFocus.getServant(focus) instanceof IServant summoned){
                    LivingEntity livingEntity = CommandFocus.getServant(focus);
                    if (livingEntity != null) {
                        if (summoned.getTrueOwner() == player && livingEntity.distanceTo(player) <= 64) {
                            BlockPos above = blockpos.above();
                            boolean flag = false;
                            if (summoned.canCommandToBlock(level, blockpos)) {
                                summoned.setCommandPos(blockpos);
                                flag = true;
                            } else if (summoned.canCommandToBlock(level, above)) {
                                summoned.setCommandPos(above);
                                flag = true;
                            }
                            if (flag) {
                                player.playSound(ModSounds.COMMAND.get(), 1.0F, 0.45F);
                                if (!level.isClientSide()) {
                                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(ModSounds.COMMAND.get(), 1.0F, 0.45F));
                                }
                                return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                            }
                        }
                    }
                }
            } else if (focus.getItem() instanceof OrderFocus){
                if (!OrderFocus.getServants(focus).isEmpty()) {
                    int i = 0;
                    for (LivingEntity livingEntity : OrderFocus.getServants(focus)) {
                        if (livingEntity instanceof IServant summoned && summoned.canBeCommanded()) {
                            if (summoned.getTrueOwner() == player && livingEntity.distanceTo(player) <= 64) {
                                BlockPos above = blockpos.above();
                                if (summoned.canCommandToBlock(level, blockpos)) {
                                    summoned.setCommandPos(blockpos);
                                    ++i;
                                } else if (summoned.canCommandToBlock(level, above)) {
                                    summoned.setCommandPos(above);
                                    ++i;
                                }
                            }
                        }
                    }
                    if (i > 0) {
                        player.playSound(ModSounds.COMMAND.get(), 1.0F, 0.45F);
                        if (!level.isClientSide()) {
                            ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(ModSounds.COMMAND.get(), 1.0F, 0.45F));
                        }
                        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                    }
                }
            } else if (this.getSpell(stack) instanceof IBlockSpell blockSpell0){
                ISpell spell2 = GoetyEventFactory.onBlockBasedSpell(player.level(), blockpos, blockState, blockSpell0, pContext.getClickedFace(), player);
                if (spell2 instanceof IBlockSpell blockSpell) {
                    if (player.level() instanceof ServerLevel serverLevel) {
                        if (blockSpell.rightBlock(serverLevel, player, blockpos, pContext.getClickedFace(), WandUtil.getStats(player, blockSpell))) {
                            if (this.canCastTouch(stack, level, player, null)) {
                                blockSpell.blockResult(serverLevel, player, stack, blockpos, pContext.getClickedFace(), WandUtil.getStats(player, blockSpell));
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            } else if (blockState.is(BlockTags.BANNERS) && level.getBlockEntity(blockpos) instanceof BannerBlockEntity bannerBlock){
                if (!level.isClientSide()){
                    var patterns = bannerBlock.getPatterns();
                    if (!patterns.layers().isEmpty()) {
                        SEHelper.setBannerBaseColor(player, bannerBlock.getBaseColor());
                        SEHelper.setBannerLayers(player, patterns);
                        player.sendOverlayMessage(Component.translatable("info.goety.banner.add", player.getDisplayName()));
                        level.playSound(null, blockpos.getX(), blockpos.getY(), blockpos.getZ(), ModSounds.CAST_SPELL.get(), SoundSource.BLOCKS, 1.0F, 0.5F);
                        return InteractionResult.SUCCESS;
                    }
                }
            } else if (blockState.getBlock() instanceof BrewCauldronBlock) {
                if (!level.isClientSide()) {
                    if (level.getBlockEntity(blockpos) instanceof BrewCauldronBlockEntity cauldronBlock) {
                        if (MobUtil.isShifting(player)) {
                            if (stack.getItem() instanceof IWand){
                                cauldronBlock.fullReset();
                                level.playSound(null, blockpos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                                level.playSound(null, blockpos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                                return InteractionResult.SUCCESS;
                            }
                        }
                    }
                }
            } else if (blockState.getBlock() instanceof HauntedJugBlock) {
                if (!level.isClientSide()) {
                    level.playSound(null, blockpos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.setBlockAndUpdate(blockpos, blockState.setValue(HauntedJugBlock.ENABLED, !blockState.getValue(HauntedJugBlock.ENABLED)));
                    return InteractionResult.SUCCESS;
                }
            } else if (!blockState.isAir()){
                if (!level.isClientSide()){
                    return blockState.useItemOn(stack, level, player, hand, new BlockHitResult(pContext.getClickLocation(), pContext.getClickedFace(), pContext.getClickedPos(), pContext.isInside()));
                }
            }
        }
        return super.useOn(pContext);
    }

    public void onUseTick(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count) {
        ISpell iSpell = GoetyEventFactory.onStartSpell(livingEntityIn, stack, this.getSpell(stack));
        if (worldIn instanceof ServerLevel && this.cannotCast(livingEntityIn, stack, iSpell)){
            livingEntityIn.stopUsingItem();
            return;
        }
        int CastTime = stack.getUseDuration(livingEntityIn) - count;
        if (livingEntityIn.getUseItem() == stack && iSpell != null && this.isNotInstant(iSpell, livingEntityIn, stack)) {
            SoundEvent soundevent = this.CastingSound(stack, livingEntityIn);
            if (CastTime == 1 && soundevent != null) {
                if (worldIn instanceof ServerLevel serverLevel) {
                    iSpell.startSpell(serverLevel, livingEntityIn, stack, WandUtil.getStats(livingEntityIn, iSpell));
                }
                worldIn.playSound(null, livingEntityIn.getX(), livingEntityIn.getY(), livingEntityIn.getZ(), soundevent, SoundSource.PLAYERS, this.castingVolume(stack), this.castingPitch(stack));
            }
            if (worldIn instanceof ServerLevel serverLevel) {
                iSpell = GoetyEventFactory.onCastingSpell(livingEntityIn, stack, iSpell, CastTime);
                if (iSpell != null) {
                    iSpell.useSpell(serverLevel, livingEntityIn, stack, CastTime, WandUtil.getStats(livingEntityIn, iSpell));
                } else {
                    livingEntityIn.stopUsingItem();
                }
            }
            if (iSpell != null) {
                if (iSpell instanceof IChargingSpell spell
                        && spell.castUp(livingEntityIn, stack) > 0){
                    this.useParticles(worldIn, livingEntityIn, stack, iSpell);
                } else if (!(iSpell instanceof IChargingSpell)) {
                    this.useParticles(worldIn, livingEntityIn, stack, iSpell);
                }
                if (iSpell instanceof IChargingSpell spell) {
                    if (stack.has(DataComponents.CUSTOM_DATA)) {
                        if (CastTime >= spell.castUp(livingEntityIn, stack) || spell.castUp(livingEntityIn, stack) <= 0) {
                            int cooldown = readData(stack).getIntOr(COOL, 0) + 1;
                            boolean charged = cooldown >= Cooldown(stack);
                            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putInt(COOL, charged ? 0 : cooldown));
                            if (charged) {
                                if (spell.shotsNumber(livingEntityIn, stack) > 0){
                                    this.increaseShots(stack);
                                }
                                this.MagicResults(stack, worldIn, livingEntityIn, spell);
                            }
                        }
                    }

                    if (livingEntityIn instanceof Player player){
                        if (!SEHelper.getSoulsAmount(player, iSpell.soulCost(player, stack)) && !player.isCreative()){
                            player.stopUsingItem();
                        }
                    }
                }
            } else {
                livingEntityIn.stopUsingItem();
            }
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int useTimeRemaining) {
        if (level instanceof ServerLevel serverLevel) {
            int CastTime = stack.getUseDuration(livingEntity) - useTimeRemaining;
            ISpell spell = GoetyEventFactory.onStopSpell(livingEntity, stack, this.getSpell(stack), CastTime, useTimeRemaining);
            if (spell != null) {
                ItemStack focus = IWand.getFocus(stack);
                spell.stopSpell(serverLevel, livingEntity, stack, focus, CastTime, WandUtil.getStats(livingEntity, spell));
                if (!focus.isEmpty()) {
                    IWand.setFocus(stack, focus);
                }
                if (livingEntity instanceof Player player) {
                    if (spell instanceof IChargingSpell chargeSpell) {
                        if (chargeSpell.shotsNumber(player, stack) > 0) {
                            if (this.ShotsFired(stack) > 0) {
                                float coolPercent = (float) this.ShotsFired(stack) / chargeSpell.shotsNumber(player, stack);
                                this.setShots(stack, 0);
                                if (!spell.hasCustomCooldown(player, stack, IWand.getFocus(stack), Mth.floor(chargeSpell.spellCooldown(player) * coolPercent))) {
                                    SEHelper.addSpellCooldown(player, spell, Mth.floor(chargeSpell.spellCooldown(player) * coolPercent));
                                }
                            }
                        } else {
                            if (!spell.hasCustomCooldown(player, stack, IWand.getFocus(stack), Mth.floor(chargeSpell.spellCooldown(player)))) {
                                if (CastTime > chargeSpell.castUp(player, stack)) {
                                    SEHelper.addSpellCooldown(player, spell, Mth.floor(chargeSpell.spellCooldown(player)));
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return readData(stack).getIntOr(CASTTIME, this.CastDuration(stack));
    }

    @Nonnull
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.valueOf("GOETY_CAST");
    }

    @Nonnull
    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
        super.finishUsingItem(stack, worldIn, entityLiving);
        ISpell iSpell = GoetyEventFactory.onCastSpell(entityLiving, this.getSpell(stack));
        if (iSpell != null) {
            if (!(iSpell instanceof IChargingSpell) || this.isNotInstant(iSpell, entityLiving, stack) || this.notTouch(iSpell)) {
                if (!this.cannotCast(entityLiving, stack)){
                    this.MagicResults(stack, worldIn, entityLiving, iSpell);
                }
            }
        }
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
                if (data.getIntOr(COOL, 0) > 0) {
                    data.putInt(COOL, 0);
                }
                if (data.getIntOr(SHOTS, 0) > 0) {
                    data.putInt(SHOTS, 0);
                }
            });
        }
        return stack;
    }

    @Nonnull
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        ItemStack focus = IWand.getFocus(itemstack);
        if (focus.getItem() instanceof CommandFocus && playerIn.isCrouching()){
            if (CommandFocus.hasServant(focus) && focus.has(DataComponents.CUSTOM_DATA)){
                if (!worldIn.isClientSide()) {
                    CustomData.update(DataComponents.CUSTOM_DATA, focus, tag -> tag.remove(CommandFocus.TAG_ENTITY));
                    IWand.setFocus(itemstack, focus);
                }
                playerIn.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                if (!worldIn.isClientSide()) {
                    ModNetwork.sendTo(playerIn, new SPlayEntitySoundPacket(playerIn.getUUID(), SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                }
            }
            return (worldIn.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        } else if (focus.getItem() instanceof OrderFocus && playerIn.isCrouching()){
            if (focus.has(DataComponents.CUSTOM_DATA)){
                if (!worldIn.isClientSide()) {
                    CustomData.update(DataComponents.CUSTOM_DATA, focus, tag -> {
                        tag.remove(OrderFocus.SERVANT_LIST);
                        tag.remove(OrderFocus.SERVANT_CLIENT_LIST);
                    });
                    IWand.setFocus(itemstack, focus);
                }
                playerIn.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                if (!worldIn.isClientSide()) {
                    ModNetwork.sendTo(playerIn, new SPlayEntitySoundPacket(playerIn.getUUID(), SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                }
            }
            return (worldIn.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        } else if (focus.getItem() instanceof CallFocus && playerIn.isCrouching()){
            if (CallFocus.hasSummon(focus) && focus.has(DataComponents.CUSTOM_DATA)){
                if (!worldIn.isClientSide()) {
                    CustomData.update(DataComponents.CUSTOM_DATA, focus, tag -> tag.remove(CallFocus.TAG_ENTITY));
                    IWand.setFocus(itemstack, focus);
                }
                playerIn.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                if (!worldIn.isClientSide()) {
                    ModNetwork.sendTo(playerIn, new SPlayEntitySoundPacket(playerIn.getUUID(), SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                }
            }
            return (worldIn.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        } else if (this.getSpell(itemstack) != null) {
            if (this.cannotCast(playerIn, itemstack)){
                return InteractionResult.PASS;
            } else if (this.isNotInstant(this.getSpell(itemstack), playerIn, itemstack)){
                if (SEHelper.getSoulsAmount(playerIn, this.getSpell(itemstack).soulCost(playerIn, itemstack)) || playerIn.getAbilities().instabuild) {
                    if (!worldIn.isClientSide()) {
                        playerIn.startUsingItem(handIn);
                    }
                }
            } else if (this.notTouch(this.getSpell(itemstack))){
                playerIn.swing(handIn, SwingAnimation.DEFAULT, false);
                ISpell iSpell = GoetyEventFactory.onCastSpell(playerIn, this.getSpell(itemstack));
                this.MagicResults(itemstack, worldIn, playerIn, iSpell);
            }
        }

        return InteractionResult.CONSUME;

    }

    public void setSpellConditions(@Nullable ISpell spell, ItemStack stack, LivingEntity livingEntity){
        if (!stack.has(DataComponents.CUSTOM_DATA)) {
            return;
        }
        CompoundTag tag = readData(stack);

        if (spell != null) {
            int newSoulCost = spell.soulCost(livingEntity, stack);
            if (tag.getIntOr(SOULCOST, 0) != newSoulCost) {
                tag.putInt(SOULCOST, newSoulCost);
            }

            int newDuration = spell.castDuration(livingEntity, stack);
            if (tag.getIntOr(DURATION, 0) != newDuration) {
                tag.putInt(DURATION, newDuration);
            }
            int newCooldown = 0;
            if (spell instanceof IChargingSpell chargingSpell) {
                newCooldown = chargingSpell.Cooldown(livingEntity, stack, tag.contains(SHOTS) ? tag.getIntOr(SHOTS, 0) : 0);
            }
            if (tag.getIntOr(COOLDOWN, 0) != newCooldown) {
                tag.putInt(COOLDOWN, newCooldown);
            }
        } else {
            if (tag.getIntOr(SOULCOST, 0) != 0) {
                tag.putInt(SOULCOST, 0);
            }
            if (tag.getIntOr(DURATION, 0) != 0) {
                tag.putInt(DURATION, 0);
            }
            if (tag.getIntOr(COOLDOWN, 0) != 0) {
                tag.putInt(COOLDOWN, 0);
            }
        }
        writeData(stack, tag);
    }

    public int SoulCost(ItemStack itemStack) {
        if (!itemStack.has(DataComponents.CUSTOM_DATA)){
            return 0;
        } else {
            return readData(itemStack).getIntOr(SOULCOST, 0);
        }
    }

    public int CastDuration(ItemStack itemStack) {
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            return readData(itemStack).getIntOr(DURATION, 0);
        } else {
            return 0;
        }
    }

    public int Cooldown(ItemStack itemStack) {
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            return readData(itemStack).getIntOr(COOLDOWN, 0);
        } else {
            return 0;
        }
    }

    public int ShotsFired(ItemStack itemStack){
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            return readData(itemStack).getIntOr(SHOTS, 0);
        } else {
            return 0;
        }
    }

    public void increaseShots(ItemStack itemStack){
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            CustomData.update(DataComponents.CUSTOM_DATA, itemStack, data -> data.putInt(SHOTS, data.getIntOr(SHOTS, 0) + 1));
        }
    }

    public void setShots(ItemStack itemStack, int amount){
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            CustomData.update(DataComponents.CUSTOM_DATA, itemStack, data -> data.putInt(SHOTS, amount));
        }
    }

    @Nullable
    public SoundEvent CastingSound(ItemStack stack, LivingEntity caster) {
        if (this.getSpell(stack) != null) {
            return this.getSpell(stack).CastingSound(caster, stack);
        } else {
            return null;
        }
    }

    public float castingVolume(ItemStack stack){
        if (this.getSpell(stack) != null){
            return this.getSpell(stack).castingVolume();
        } else {
            return 0.5F;
        }
    }

    public float castingPitch(ItemStack stack){
        if (this.getSpell(stack) != null){
            return this.getSpell(stack).castingPitch();
        } else {
            return 1.0F;
        }
    }

    public boolean canCastTouch(ItemStack stack, Level worldIn, LivingEntity caster, @Nullable LivingEntity target){
        Player playerEntity = (Player) caster;
        if (worldIn instanceof ServerLevel serverLevel) {
            ISpell spell = GoetyEventFactory.onTouchBasedSpell(caster, stack, this.getSpell(stack));
            if (spell != null && !this.cannotCast(caster, stack, spell)) {
                if (spell instanceof ITouchSpell touchSpell) {
                    if (!touchSpell.targetConditions(serverLevel, caster, target, stack, WandUtil.getStats(caster, touchSpell))) {
                        return false;
                    }
                }
                if (playerEntity.isCreative()){
                    if (!spell.hasCustomCooldown(caster, stack, IWand.getFocus(stack), spell.spellCooldown(playerEntity))) {
                        SEHelper.addSpellCooldown(playerEntity, spell, spell.spellCooldown(playerEntity));
                    }
                    return stack.has(DataComponents.CUSTOM_DATA);
                } else if (SEHelper.getSoulsAmount(playerEntity, SoulUse(caster, stack))) {
                    if (stack.has(DataComponents.CUSTOM_DATA)) {
                        SEHelper.decreaseSouls(playerEntity, SoulUse(caster, stack));
                        if (!spell.hasCustomCooldown(caster, stack, IWand.getFocus(stack), spell.spellCooldown(playerEntity))) {
                            SEHelper.addSpellCooldown(playerEntity, spell, spell.spellCooldown(playerEntity));
                        }
                        SEHelper.sendSEUpdatePacket(playerEntity);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Deprecated
    public void MagicResults(ItemStack stack, Level worldIn, LivingEntity caster) {
        this.MagicResults(stack, worldIn, caster, this.getSpell(stack));
    }

    public void MagicResults(ItemStack stack, Level worldIn, LivingEntity caster, ISpell spell) {
        if (spell != null && caster instanceof Player playerEntity) {
            if (!worldIn.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel) worldIn;
                if (playerEntity.isCreative()) {
                    if (stack.has(DataComponents.CUSTOM_DATA)) {
                        spell.SpellResult(serverWorld, caster, stack, WandUtil.getStats(caster, spell));
                        boolean flag = false;
                        if (spell instanceof IChargingSpell chargingSpell) {
                            if (chargingSpell.shotsNumber(playerEntity, stack) > 0 && this.ShotsFired(stack) >= chargingSpell.shotsNumber(playerEntity, stack)) {
                                flag = true;
                            }
                        } else {
                            flag = true;
                        }
                        if (flag) {
                            this.setShots(stack, 0);
                            if (!spell.hasCustomCooldown(caster, stack, IWand.getFocus(stack), spell.spellCooldown(playerEntity))) {
                                SEHelper.addSpellCooldown(playerEntity, spell, spell.spellCooldown(playerEntity));
                            }
                        }
                    }
                } else if (SEHelper.getSoulsAmount(playerEntity, SoulUse(caster, stack))) {
                    boolean spent = true;
                    if (spell instanceof IChargingSpell spell1 && spell1.everCharge()) {
                        if (stack.has(DataComponents.CUSTOM_DATA)) {
                            int seconds = readData(stack).getIntOr(SECONDS, 0) + 1;
                            spent = seconds == 20;
                            int next = spent ? 0 : seconds;
                            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putInt(SECONDS, next));
                        }
                    }
                    if (spent) {
                        SEHelper.decreaseSouls(playerEntity, SoulUse(caster, stack));
                        SEHelper.sendSEUpdatePacket(playerEntity);
                        if (MobsConfig.VillagerHateSpells.get() > 0) {
                            for (Villager villager : caster.level().getEntitiesOfClass(Villager.class, caster.getBoundingBox().inflate(16.0D))) {
                                if (villager.hasLineOfSight(caster)) {
                                    villager.getGossips().add(caster.getUUID(), GossipType.MINOR_NEGATIVE, MobsConfig.VillagerHateSpells.get());
                                }
                            }
                        }
                    }
                    if (stack.has(DataComponents.CUSTOM_DATA)) {
                        spell.SpellResult(serverWorld, caster, stack, WandUtil.getStats(caster, spell));
                        boolean flag = false;
                        if (spell instanceof IChargingSpell chargingSpell) {
                            if (chargingSpell.shotsNumber(playerEntity, stack) > 0 && this.ShotsFired(stack) >= chargingSpell.shotsNumber(playerEntity, stack)) {
                                flag = true;
                            }
                        } else {
                            flag = true;
                        }
                        if (flag) {
                            this.setShots(stack, 0);
                            if (!spell.hasCustomCooldown(caster, stack, IWand.getFocus(stack), spell.spellCooldown(playerEntity))) {
                                SEHelper.addSpellCooldown(playerEntity, spell, spell.spellCooldown(playerEntity));
                            }
                        }
                    }
                } else {
                    worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
            }
            if (worldIn.isClientSide()) {
                if (playerEntity.isCreative()) {
                    if (spell instanceof IBreathingSpell breathingSpells) {
                        breathingSpells.showWandBreath(caster, stack, WandUtil.getStats(caster, spell));
                    }
                } else if (SEHelper.getSoulsAmount(playerEntity, SoulUse(caster, stack))) {
                    if (spell instanceof IBreathingSpell breathingSpells) {
                        breathingSpells.showWandBreath(caster, stack, WandUtil.getStats(caster, spell));
                    }
                } else {
                    this.failParticles(worldIn, caster);
                }
            }
        } else {
            this.failParticles(worldIn, caster);
            worldIn.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        Player player = Goety.PROXY.getPlayer();
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            int SoulUse = readData(stack).getIntOr(SOULUSE, 0);
            tooltip.accept(Component.translatable("info.goety.wand.cost", SoulUse));
            if (getSpell(stack) != null) {
                if (this.isNotInstant(this.getSpell(stack), player, stack) && !(getSpell(stack) instanceof IChargingSpell)) {
                    int CastTime = readData(stack).getIntOr(CASTTIME, 0);
                    tooltip.accept(Component.translatable("info.goety.wand.castTime", CastTime / 20.0F));
                }
                if (getSpell(stack).spellCooldown(player) > 0){
                    tooltip.accept(Component.translatable("info.goety.wand.coolDown", getSpell(stack).spellCooldown(player) / 20.0F));
                }
            }
        } else {
            tooltip.accept(Component.translatable("info.goety.wand.cost", SoulCost(stack)));
        }
        if (!IWand.getFocus(stack).isEmpty()){
            tooltip.accept(Component.translatable("info.goety.wand.focus", IWand.getFocus(stack).getHoverName()));
            if (IWand.getFocus(stack).getItem() instanceof RecallFocus){
                ItemStack recallFocus = IWand.getFocus(stack);
                RecallFocus.addRecallText(recallFocus, tooltip);
            }
            ItemHelper.addOnShift(tooltip, () -> addInformationAfterShift(IWand.getFocus(stack).getItem(), tooltip));
        } else {
            tooltip.accept(Component.translatable("info.goety.wand.focus", Component.translatable("info.goety.wand.empty")));
            if (ModKeybindings.wandSlot() != null) {
                tooltip.accept(Component.translatable("info.goety.wand.open", ModKeybindings.wandSlot().getTranslatedKeyMessage()).withStyle(ChatFormatting.BLUE));
            }
        }
        if (ModKeybindings.wandCircle() != null) {
            tooltip.accept(Component.translatable("info.goety.wand.switch", ModKeybindings.wandCircle().getTranslatedKeyMessage()).withStyle(ChatFormatting.BLUE));
        }
    }

    public void addInformationAfterShift(Item item, Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable(item.getDescriptionId() + ".info").withStyle(ChatFormatting.GRAY));
    }

}
