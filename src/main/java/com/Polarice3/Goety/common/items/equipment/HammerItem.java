package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.client.particles.SmashParticleOption;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;


public class HammerItem extends Item {
    private static final ResourceKey<Enchantment> SIPHON = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath("vanillatweaks", "siphon"));

    public HammerItem(Properties properties) {
        this(properties, false);
    }

    protected HammerItem(Properties properties, boolean bonehead) {
        this(properties, bonehead ? ModItems.CURSED_METAL_INGOT.get() : null);
    }

    protected HammerItem(Properties properties, @org.jspecify.annotations.Nullable Item repairItem) {
        super(hammerProperties(properties, repairItem));
    }

    private static Properties hammerProperties(Properties properties, @org.jspecify.annotations.Nullable Item repairItem) {
        ToolMaterial material = ToolMaterial.IRON;
        var blocks = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        Properties hammer = material.applyToolProperties(properties, BlockTags.MINEABLE_WITH_PICKAXE,
                        ItemConfig.HammerBaseDamage.get().floatValue() - 1.0F,
                        ItemConfig.HammerAttackSpeed.get().floatValue() - 4.0F, 0.0F)
                .component(DataComponents.TOOL, new Tool(List.of(
                        Tool.Rule.minesAndDrops(blocks.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), material.speed() - 2.0F)),
                        1.0F, 0, true))
                .component(DataComponents.WEAPON, new Weapon(1))
                .rarity(Rarity.UNCOMMON).durability(ItemConfig.HammerDurability.get());
        return repairItem == null ? hammer : hammer.repairable(repairItem);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && player.level() instanceof ServerLevel
                && player.getAttackStrengthScale(0.5F) > 0.9F) {
            this.attackMobs(target, player, stack);
            this.smash(stack, target, player);
        }
    }

    public void smash(ItemStack pStack, LivingEntity pTarget, Player player){
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.HAMMER_SWING.get(), player.getSoundSource(), 1.0F, 1.0F);
        if (pTarget.onGround()) {
            player.level().playSound(null, pTarget.getX(), pTarget.getY(), pTarget.getZ(), ModSounds.DIRT_DEBRIS.get(), player.getSoundSource(), 1.0F, 1.0F);
        }
        if (player.level() instanceof ServerLevel serverLevel){
            BlockPos blockPos = BlockPos.containing(pTarget.getX(), pTarget.getY() - 1.0F, pTarget.getZ());
            BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, serverLevel.getBlockState(blockPos));
            float area = 1.75F;
            area += ModEnchantments.level(pStack, ModEnchantments.RADIUS);
            for (int i = 0; i < 8; ++i) {
                ServerParticleUtil.circularParticles(serverLevel, option, pTarget.getX(), pTarget.getY() + 0.25D, pTarget.getZ(), area);
            }
            int color = serverLevel.getBlockState(blockPos).getMapColor(serverLevel, blockPos).col;
            ColorUtil colorUtil = color == 0 ? ColorUtil.WHITE : new ColorUtil(color);
            serverLevel.sendParticles(new SmashParticleOption(colorUtil, area * 2, 5), pTarget.getX(), pTarget.getY() + 0.25D, pTarget.getZ(), 1, 0, 0, 0, 0);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext p_41427_) {
        Level level = p_41427_.getLevel();
        BlockPos blockpos = p_41427_.getClickedPos();
        Player player = p_41427_.getPlayer();
        BlockState blockstate = level.getBlockState(blockpos);
        if (player != null) {
            ItemStack itemStack = p_41427_.getItemInHand();
            if (blockstate.is(Tags.Blocks.STORAGE_BLOCKS_IRON)) {
                if (!(level instanceof ServerLevel)) {
                    return InteractionResult.SUCCESS;
                }
                itemStack.hurtAndBreak(5, player, p_41427_.getHand().asEquipmentSlot());
                level.setBlockAndUpdate(blockpos, Blocks.DAMAGED_ANVIL.defaultBlockState());
                level.scheduleTick(blockpos, Blocks.DAMAGED_ANVIL, 2);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(p_41427_);
    }

    public boolean getMineBlocks(Level pLevel, LivingEntity livingEntity, BlockState pState, BlockPos pPos){
        boolean flag = true;
        if (livingEntity instanceof Player player) {
            flag = pState.getDestroyProgress(player, pLevel, pPos) > -1.0F;
        }
        return pState.is(BlockTags.MINEABLE_WITH_PICKAXE)
                && pState.getDestroySpeed(pLevel, pPos) > -1.0F
                && flag;
    }

    public boolean mineBlock(ItemStack pStack, Level pLevel, BlockState pState, BlockPos pPos, LivingEntity pEntityLiving) {
        if (pLevel.isClientSide()) {
            return true;
        }
        if (pState.getDestroySpeed(pLevel, pPos) != 0.0F) {
            pStack.hurtAndBreak(this.getMineBlocks(pLevel, pEntityLiving, pState, pPos) ? 1 : 2, pEntityLiving, EquipmentSlot.MAINHAND);
        }
        if (this.getMineBlocks(pLevel, pEntityLiving, pState, pPos)){
            pLevel.playSound((Player) null, pPos.getX(), pPos.getY(), pPos.getZ(), ModSounds.DIRT_DEBRIS.get(), pEntityLiving.getSoundSource(), 1.0F, 1.0F);
            for (BlockPos blockPos : BlockFinder.multiBlockBreak(pEntityLiving, pPos, 1, 1, 1)){
                BlockState blockstate = pLevel.getBlockState(blockPos);
                if (this.getMineBlocks(pLevel, pEntityLiving, blockstate, blockPos)){
                    if (BlockFinder.breakBlock(pLevel, blockPos, pStack, pEntityLiving)){
                        if (blockstate.getDestroySpeed(pLevel, blockPos) != 0) {
                            pStack.hurtAndBreak(1, pEntityLiving, EquipmentSlot.MAINHAND);
                        }
                    }
                }
            }
        }

        return true;
    }

    public void attackMobs(LivingEntity pTarget, Player pPlayer, ItemStack pStack){
        float f = (float)pPlayer.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float f1 = MobUtil.enchantedDamage(pPlayer.getMainHandItem(), pTarget, pPlayer.damageSources().playerAttack(pPlayer), f) - f;
        DamageSource source = pPlayer.damageSources().playerAttack(pPlayer);
        double area = 1.75D;
        area += ModEnchantments.level(pStack, ModEnchantments.RADIUS);
        for (LivingEntity livingentity : pPlayer.level().getEntitiesOfClass(LivingEntity.class, pTarget.getBoundingBox().inflate(area, 0.25D, area))) {
            if (livingentity != pPlayer && livingentity != pTarget && !MobUtil.areAllies(pPlayer, livingentity) && (!(livingentity instanceof ArmorStand) || !((ArmorStand) livingentity).isMarker()) && livingentity != pPlayer.getVehicle()) {
                livingentity.knockback(0.4F, (double) Mth.sin(pPlayer.getYRot() * ((float) Math.PI / 180F)), (double) (-Mth.cos(pPlayer.getYRot() * ((float) Math.PI / 180F))), livingentity.damageSources().generic(), 0.0F);
                if (livingentity.hurtOrSimulate(source, f + f1)) {
                    MobUtil.applyPostAttackEnchantments(pPlayer.level(), livingentity, source);
                }
            }
        }

        pPlayer.level().playSound((Player) null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), ModSounds.HAMMER_IMPACT.get(), pPlayer.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE) && (enchantment.is(ModEnchantments.RADIUS)
                || enchantment.is(SIPHON) || supportsToolEnchantment(enchantment) || super.supportsEnchantment(stack, enchantment));
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return this.supportsEnchantment(stack, enchantment);
    }

    static boolean supportsToolEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.value().isSupportedItem(new ItemStack(Items.IRON_SWORD))
                || enchantment.value().isSupportedItem(new ItemStack(Items.IRON_PICKAXE));
    }
}
