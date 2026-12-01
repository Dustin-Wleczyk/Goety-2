package com.Polarice3.Goety.mixin;

import net.minecraft.world.phys.Vec3;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.capabilities.soulenergy.SEProvider;
import com.Polarice3.Goety.common.capabilities.lichdom.LichProvider;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.LichdomHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {

    public PlayerMixin(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void goetyLoadLegacySoulEnergy(ValueInput input, CallbackInfo callback) {
        Player player = (Player) (Object) this;
        SEProvider.loadLegacy(player, input);
        LichProvider.loadLegacy(player, input);
    }

    @Inject(at = @At("HEAD"), method = "interactOn", cancellable = true)
    public void goetyInteractOn(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = (Player) (Object) this;
        ItemStack itemstack = player.getItemInHand(hand);
        Item item = itemstack.getItem();
        if (entity instanceof LivingEntity livingEntity) {
            if (livingEntity instanceof AbstractVillager || livingEntity instanceof AbstractHorse) {
                if (item.builtInRegistryHolder().key().identifier().getNamespace().equals(Goety.MOD_ID)) {
                    InteractionResult result = itemstack.interactLivingEntity(player, livingEntity, hand);
                    if (result.consumesAction()) {
                        cir.setReturnValue(result);
                    }
                }
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", cancellable = true)
    public void goetyLichStep(BlockPos p_282121_, BlockState p_282194_, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (LichdomHelper.isLich(player) && LichdomHelper.isInLichMode(player)) {
            if (!this.isInWater()) {
                SoundEvent soundEvent = ModSounds.LICH_FLY.get();
                if (LichdomHelper.hasLegs(player)) {
                    soundEvent = ModSounds.NECROMANCER_STEP.get();
                }
                this.playSound(soundEvent, 0.15F, 1.0F);
                ci.cancel();
            }
        }
    }
}
