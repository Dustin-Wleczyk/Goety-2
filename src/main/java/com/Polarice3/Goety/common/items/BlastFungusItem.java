package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.entities.projectiles.BlastFungus;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class BlastFungusItem extends Item implements ProjectileItem {
    public BlastFungusItem(Properties properties) {
        super(properties);
    }

    @Override
    public BlastFungus asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return new BlastFungus(position.x(), position.y(), position.z(), level);
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        int random = Mth.nextInt(level.getRandom(), Math.min(6, itemstack.getCount()), Math.min(10, itemstack.getCount()));
        int used = random;
        for (int i = 0; i < random; ++i) {
            MobUtil.throwBlastFungus(player, level);
            if (CuriosFinder.hasWarlockRobe(player)){
                if (level.getRandom().nextFloat() <= 0.1F){
                    used -= 1;
                }
            }
        }
        if (!player.isSilent()) {
            level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), ModSounds.BLAST_FUNGUS_THROW.get(), player.getSoundSource(), 2.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
        }
        player.getCooldowns().addCooldown(itemstack, MathHelper.secondsToTicks(random));
        itemstack.shrink(used);
        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
    }

}
