package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.effects.brew.BrewEffect;
import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.common.entities.util.BrewEffectCloud;
import com.Polarice3.Goety.common.entities.util.BrewGas;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SAddBrewParticlesPacket;
import com.Polarice3.Goety.common.network.server.SPlayWorldSoundPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class BrewUtils {
    public static String AOE_ID = "AreaOfEffect";
    public static String LINGERING_ID = "Lingering";
    public static String QUAFF_ID = "Quaff";
    public static String VELOCITY_ID = "Velocity";
    public static String AQUATIC_ID = "Aquatic";
    public static String FIRE_PROOF_ID = "FireProof";
    private static final Component NO_EFFECT = Component.translatable("effect.none").withStyle(ChatFormatting.GRAY);

    public static int getAreaOfEffect(ItemStack p_43576_) {
        return brewTag(p_43576_).getIntOr(AOE_ID, 0);
    }

    public static void setAreaOfEffect(ItemStack pStack, int aoe){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putInt(AOE_ID, aoe));
    }

    public static float getLingering(ItemStack p_43576_) {
        return brewTag(p_43576_).getFloatOr(LINGERING_ID, 0.0F);
    }

    public static void setLingering(ItemStack pStack, float lingering){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putFloat(LINGERING_ID, lingering));
    }

    public static int getQuaff(ItemStack itemStack){
        return brewTag(itemStack).getIntOr(QUAFF_ID, 0);
    }

    public static int getQuaffLevel(ItemStack itemStack){
        int quaff = getQuaff(itemStack);
        if (quaff == 4){
            return 1;
        } else if (quaff == 8){
            return 2;
        } else if (quaff >= 16){
            return 3;
        }
        return 0;
    }

    public static void setQuaff(ItemStack pStack, int quaff){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putInt(QUAFF_ID, quaff));
    }

    public static float getVelocity(@NotNull ItemStack itemStack){
        return brewTag(itemStack).getFloatOr(VELOCITY_ID, 0.0F);
    }

    public static int getVelocityLevel(ItemStack itemStack){
        float velocity = getVelocity(itemStack);
        if (velocity == 0.1F){
            return 1;
        } else if (velocity == 0.3F){
            return 2;
        } else if (velocity >= 0.5F){
            return 3;
        }
        return 0;
    }

    public static void setVelocity(ItemStack pStack, float velocity){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putFloat(VELOCITY_ID, velocity));
    }

    public static boolean getAquatic(ItemStack p_43576_) {
        return brewTag(p_43576_).getBooleanOr(AQUATIC_ID, false);
    }

    public static void setAquatic(ItemStack pStack, boolean aquatic){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putBoolean(AQUATIC_ID, aquatic));
    }

    public static boolean getFireProof(ItemStack p_43576_) {
        return brewTag(p_43576_).getBooleanOr(FIRE_PROOF_ID, false);
    }

    public static void setFireProof(ItemStack pStack, boolean fireProof){
        CustomData.update(DataComponents.CUSTOM_DATA, pStack, tag -> tag.putBoolean(FIRE_PROOF_ID, fireProof));
    }

    public static List<BrewEffectInstance> getBrewEffects(ItemStack p_43548_) {
        return getAllEffects(brewTag(p_43548_));
    }

    public static List<BrewEffectInstance> getAllEffects(Collection<BrewEffectInstance> p_43563_) {
        List<BrewEffectInstance> list = Lists.newArrayList();
        list.addAll(p_43563_);
        return list;
    }

    public static List<MobEffectInstance> getAllMobEffects(Collection<MobEffectInstance> p_43563_) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(p_43563_);
        return list;
    }

    public static List<BrewEffectInstance> getAllEffects(@Nullable CompoundTag p_43567_) {
        List<BrewEffectInstance> list = Lists.newArrayList();
        getCustomEffects(p_43567_, list);
        return list;
    }

    public static List<BrewEffectInstance> getCustomEffects(ItemStack p_43572_) {
        return getCustomEffects(brewTag(p_43572_));
    }

    public static List<BrewEffectInstance> getCustomEffects(@Nullable CompoundTag p_43574_) {
        List<BrewEffectInstance> list = Lists.newArrayList();
        getCustomEffects(p_43574_, list);
        return list;
    }

    public static void getCustomEffects(@Nullable CompoundTag tag, List<BrewEffectInstance> effects) {
        if (tag != null) {
            for (var entry : tag.getListOrEmpty("CustomBrewEffects")) {
                if (entry instanceof CompoundTag effectTag) {
                    BrewEffectInstance effect = BrewEffectInstance.load(effectTag);
                    if (effect != null) {
                        effects.add(effect);
                    }
                }
            }
        }
    }

    public static ItemStack setCustomEffects(ItemStack stack, Collection<MobEffectInstance> potionEffects, Collection<BrewEffectInstance> brewEffects) {
        BrewPotionData.appendEffects(stack, potionEffects);
        if (!brewEffects.isEmpty()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                ListTag list = tag.getListOrEmpty("CustomBrewEffects");
                for (BrewEffectInstance effect : brewEffects) {
                    list.add(effect.save(new CompoundTag()));
                }
                tag.put("CustomBrewEffects", list);
            });
        }
        return stack;
    }

    private static CompoundTag brewTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void addBrewTooltip(ItemStack stack, List<Component> tooltip, float durationScale) {
        addBrewTooltip(stack, tooltip::add, durationScale, 20.0F);
    }

    public static void addBrewTooltip(ItemStack stack, Consumer<Component> tooltip, float durationScale, float tickRate) {
        var potionEffects = BrewPotionData.effects(stack);
        var brewEffects = getBrewEffects(stack);
        if (potionEffects.isEmpty() && brewEffects.isEmpty()) {
            tooltip.accept(NO_EFFECT);
            return;
        }
        for (BrewEffectInstance effect : brewEffects) {
            MutableComponent line = effect.getName();
            if (effect.getAmplifier() > 0) {
                line = Component.translatable("potion.withAmplifier", line, Component.translatable("potion.potency." + effect.getAmplifier()));
            }
            if (effect.getDuration() > 20) {
                line = Component.translatable("potion.withDuration", line, formatDuration(effect, durationScale, tickRate));
            }
            tooltip.accept(line.withStyle(effect.getEffect().getCategory().getTooltipFormatting()));
        }

        List<Pair<Holder<Attribute>, AttributeModifier>> modifiers = new java.util.ArrayList<>();
        for (MobEffectInstance effect : potionEffects) {
            var type = effect.getEffect();
            type.value().createModifiers(effect.getAmplifier(), (attribute, modifier) -> modifiers.add(Pair.of(attribute, modifier)));
            MutableComponent line = PotionContents.getPotionDescription(type, effect.getAmplifier());
            if (!effect.endsWithin(20)) {
                line = Component.translatable("potion.withDuration", line, MobEffectUtil.formatDuration(effect, durationScale, tickRate));
            }
            tooltip.accept(line.withStyle(type.value().getCategory().getTooltipFormatting()));
        }

        int area = getAreaOfEffect(stack);
        if (area > 0) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.area", Component.translatable("potion.potency." + area)).withStyle(ChatFormatting.BLUE));
        }
        float lingering = getLingering(stack);
        if (lingering > 0) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.lingering", Component.translatable("potion.potency." + (int)lingering)).withStyle(ChatFormatting.BLUE));
        }
        int quaff = getQuaffLevel(stack);
        if (quaff > 0) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.quaff", Component.translatable("potion.potency." + quaff)).withStyle(ChatFormatting.BLUE));
        }
        int velocity = getVelocityLevel(stack);
        if (velocity > 0) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.velocity", Component.translatable("potion.potency." + velocity)).withStyle(ChatFormatting.BLUE));
        }
        if (getAquatic(stack)) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.aquatic").withStyle(ChatFormatting.BLUE));
        }
        if (getFireProof(stack)) {
            tooltip.accept(Component.translatable("tooltip.goety.brew.fireProof").withStyle(ChatFormatting.BLUE));
        }
        if (!modifiers.isEmpty()) {
            tooltip.accept(CommonComponents.EMPTY);
            tooltip.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            AttributeUtil.addPotionTooltip(modifiers, tooltip);
        }
    }

    public static String formatDuration(BrewEffectInstance effect, float durationScale) {
        return formatDuration(effect, durationScale, 20.0F);
    }

    private static String formatDuration(BrewEffectInstance effect, float durationScale, float tickRate) {
        return StringUtil.formatTickDuration(Mth.floor(effect.getDuration() * durationScale), tickRate);
    }

    public static boolean hasBrewEffect(ItemStack itemStack){
        return !getBrewEffects(itemStack).isEmpty();
    }

    public static boolean hasEffect(ItemStack itemStack){
        return !BrewPotionData.customEffects(itemStack).isEmpty() || !getBrewEffects(itemStack).isEmpty();
    }

    public static boolean isEmpty(ItemStack itemStack){
        return BrewPotionData.customEffects(itemStack).isEmpty() && getBrewEffects(itemStack).isEmpty();
    }

    public static boolean brewableFood(ItemStack itemStack){
        return itemStack.is(ModTags.Items.BREWABLE_FOOD) && !hasEffect(itemStack);
    }

    public static int getColor(ItemStack stack) {
        return BrewPotionData.customColor(stack).orElseGet(() -> getColor(BrewPotionData.effects(stack), getBrewEffects(stack)));
    }

    public static int getColor(Collection<MobEffectInstance> instance1, Collection<BrewEffectInstance> instance2) {
        if (instance1.isEmpty() && instance2.isEmpty()) {
            return 3694022;
        } else {
            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            int j = 0;

            for(MobEffectInstance mobeffectinstance : instance1) {
                if (mobeffectinstance.isVisible()) {
                    int k = mobeffectinstance.getEffect().value().getColor();
                    int l = mobeffectinstance.getAmplifier() + 1;
                    f += (float)(l * (k >> 16 & 255)) / 255.0F;
                    f1 += (float)(l * (k >> 8 & 255)) / 255.0F;
                    f2 += (float)(l * (k >> 0 & 255)) / 255.0F;
                    j += l;
                }
            }

            for(BrewEffectInstance brewEffectInstance : instance2) {
                int k = brewEffectInstance.getEffect().getColor();
                int l = brewEffectInstance.getAmplifier() + 1;
                f += (float)(l * (k >> 16 & 255)) / 255.0F;
                f1 += (float)(l * (k >> 8 & 255)) / 255.0F;
                f2 += (float)(l * (k >> 0 & 255)) / 255.0F;
                j += l;
            }

            if (j == 0) {
                return 0;
            } else {
                f = f / (float)j * 255.0F;
                f1 = f1 / (float)j * 255.0F;
                f2 = f2 / (float)j * 255.0F;
                return (int)f << 16 | (int)f1 << 8 | (int)f2;
            }
        }
    }

    public static boolean isLingering(ItemStack itemStack) {
        return itemStack.is(ModItems.LINGERING_BREW.get());
    }

    public static boolean isGas(ItemStack itemStack){
        return itemStack.is(ModItems.GAS_BREW.get());
    }

    public static void onHit(LivingEntity livingEntity, ItemStack itemStack, @Nullable Entity target, BlockPos blockPos, Direction direction) {
        if (!livingEntity.level().isClientSide()) {
                        List<MobEffectInstance> list = BrewPotionData.effects(itemStack);
            List<BrewEffectInstance> list1 = BrewUtils.getBrewEffects(itemStack);
            boolean flag = BrewPotionData.hasWaterBase(itemStack) && list.isEmpty();
            if (flag) {
                applyWater(livingEntity, itemStack, target, blockPos);
            } else if (!list.isEmpty() || !list1.isEmpty()) {
                if (isGas(itemStack)){
                    makeBrewGas(livingEntity, itemStack, target, blockPos);
                } else if (isLingering(itemStack)) {
                    makeAreaOfEffectCloud(livingEntity, itemStack, target, blockPos);
                } else {
                    applySplash(livingEntity, itemStack, target, blockPos, list, list1);
                }
            }

            ModNetwork.sendToALL(new SAddBrewParticlesPacket(itemStack, blockPos, BrewPotionData.hasInstantBase(itemStack), BrewUtils.getColor(itemStack)));
            if (target != null){
                onHitBlock(livingEntity, itemStack, target.blockPosition(), direction);
                onHitEntity(livingEntity, itemStack, target);
            }
        }
    }

    public static void onHitEntity(LivingEntity livingEntity, ItemStack itemStack, Entity target) {
        if (!livingEntity.level().isClientSide()) {
            if (!isGas(itemStack)) {
                List<BrewEffectInstance> list = BrewUtils.getBrewEffects(itemStack);
                for (BrewEffectInstance brewEffectInstance : list) {
                    brewEffectInstance.getEffect().applyBlockEffect(livingEntity.level(), target.blockPosition(), livingEntity, brewEffectInstance.getDuration(), brewEffectInstance.getAmplifier(), BrewUtils.getAreaOfEffect(itemStack));
                }
            }
        }
    }

    public static void onHitBlock(LivingEntity livingEntity, ItemStack itemStack, BlockPos blockPos, Direction direction) {
        if (!livingEntity.level().isClientSide()) {
            if (!isGas(itemStack)) {
                                List<BrewEffectInstance> list = BrewUtils.getBrewEffects(itemStack);
                boolean flag = BrewPotionData.hasWaterBase(itemStack) && list.isEmpty();
                BlockPos blockpos1 = blockPos.relative(direction);
                if (flag) {
                    dowseFire(livingEntity, blockpos1);
                    dowseFire(livingEntity, blockpos1.relative(direction.getOpposite()));

                    for (Direction direction1 : Direction.Plane.HORIZONTAL) {
                        dowseFire(livingEntity, blockpos1.relative(direction1));
                    }
                }
                for (BrewEffectInstance brewEffectInstance : list) {
                    brewEffectInstance.getEffect().applyDirectionalBlockEffect(livingEntity.level(), blockPos, direction, livingEntity, brewEffectInstance.getAmplifier(), BrewUtils.getAreaOfEffect(itemStack));
                    brewEffectInstance.getEffect().applyBlockEffect(livingEntity.level(), blockPos, livingEntity, brewEffectInstance.getDuration(), brewEffectInstance.getAmplifier(), BrewUtils.getAreaOfEffect(itemStack));
                }
            }
        }
    }

    public static AABB makeBoundingBox(double p_20385_, double p_20386_, double p_20387_) {
        float f = 0.25F / 2.0F;
        float f1 = 0.25F;
        return new AABB(p_20385_ - (double)f, p_20386_, p_20387_ - (double)f, p_20385_ + (double)f, p_20386_ + (double)f1, p_20387_ + (double)f);
    }

    public static final Predicate<LivingEntity> WATER_SENSITIVE = LivingEntity::isSensitiveToWater;

    public static void applyWater(LivingEntity livingEntity, ItemStack itemStack, @Nullable Entity target, BlockPos blockPos) {
        int area = BrewUtils.getAreaOfEffect(itemStack) + 4;
        int areaSqr = Mth.square(area);
        Vec3 vec3 = Vec3.atCenterOf(blockPos);
        if (target != null){
            vec3 = target.position();
        }
        AABB aabb = makeBoundingBox(vec3.x, vec3.y, vec3.z).inflate(area, area / 2.0D, area);
        List<LivingEntity> list = livingEntity.level().getEntitiesOfClass(LivingEntity.class, aabb, WATER_SENSITIVE);
        if (!list.isEmpty()) {
            for(LivingEntity livingTarget : list) {
                double d0 = vec3.distanceToSqr(livingTarget.position());
                if (d0 < areaSqr && livingTarget.isSensitiveToWater()) {
                    livingTarget.hurt(livingTarget.damageSources().indirectMagic(livingEntity, livingEntity), 1.0F);
                }
            }
        }

        for(Axolotl axolotl : livingEntity.level().getEntitiesOfClass(Axolotl.class, aabb)) {
            axolotl.rehydrate();
        }

    }

    public static void applySplash(LivingEntity livingEntity, ItemStack itemStack, @Nullable Entity target, BlockPos blockPos, List<MobEffectInstance> mobEffectInstances, List<BrewEffectInstance> brewEffectInstances) {
        int area = BrewUtils.getAreaOfEffect(itemStack) + 4;
        int areaSqr = Mth.square(area);
        Vec3 vec3 = Vec3.atCenterOf(blockPos);
        if (target != null){
            vec3 = target.position();
        }
        AABB aabb = makeBoundingBox(vec3.x, vec3.y, vec3.z).inflate(area, area / 2.0D, area);
        List<LivingEntity> list = livingEntity.level().getEntitiesOfClass(LivingEntity.class, aabb);
        if (!list.isEmpty()) {
            for(LivingEntity livingTarget : list) {
                if (livingTarget.isAffectedByPotions()) {
                    double d0 = vec3.distanceToSqr(livingTarget.position());
                    if (d0 < areaSqr) {
                        double d1 = 1.0D - Math.sqrt(d0) / areaSqr;
                        if (livingTarget == target) {
                            d1 = 1.0D;
                        }

                        if (!mobEffectInstances.isEmpty()) {
                            for (MobEffectInstance mobeffectinstance : mobEffectInstances) {
                                MobEffect mobeffect = mobeffectinstance.getEffect().value();
                                if (mobeffect.isInstantaneous()) {
                                    BrewPotionData.applyInstant(mobeffectinstance, livingEntity, livingEntity, livingTarget, d1);
                                } else {
                                    int i = (int) (d1 * (double) mobeffectinstance.getDuration() + 0.5D);
                                    if (i > 20) {
                                        livingTarget.addEffect(new MobEffectInstance(mobeffectinstance.getEffect(), i, mobeffectinstance.getAmplifier(), mobeffectinstance.isAmbient(), mobeffectinstance.isVisible()), livingEntity);
                                    }
                                }
                            }
                        }
                        if (!brewEffectInstances.isEmpty()) {
                            for (BrewEffectInstance brewEffectInstance : brewEffectInstances) {
                                BrewEffect brewEffect = brewEffectInstance.getEffect();
                                if (brewEffect.isInstantenous()) {
                                    brewEffect.applyInstantenousEffect(livingEntity, livingEntity, livingTarget, brewEffectInstance.getAmplifier(), d1);
                                }
                            }
                        }
                    }
                }
            }
        }

    }

    public static void makeAreaOfEffectCloud(LivingEntity livingEntity, ItemStack itemStack, @Nullable Entity target, BlockPos blockPos) {
        int h = BrewUtils.getAreaOfEffect(itemStack);
        float i = BrewUtils.getLingering(itemStack);
        Vec3 vec3 = Vec3.atCenterOf(blockPos);
        if (target != null){
            vec3 = target.position();
        }
        BrewEffectCloud brewEffectCloud = new BrewEffectCloud(livingEntity.level(), vec3.x(), vec3.y(), vec3.z());
        brewEffectCloud.setOwner(livingEntity);

        brewEffectCloud.setRadius(3.0F + h);
        if (i < 0.3) {
            brewEffectCloud.setRadiusOnUse(-(0.5F - Mth.square(i)));
        }
        brewEffectCloud.setWaitTime(10);
        brewEffectCloud.setRadiusPerTick(-brewEffectCloud.getRadius() / (float)brewEffectCloud.getDuration());

        for(MobEffectInstance mobeffectinstance : BrewPotionData.customEffects(itemStack)) {
            brewEffectCloud.addEffect(new MobEffectInstance(mobeffectinstance));
        }

        for(BrewEffectInstance brewEffectInstance : BrewUtils.getCustomEffects(itemStack)) {
            if (brewEffectInstance.getEffect().canLinger()) {
                brewEffectCloud.addBrewEffect(new BrewEffectInstance(brewEffectInstance));
            }
        }

        BrewPotionData.customColor(itemStack).ifPresent(brewEffectCloud::setFixedColor);

        livingEntity.level().addFreshEntity(brewEffectCloud);
    }

    public static void makeBrewGas(LivingEntity livingEntity, ItemStack itemStack, @Nullable Entity target, BlockPos blockPos){
        int h = BrewUtils.getAreaOfEffect(itemStack);
        int i = (int) BrewUtils.getLingering(itemStack);
        if (target != null){
            blockPos = target.blockPosition();
        }
        BrewGas brewGas = new BrewGas(livingEntity.level(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
        brewGas.setGas(BrewPotionData.customEffects(itemStack), BrewUtils.getCustomEffects(itemStack),
                120 * (i + 1), 3 * (h + 1), livingEntity);

        livingEntity.level().addFreshEntity(brewGas);

        if (!livingEntity.level().isClientSide()){
            ModNetwork.sendToALL(new SPlayWorldSoundPacket(blockPos, ModSounds.BREW_GAS.get(), 1.0F, livingEntity.level().getRandom().nextFloat() * 0.1F + 0.9F));
        }
    }

    public static void dowseFire(LivingEntity livingEntity, BlockPos p_150193_) {
        BlockState blockstate = livingEntity.level().getBlockState(p_150193_);
        if (blockstate.is(BlockTags.FIRE)) {
            livingEntity.level().removeBlock(p_150193_, false);
        } else if (AbstractCandleBlock.isLit(blockstate)) {
            AbstractCandleBlock.extinguish((Player)null, blockstate, livingEntity.level(), p_150193_);
        } else if (CampfireBlock.isLitCampfire(blockstate)) {
            livingEntity.level().levelEvent((Player)null, 1009, p_150193_, 0);
            CampfireBlock.douse(livingEntity, livingEntity.level(), p_150193_, blockstate);
            livingEntity.level().setBlockAndUpdate(p_150193_, blockstate.setValue(CampfireBlock.LIT, Boolean.valueOf(false)));
        }

    }
}
