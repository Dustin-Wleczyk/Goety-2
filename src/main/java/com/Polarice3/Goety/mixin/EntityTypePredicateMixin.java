package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityTypePredicate.class)
abstract class EntityTypePredicateMixin {
    @Inject(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z",
            at = @At("HEAD"), cancellable = true)
    private void goety$matchesLich(Entity entity, ServerLevel level, @Nullable Vec3 position,
                                   CallbackInfoReturnable<Boolean> cir) {
        if (!LichdomHelper.isLich(entity)) {
            return;
        }
        EntityTypePredicate predicate = (EntityTypePredicate) (Object) this;
        if (predicate.types().unwrapKey().filter(tag -> tag.equals(EntityTypeTags.UNDEAD)
                || tag.equals(EntityTypeTags.SENSITIVE_TO_SMITE)).isPresent()) {
            cir.setReturnValue(true);
        }
    }
}
