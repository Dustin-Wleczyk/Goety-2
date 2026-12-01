package com.Polarice3.Goety.common.items.magic;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.Polarice3.Goety.utils.EntitySaveData;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IPersist;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModKeybindings;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Based on Rat Sack item by @AlexModGuy: <a href="https://github.com/AlexModGuy/Rats/blob/1.20/src/main/java/com/github/alexthe666/rats/server/items/RatSackItem.java">...</a>
 */
public class EsotericTesseract extends Item implements IPersist {
    public static final String SERVANT_PREFIX = "Servant_";
    public static final String SELECTED = "TesseractSelected";
    public static String BIG = "Big";
    public static String LARGE = "Large";
    public static String HUGE = "Huge";

    public EsotericTesseract(Properties properties) {
        super(properties
                .stacksTo(1)
                .fireResistant()
                .durability(ItemConfig.TesseractDurability.get() + 1)
                .repairable(Tags.Items.ENDER_PEARLS)
                .rarity(Rarity.RARE));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return this.isDamaged(stack);
    }

    public int getBarColor(ItemStack stack) {
        if (this.isBroken(stack)) {
            return 0x800000;
        }
        return super.getBarColor(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack){
        if (this.isBroken(stack)) {
            return 13;
        }
        return super.getBarWidth(stack);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<ItemStack> onBroken) {
        if (stack.getDamageValue() + amount >= stack.getMaxDamage()) {
            if (stack.getDamageValue() != stack.getMaxDamage() - 1) {
                stack.setDamageValue(stack.getMaxDamage() - 1);
                onBroken.accept(stack);
            }
            return 0;
        }
        return super.damageItem(stack, amount, entity, onBroken);
    }

    public static boolean isSmall(Mob mob) {
        return mob.getType().builtInRegistryHolder().is(ModTags.EntityTypes.TESSERACT_SMALL);
    }

    public static boolean isMedium(Mob mob) {
        return mob.getType().builtInRegistryHolder().is(ModTags.EntityTypes.TESSERACT_MEDIUM);
    }

    public static boolean isLarge(Mob mob) {
        return mob.getType().builtInRegistryHolder().is(ModTags.EntityTypes.TESSERACT_LARGE);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        if (target instanceof Mob mob && mob.isAlive() && mob instanceof OwnableEntity owned && owned.getOwner() == player && mob.canUsePortal(false)) {
            if (stack.getItem() == this && this.isNotBroken(stack)) {
                if (!player.level().isClientSide()) {
                    if (getServantsInTesseract(stack) < ItemConfig.TesseractCapacity.get()) {
                        boolean flag = true;
                        if (isLarge(mob)) {
                            if (getServantsInTesseract(stack) > 0) {
                                flag = false;
                            }
                        } else if (isMedium(mob)) {
                            if (getServantsInTesseract(stack) > ItemConfig.TesseractCapacity.get() - 4) {
                                flag = false;
                            }
                        } else if (isSmall(mob)) {
                            if (getServantsInTesseract(stack) > ItemConfig.TesseractCapacity.get() - 2) {
                                flag = false;
                            }
                        }
                        if (flag) {
                            if (!putServantIntoTesseract(stack, mob, getServantsInTesseract(stack) + 1)) {
                                return true;
                            }
                            player.playSound(SoundEvents.BOTTLE_FILL_DRAGONBREATH, 1.0F, 0.75F);
                            ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.BOTTLE_FILL_DRAGONBREATH, 1.0F, 0.75F));
                            mob.discard();
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public void onUseTick(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count) {
        super.onUseTick(worldIn, livingEntityIn, stack, count);
        if (!worldIn.isClientSide()) {
            if (stack.is(this)) {
                if (getServantsInTesseract(stack) > 0) {
                    int time = this.getUseDuration(stack, livingEntityIn) - count;
                    if (time > 0 && time % 20 == 0) {
                        int servantCount = ejectSingleServant(stack, worldIn, livingEntityIn.blockPosition());
                        if (servantCount > 0) {
                            worldIn.playSound(null, livingEntityIn.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, livingEntityIn.getSoundSource(), 1.0F, 1.0F);
                            ItemHelper.hurtAndBreak(stack, servantCount, livingEntityIn);
                        }
                    }
                } else {
                    livingEntityIn.stopUsingItem();
                }
            }
        }
    }

    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        if (getServantsInTesseract(itemstack) > 0) {
            playerIn.startUsingItem(handIn);
            return InteractionResult.CONSUME;
        }
        return super.use(worldIn, playerIn, handIn);
    }

    public static List<String> getServantKeys(ItemStack stack) {
        return getServantKeys(readData(stack));
    }

    private static List<String> getServantKeys(CompoundTag tag) {
        List<String> keys = new ArrayList<>();
        for (String key : tag.keySet()) {
            if (key.startsWith(SERVANT_PREFIX) && tag.getCompound(key).isPresent()) {
                keys.add(key);
            }
        }
        keys.sort(Comparator.comparingInt(EsotericTesseract::servantIndex));
        return keys;
    }

    private static int servantIndex(String key) {
        try {
            return Integer.parseInt(key.substring(SERVANT_PREFIX.length()));
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    @Nullable
    public static String getNextServantKey(ItemStack stack) {
        CompoundTag tag = readData(stack);
        List<String> keys = getServantKeys(tag);
        if (keys.isEmpty()) {
            return null;
        }
        String selected = tag.getStringOr(SELECTED, "");
        return keys.contains(selected) ? selected : keys.get(0);
    }

    public static boolean selectServant(ItemStack stack, String key) {
        if (!getServantKeys(stack).contains(key)) {
            return false;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putString(SELECTED, key));
        return true;
    }

    public static ItemStack getHeldTesseract(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof EsotericTesseract) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static CompoundTag readData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static boolean putServantIntoTesseract(ItemStack tesseract, Mob mob, int count) {
        Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (type == null) {
            return false;
        }
        CompoundTag servant = new CompoundTag();
        servant.putString("ServantType", type.toString());
        if (mob.isPermanentlyInvulnerable()) {
            servant.putBoolean("Invulnerable", true);
        }
        if (mob.isSilent()) {
            servant.putBoolean("Silent", true);
        }
        if (mob.isNoGravity()) {
            servant.putBoolean("NoGravity", true);
        }
        if (!mob.entityTags().isEmpty()) {
            ListTag tags = new ListTag();
            mob.entityTags().forEach(tag -> tags.add(StringTag.valueOf(tag)));
            servant.put("Tags", tags);
        }
        if (!mob.getPersistentData().isEmpty()) {
            servant.put("ForgeData", mob.getPersistentData().copy());
        }
        EntitySaveData.saveAttachments(mob, servant);
        EntitySaveData.saveAdditional(mob, servant);
        if (mob.hasCustomName()) {
            servant.store("CustomName", ComponentSerialization.CODEC,
                    mob.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), mob.getCustomName());
        }
        if (isLarge(mob)) {
            servant.putBoolean(HUGE, true);
        } else if (isMedium(mob)) {
            servant.putBoolean(LARGE, true);
        } else if (isSmall(mob)) {
            servant.putBoolean(BIG, true);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, tesseract, data -> {
            int index = count;
            while (data.contains(SERVANT_PREFIX + index)) {
                index++;
            }
            data.put(SERVANT_PREFIX + index, servant);
        });
        return true;
    }

    public static int getServantsInTesseract(ItemStack stack) {
        CompoundTag tag = readData(stack);
        return getServantKeys(tag).stream().mapToInt(key -> servantWeight(tag.getCompoundOrEmpty(key))).sum();
    }

    private static int servantWeight(CompoundTag servant) {
        if (servant.contains(HUGE)) {
            return ItemConfig.TesseractCapacity.get();
        }
        if (servant.contains(LARGE)) {
            return 4;
        }
        return servant.contains(BIG) ? 2 : 1;
    }

    public static int ejectSingleServant(ItemStack stack, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        String key = getNextServantKey(stack);
        if (key == null) {
            return 0;
        }
        CompoundTag servant = readData(stack).getCompoundOrEmpty(key);
        Mob mob = restoreServant(serverLevel, servant);
        if (mob == null || !spawnServant(serverLevel, mob, BlockFinder.SummonRadius(pos, mob, serverLevel, 4))) {
            return 0;
        }
        ServerParticleUtil.addParticlesAroundMiddleSelf(serverLevel, ParticleTypes.PORTAL, mob);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
            data.remove(key);
            data.remove(SELECTED);
        });
        return servantWeight(servant);
    }

    public static int ejectAllServants(ItemStack stack, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        CompoundTag tag = readData(stack);
        List<String> released = new ArrayList<>();
        for (String key : getServantKeys(tag)) {
            Mob mob = restoreServant(serverLevel, tag.getCompoundOrEmpty(key));
            if (mob == null) {
                continue;
            }
            BlockPos spawnPos = released.isEmpty() ? pos : BlockFinder.SummonRadius(pos, mob, serverLevel, 3);
            if (spawnServant(serverLevel, mob, spawnPos)) {
                released.add(key);
            }
        }
        if (!released.isEmpty()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
                released.forEach(data::remove);
                if (released.contains(data.getStringOr(SELECTED, ""))) {
                    data.remove(SELECTED);
                }
            });
        }
        return released.size();
    }

    @Nullable
    private static Mob restoreServant(ServerLevel level, CompoundTag tag) {
        Identifier id = Identifier.tryParse(tag.getStringOr("ServantType", ""));
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        if (type == null || !(type.create(level, EntitySpawnReason.MOB_SUMMONED) instanceof Mob mob)
                || !(mob instanceof OwnableEntity)) {
            return null;
        }
        tag.getBoolean("Invulnerable").ifPresent(mob::setPermanentlyInvulnerable);
        tag.getBoolean("Silent").ifPresent(mob::setSilent);
        tag.getBoolean("NoGravity").ifPresent(mob::setNoGravity);
        tag.getList("Tags").ifPresent(tags -> {
            mob.entityTags().clear();
            for (int i = 0; i < Math.min(tags.size(), 1024); i++) {
                tags.getString(i).ifPresent(mob::addTag);
            }
        });
        tag.getCompound("ForgeData").ifPresent(mob.getPersistentData()::merge);
        EntitySaveData.loadAttachments(mob, tag);
        EntitySaveData.loadAdditional(mob, tag);
        Component name = readServantName(tag, level.registryAccess());
        if (name != null) {
            mob.setCustomName(name);
        }
        return mob;
    }

    @Nullable
    private static Component readServantName(CompoundTag servant, @Nullable net.minecraft.core.HolderLookup.Provider registries) {
        String old = servant.getStringOr("CustomName", "");
        if (old.startsWith("{") || old.startsWith("[") || old.startsWith("\"")) {
            try {
                var ops = registries == null ? JsonOps.INSTANCE : registries.createSerializationContext(JsonOps.INSTANCE);
                var decoded = ComponentSerialization.CODEC.parse(ops, JsonParser.parseString(old)).result();
                if (decoded.isPresent()) {
                    return decoded.get();
                }
            } catch (com.google.gson.JsonParseException ignored) {
                // Accept a native literal name that starts with punctuation.
            }
        }
        return servant.read("CustomName", ComponentSerialization.CODEC,
                registries == null ? net.minecraft.nbt.NbtOps.INSTANCE : registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE))
                .orElse(null);
    }

    private static boolean spawnServant(ServerLevel level, Mob servant, BlockPos pos) {
        servant.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        if (!level.addFreshEntity(servant)) {
            return false;
        }
        if (servant instanceof IServant owned) {
            owned.setFollowing();
        }
        return true;
    }

    @Override
    public void onDestroyed(ItemEntity entity, DamageSource source) {
        ItemStack stack = entity.getItem();
        if (getServantsInTesseract(stack) > 0) {
            ejectAllServants(stack, entity.level(), entity.blockPosition());
            entity.level().playSound(null, entity.blockPosition(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        CompoundTag data = readData(stack);
        List<String> keys = getServantKeys(data);
        int servantCount = 0;
        List<String> servantNames = new ArrayList<>();
        for (String key : keys) {
            CompoundTag servant = data.getCompoundOrEmpty(key);
            servantCount += servantWeight(servant);
            Component name = readServantName(servant, context.registries());
            if (name != null) {
                servantNames.add(name.getString());
            } else {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE
                        .getOptional(Identifier.tryParse(servant.getStringOr("ServantType", ""))).orElse(null);
                servantNames.add((type == null ? Component.translatable("info.goety.servant") : type.getDescription()).getString());
            }
        }
        if (this.isBroken(stack)) {
            tooltip.accept(Component.translatable("info.goety.armor.broken").withStyle(ChatFormatting.DARK_RED));
        }
        if (servantCount <= 0) {
            tooltip.accept(Component.translatable("info.goety.tesseract").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.accept(Component.translatable("info.goety.tesseract.empty").withStyle(ChatFormatting.BLUE));
        } else {
            tooltip.accept(Component.translatable("info.goety.tesseract.unleash").withStyle(ChatFormatting.DARK_PURPLE));
            if (ModKeybindings.wandCircle() != null) {
                tooltip.accept(Component.translatable("info.goety.tesseract.switch", ModKeybindings.wandCircle().getTranslatedKeyMessage()).withStyle(ChatFormatting.BLUE));
            }
        }
        tooltip.accept(Component.translatable("info.goety.tesseract.contains", servantCount, ItemConfig.TesseractCapacity.get()).withStyle(ChatFormatting.GRAY));
        if (!servantNames.isEmpty()) {
            for (int i = 0; i < servantNames.size(); i++) {
                if (i < 3) {
                    tooltip.accept(Component.literal(servantNames.get(i)).withStyle(ChatFormatting.GRAY));
                } else {
                    break;
                }
            }
            if (servantNames.size() > 3) {
                tooltip.accept(Component.translatable("info.goety.tesseract.more", servantNames.size() - 3).withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
