package com.Polarice3.Goety.common.entities.hostile;

import com.Polarice3.Goety.utils.LegacySaveData;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import com.Polarice3.Goety.api.entities.GoetyMobLoot;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.common.entities.neutral.IRavager;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.RavagerArmorItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.UUID;

public class ArmoredRavager extends Ravager implements IRavager, GoetyMobLoot {
    private static final Identifier ARMOR_MODIFIER_ID = Identifier.withDefaultNamespace("d404309f-25d3-4837-8828-e2b7b0ea79fd");
    
    public ArmoredRavager(EntityType<? extends Ravager> p_33325_, Level p_33326_) {
        super(p_33325_, p_33326_);
        this.xpReward = 40;
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag p_33353_ = new CompoundTag();
        ItemStack itemStack = this.getItemBySlot(EquipmentSlot.CHEST);
        if(!itemStack.isEmpty()) {
            saveOutput.store("ArmorItem", ItemStack.CODEC, itemStack);
        }
        saveOutput.store(p_33353_);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag p_33344_ = EntitySaveData.read(saveInput);
        ItemStack armorItem = LegacySaveData.readItem(saveInput, "ArmorItem");
        if(!armorItem.isEmpty()) {
            this.setArmorEquipment(armorItem);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getArmor().isEmpty()){
            MobUtil.convertMob(this, EntityTypes.RAVAGER, false);
        }
    }

    public ItemStack getArmor() {
        return this.getItemBySlot(EquipmentSlot.CHEST);
    }

    public void setArmor(ItemStack p_30733_) {
        this.setItemSlot(EquipmentSlot.CHEST, p_30733_);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    public void setArmorEquipment(ItemStack armor) {
        if (!this.level().isClientSide()) {
            this.setItemSlot(EquipmentSlot.CHEST, armor);
            this.setDropChance(EquipmentSlot.CHEST, 0.0F);
            this.updateArmor();
        }
    }

    public void updateArmor(){
        AttributeInstance attribute = this.getAttribute(Attributes.ARMOR);
        if (attribute != null) {
            attribute.removeModifier(ARMOR_MODIFIER_ID);
            if (this.isArmor(this.getArmor())) {
                int i = ((RavagerArmorItem) this.getArmor().getItem()).getProtection();
                if (i != 0) {
                    attribute.addTransientModifier(new AttributeModifier(ARMOR_MODIFIER_ID, (double) i, AttributeModifier.Operation.ADD_VALUE));
                }
            }
        }
    }

    public boolean isArmor(ItemStack p_30731_) {
        return p_30731_.getItem() instanceof RavagerArmorItem;
    }

    public int getAttackTick() {
        return super.getAttackTick();
    }

    public int getStunnedTick() {
        return super.getStunnedTick();
    }

    public int getRoarTick() {
        return super.getRoarTick();
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, EntitySpawnReason pReason, @Nullable SpawnGroupData pSpawnData) {
        pSpawnData = super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
        int i = pLevel.getLevel().getRandom().nextInt(2);
        float f = pLevel.getLevel().getDifficulty() == Difficulty.HARD ? 0.75F : 0.45F;
        if (pLevel.getLevel().getRandom().nextFloat() < f) {
            ++i;
        }

        if (pLevel.getLevel().getRandom().nextFloat() < f) {
            ++i;
        }

        if (pLevel.getLevel().getRandom().nextFloat() < f) {
            ++i;
        }

        Item item = ArmoredRavager.getEquipmentForSlot(i);
        if (item != null) {
            this.setArmorEquipment(new ItemStack(item));
        }
        return pSpawnData;
    }

    @Override
    public Optional<ResourceKey<LootTable>> goety$getDefaultLootTable() {
        return EntityTypes.RAVAGER.getDefaultLootTable();
    }

    @Nullable
    public static Item getEquipmentForSlot(int p_21414_) {
        if (p_21414_ < 3) {
            return ModItems.IRON_RAVAGER_ARMOR.get();
        } else if (p_21414_ == 3) {
            return ModItems.GOLD_RAVAGER_ARMOR.get();
        } else if (p_21414_ == 4) {
            return ModItems.DIAMOND_RAVAGER_ARMOR.get();
        }
        return null;
    }
}
