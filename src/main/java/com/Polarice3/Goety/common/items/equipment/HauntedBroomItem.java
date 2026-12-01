package com.Polarice3.Goety.common.items.equipment;

import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import com.Polarice3.Goety.utils.OwnedItemData;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.vehicle.HauntedBroom;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ModUUIDUtil;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Consumer;

public class HauntedBroomItem extends Item {
    private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
    public HauntedBroomItem(Properties properties) {
        super(properties.stacksTo(1).enchantable(1)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 3.0D,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.1D,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(
                                Identifier.withDefaultNamespace(ModUUIDUtil.uuidString("item.goety.haunted_broom.knockback")), 1.0D,
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build())
                .delayedComponent(DataComponents.TOOL, registries ->
                        new Tool(List.of(Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F)),
                                1.0F, 0, true)));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof Player && getOwnerID(stack) != null && ModEnchantments.level(stack, ModEnchantments.FEALTY) <= 0) {
            OwnedItemData.clearOwner(stack);
        }
    }

    @Override
    public boolean mineBlock(ItemStack pStack, Level pLevel, BlockState pState, BlockPos pPos, LivingEntity pEntityLiving) {
        if (pState.is(Blocks.COBWEB)) {
            if (pLevel instanceof ServerLevel serverLevel) {
                pState.getBlock().popExperience(serverLevel, pPos, 1 + pLevel.getRandom().nextInt(5));
            }
        }
        return true;
    }

    public InteractionResult use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        if (!pLevel.isClientSide()) {
            if (pPlayer.getCooldowns().isOnCooldown(itemstack) || SEHelper.isOnCooldown(pPlayer, itemstack)) {
                return InteractionResult.PASS;
            }
            if (getOwnerID(itemstack) != null && getOwner(pLevel, getOwnerID(itemstack)) != pPlayer) {
                return InteractionResult.PASS;
            }
            HitResult hitResult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.ANY);
            if (hitResult.getType() == HitResult.Type.MISS) {
                return InteractionResult.PASS;
            } else {
                Vec3 vector3d = pPlayer.getViewVector(1.0F);
                double d0 = 5.0D;
                List<Entity> list = pLevel.getEntities(pPlayer, pPlayer.getBoundingBox().expandTowards(vector3d.scale(d0)).inflate(1.0D), ENTITY_PREDICATE);
                if (!list.isEmpty()) {
                    Vec3 vector3d1 = pPlayer.getEyePosition(1.0F);

                    for(Entity entity : list) {
                        AABB axisalignedbb = entity.getBoundingBox().inflate((double)entity.getPickRadius());
                        if (axisalignedbb.contains(vector3d1)) {
                            return InteractionResult.PASS;
                        }
                    }
                }

                if (hitResult.getType() == HitResult.Type.BLOCK) {
                    HauntedBroom broom = new HauntedBroom(itemstack, pLevel, hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z);
                    broom.setYRot(pPlayer.getYRot());
                    if (ModEnchantments.level(itemstack, ModEnchantments.FEALTY) > 0) {
                        broom.setOwner(pPlayer);
                    }
                    int hardy = ModEnchantments.level(itemstack, ModEnchantments.HARDY);
                    if (hardy > 0) {
                        broom.setDamageThreshold(broom.getDamageThreshold() + (hardy * 20));
                    }
                    if (!pLevel.noCollision(broom, broom.getBoundingBox().inflate(-0.1D))) {
                        return InteractionResult.FAIL;
                    } else {
                        if (!pLevel.addFreshEntity(broom)) {
                            return InteractionResult.FAIL;
                        }
                        if (!pPlayer.getAbilities().instabuild) {
                            itemstack.shrink(1);
                        }

                        pPlayer.awardStat(Stats.ITEM_USED.get(this));
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void hurtEnemy(ItemStack pStack, LivingEntity pTarget, LivingEntity pAttacker) {
        pAttacker.level().playSound(null, pAttacker.getX(), pAttacker.getY(), pAttacker.getZ(), ModSounds.BROOM_SWING.get(), pAttacker.getSoundSource(), 1.0F, 1.0F);
        pTarget.level().playSound(null, pTarget.getX(), pTarget.getY(), pTarget.getZ(), ModSounds.BROOM_IMPACT.get(), pAttacker.getSoundSource(), 1.0F, 1.0F);
    }

    public static void setOwner(@Nullable LivingEntity owner, ItemStack stack) {
        OwnedItemData.setOwner(owner, stack);
    }

    @Nullable
    public static UUID getOwnerID(ItemStack stack) {
        return OwnedItemData.getOwner(stack);
    }

    @Nullable
    public static Entity getOwner(Level level, UUID uuid) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(uuid);
        }
        return null;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.VELOCITY)
                || enchantment.is(ModEnchantments.BURNING)
                || enchantment.is(ModEnchantments.FEALTY) || enchantment.is(ModEnchantments.HARDY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        OwnedItemData.appendField(OwnedItemData.read(stack), "owner_name", "tooltip.goety.arcaPlayer", tooltip);
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
