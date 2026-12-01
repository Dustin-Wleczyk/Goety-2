package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.utils.NoKnockBackDamageSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @ModifyVariable(
            method = "hurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/boss/enderdragon/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"), argsOnly = true
    )
    private DamageSource goety$allowSpellDamage(DamageSource source) {
        if (SpellConfig.SpellDamageEnderDragon.get() && source instanceof NoKnockBackDamageSource && source.getEntity() != null) {
            return new DamageSource(source.typeHolder(), source.getDirectEntity(), source.getEntity());
        }
        return source;
    }
}
