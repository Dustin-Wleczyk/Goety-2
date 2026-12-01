package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import com.Polarice3.Goety.utils.EffectsUtil;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.WartlingEggItem;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WarlockGarmentItem extends SingleStackItem{

    public WarlockGarmentItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        var entityIn = context.entity();
        Level worldIn = entityIn.level();
        if (!worldIn.isClientSide()) {
            if (entityIn instanceof Player player) {
                if (CuriosFinder.hasCurio(player, this)) {
                    if (player.tickCount % 60 == 0) {
                        if (!ItemHelper.findItem(player, ModItems.WARTFUL_EGG.get()).isEmpty()) {
                            ItemStack itemStack = ItemHelper.findItem(player, ModItems.WARTFUL_EGG.get());
                            player.getActiveEffects().stream().filter(mobEffect -> mobEffect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && EffectsUtil.isCurable(mobEffect.getEffect())).findFirst().ifPresent(effect -> {
                                WartlingEggItem.warlockUse(worldIn, player, itemStack);
                            });
                        }
                    }
                }
            }
        }
        super.curioTick(context, stack);
    }
}
