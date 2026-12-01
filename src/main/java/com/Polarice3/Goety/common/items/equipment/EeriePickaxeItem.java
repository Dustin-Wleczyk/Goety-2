package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jetbrains.annotations.Nullable;


@EventBusSubscriber(modid = Goety.MOD_ID)
public class EeriePickaxeItem extends Item {
    private static final ResourceKey<Enchantment> SIPHON = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath("vanillatweaks", "siphon"));
    private static final AttributeModifier REACH = new AttributeModifier(
            Identifier.withDefaultNamespace("36907ccf-728b-4ae4-abf1-eaf3283838b5"), 3, AttributeModifier.Operation.ADD_VALUE);

    public EeriePickaxeItem(Properties properties) {
        super(properties.pickaxe(ModTiers.SPECIAL.material(), 1, -2.8F).rarity(Rarity.UNCOMMON));
    }

    @SubscribeEvent
    public static void addReachModifier(ItemAttributeModifierEvent event) {
        if (event.getItemStack().getItem() instanceof EeriePickaxeItem) {
            event.addModifier(Attributes.BLOCK_INTERACTION_RANGE, REACH, EquipmentSlotGroup.MAINHAND);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, @Nullable EquipmentSlot slot) {
        if (entityIn instanceof Player player) {
            if (slot == EquipmentSlot.MAINHAND) {
                if (worldIn.getRandom().nextFloat() <= 7.5E-4F){
                    int i = 17;
                    BlockPos blockpos = BlockPos.containing(player.getX() + (double)worldIn.getRandom().nextInt(i) - (double)8, player.getEyeY() + (double)worldIn.getRandom().nextInt(i) - (double)8, player.getZ() + (double)worldIn.getRandom().nextInt(i) - (double)8);
                    double d0 = (double)blockpos.getX() + 0.5D;
                    double d1 = (double)blockpos.getY() + 0.5D;
                    double d2 = (double)blockpos.getZ() + 0.5D;
                    double d3 = d0 - player.getX();
                    double d4 = d1 - player.getEyeY();
                    double d5 = d2 - player.getZ();
                    double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                    double d7 = d6 + 2.0D;
                    BlockPos blockPos = BlockPos.containing(player.getX() + d3 / d6 * d7, player.getEyeY() + d4 / d6 * d7, player.getZ() + d5 / d6 * d7);
                    SoundEvent soundEvent = SoundEvents.AMBIENT_CAVE.value();
                    if (worldIn.getRandom().nextFloat() <= 0.01F){
                        soundEvent = SoundEvents.GOAT_SCREAMING_AMBIENT;
                    } else if (worldIn.getRandom().nextFloat() <= 0.05F){
                        soundEvent = SoundEvents.WARDEN_NEARBY_CLOSE;
                    } else if (worldIn.getRandom().nextFloat() <= 0.15F){
                        soundEvent = SoundEvents.SCULK_SHRIEKER_SHRIEK;
                    } else if (worldIn.getRandom().nextFloat() <= 0.25F){
                        soundEvent = SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value();
                        if (worldIn.getRandom().nextBoolean()) {
                            if (!worldIn.dimensionType().hasSkyLight() || player.getY() >= worldIn.getSeaLevel() && worldIn.canSeeSky(blockpos)) {
                                soundEvent = SoundEvents.PHANTOM_FLAP;
                            }
                        }
                    }
                    worldIn.playSound(null, blockPos, soundEvent, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
                if (!MobUtil.isShifting(player)){
                    for (Entity entity : worldIn.getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(10.0F))){
                        if (entity instanceof ExperienceOrb experienceOrb){
                            experienceOrb.playerTouch(player);
                        }
                    }
                }
            }
        }
        super.inventoryTick(stack, worldIn, entityIn, slot);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && slotChanged;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(SIPHON) && super.isPrimaryItemFor(stack, enchantment);
    }
}
