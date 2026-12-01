package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record EntityEffectsRenderState(int freezeLevel, int shields, boolean enchanted, boolean soulArmor,
                                       boolean soulShield, boolean spellShield, boolean soulBurn, boolean hidePlayer) {
    public static final ContextKey<EntityEffectsRenderState> KEY = new ContextKey<>(Goety.location("entity_effect_layers"));

    public static void extract(LivingEntity entity, LivingEntityRenderState state) {
        boolean player = entity instanceof Player;
        boolean soulShield = player && MobUtil.starAmuletActive(entity);
        var effects = new EntityEffectsRenderState(
                MiscCapHelper.freezeLevel(entity),
                MiscCapHelper.getShields(entity),
                MiscCapHelper.getEnchanter(entity) != null,
                player && entity.hasEffect(GoetyEffects.SOUL_ARMOR) && entity.hurtTime > 0,
                soulShield, player && !soulShield && MobUtil.isSpellCasting(entity) && CuriosFinder.hasCurio(entity, ModItems.GRAND_ROBE.get()),
                player && entity.hasEffect(GoetyEffects.SOUL_BURN),
                player && (entity.hasEffect(GoetyEffects.SHADOW_WALK) || entity.isInvisible() && CuriosFinder.hasIllusionRobe(entity)));
        state.setRenderData(KEY, effects);
    }
}
