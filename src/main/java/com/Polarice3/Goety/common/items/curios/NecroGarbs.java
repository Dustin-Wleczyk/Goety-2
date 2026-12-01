package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.api.items.INamelessDyeable;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class NecroGarbs extends SingleStackItem implements INamelessDyeable {
    public boolean isNameless;

    public NecroGarbs(boolean isNameless, Properties properties) {
        super(properties.stacksTo(1));
        this.isNameless = isNameless;
    }

    @Override
    public boolean canDye() {
        return this.isNameless;
    }

    public static class NecroCrownItem extends NecroGarbs {
        public NecroCrownItem(boolean isNameless, Properties properties) {
            super(isNameless, properties);
        }

        @Override
        public void curioTick(SlotContext context, ItemStack stack) {
            LivingEntity livingEntity = context.entity();
            Level worldIn = livingEntity.level();
            if (!worldIn.isClientSide()) {
                if (ItemConfig.NecroCrownWeakness.get()) {
                    if (!this.isNameless) {
                        if (CuriosFinder.hasCurio(livingEntity, this)) {
                            if (MobUtil.isInSunlightNoRain(livingEntity)) {
                                livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, false));
                            }
                        }
                    }
                }
            }

            super.curioTick(context, stack);
        }
    }

    public static class NecroCapeItem extends NecroGarbs {
        public NecroCapeItem(boolean isNameless, Properties properties) {
            super(isNameless, properties);
        }

        @Override
        public void curioTick(SlotContext context, ItemStack stack) {
            LivingEntity livingEntity = context.entity();
            Level worldIn = livingEntity.level();
            if (!worldIn.isClientSide()) {
                if (ItemConfig.NecroCapeHunger.get()) {
                    if (!this.isNameless) {
                        if (CuriosFinder.hasCurio(livingEntity, this)) {
                            if (MobUtil.isInSunlightNoRain(livingEntity)) {
                                livingEntity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 2, false, false));
                            }
                        }
                    }
                }
            }

            super.curioTick(context, stack);
        }

        @Override
        public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
            var modifiers = CurioAttributeModifiers.builder();
            if (IronLoaded.IRON_SPELLBOOKS.isLoaded()){
                if (MainConfig.RobesIronResist.get()) {
                    IronAttributes.addModifier(modifiers, IronAttributes.BLOOD_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("491b09e2-380d-49ce-b7e3-7512180c3eb0"), 0.25F, AttributeModifier.Operation.ADD_VALUE));
                }
            }
            return modifiers.build();
        }
    }
}
