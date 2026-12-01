package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.INamelessDyeable;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.items.FlameCaptureItem;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.common.items.curios.EternalCauldronItem;
import com.Polarice3.Goety.common.items.curios.OminousCharmItem;
import com.Polarice3.Goety.common.items.magic.CallFocus;
import com.Polarice3.Goety.common.items.magic.CommandHorn;
import com.Polarice3.Goety.common.items.magic.EsotericTesseract;
import com.Polarice3.Goety.common.items.magic.InfernalTome;
import com.Polarice3.Goety.common.items.magic.RecallFocus;
import com.Polarice3.Goety.common.items.magic.TaglockKit;
import com.Polarice3.Goety.common.items.magic.TotemOfSouls;
import com.Polarice3.Goety.common.items.magic.TransferScroll;
import com.Polarice3.Goety.common.items.magic.TroopFocus;
import com.Polarice3.Goety.common.items.revive.SoulJar;
import com.Polarice3.Goety.utils.BrewPotionData;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

import java.util.Locale;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyItemModelProperties {
    private GoetyItemModelProperties() {
    }

    @SubscribeEvent
    public static void registerRanges(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(id("item_state"), Range.CODEC);
    }

    @SubscribeEvent
    public static void registerTints(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(id("brew"), BrewTint.CODEC);
        event.register(id("nameless_dye"), NamelessDyeTint.CODEC);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Goety.MOD_ID, path);
    }

    private static float flag(boolean state) {
        return state ? 1 : 0;
    }

    private enum State implements StringRepresentable {
        TOTEM_SOULS, TOTEM_ACTIVATED, FLAME_CAPTURED, SOUL_JAR_TYPE, TAGLOCK_TAGGED,
        WAYSTONE_STORED, SCROLL_SIGNED, CALL_ACTIVE, TROOP_ACTIVE, RECALL_ACTIVE, TOME_ACTIVE,
        CHARM_ACTIVE, HORN_MODE, TESSERACT_ACTIVE, CAULDRON_FILLED, NAMELESS_COLORED;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private record Range(State state) implements RangeSelectItemModelProperty {
        private static final MapCodec<Range> CODEC = StringRepresentable.fromEnum(State::values)
                .fieldOf("state").xmap(Range::new, Range::state);

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return switch (state) {
                case TOTEM_SOULS -> (float) ITotem.currentSouls(stack) / ITotem.maximumSouls(stack);
                case TOTEM_ACTIVATED -> flag(TotemOfSouls.isActivated(stack));
                case FLAME_CAPTURED -> flag(FlameCaptureItem.hasEntity(stack));
                case SOUL_JAR_TYPE -> soulJarType(stack);
                case TAGLOCK_TAGGED -> flag(TaglockKit.hasEntity(stack));
                case WAYSTONE_STORED -> flag(WaystoneItem.hasBlock(stack));
                case SCROLL_SIGNED -> flag(TransferScroll.hasSummon(stack));
                case CALL_ACTIVE -> flag(CallFocus.hasSummon(stack));
                case TROOP_ACTIVE -> flag(TroopFocus.hasSummonType(stack));
                case RECALL_ACTIVE -> flag(RecallFocus.hasRecall(stack));
                case TOME_ACTIVE -> {
                    LivingEntity living = owner == null ? null : owner.asLivingEntity();
                    yield flag(living != null && living.isUsingItem()
                            && (living.getUseItem() == stack || InfernalTome.isChanting(stack)));
                }
                case CHARM_ACTIVE -> flag(OminousCharmItem.hasOmen(stack));
                case HORN_MODE -> hornMode(stack);
                case TESSERACT_ACTIVE -> flag(EsotericTesseract.getServantsInTesseract(stack) > 0);
                case CAULDRON_FILLED -> flag(!EternalCauldronItem.getBottle(stack).isEmpty());
                case NAMELESS_COLORED -> flag(stack.getItem() instanceof INamelessDyeable item && item.hasCustomColor(stack));
            };
        }

        @Override
        public MapCodec<Range> type() {
            return CODEC;
        }
    }

    private static int soulJarType(ItemStack stack) {
        if (SoulJar.isDrowned(stack)) return 1;
        if (SoulJar.isWither(stack)) return 2;
        if (SoulJar.isCairn(stack)) return 3;
        if (SoulJar.isMossy(stack)) return 4;
        return 0;
    }

    private static int hornMode(ItemStack stack) {
        if (CommandHorn.isWander(stack)) return 1;
        if (CommandHorn.isStandBy(stack)) return 2;
        if (CommandHorn.isGuard(stack)) return 3;
        if (CommandHorn.isFollow(stack)) return 4;
        return 0;
    }

    private record BrewTint() implements ItemTintSource {
        private static final MapCodec<BrewTint> CODEC = MapCodec.unit(BrewTint::new);

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
            return ARGB.opaque(BrewPotionData.color(stack));
        }

        @Override
        public MapCodec<BrewTint> type() {
            return CODEC;
        }
    }

    private record NamelessDyeTint() implements ItemTintSource {
        private static final MapCodec<NamelessDyeTint> CODEC = MapCodec.unit(NamelessDyeTint::new);

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
            return stack.getItem() instanceof INamelessDyeable item && item.hasCustomColor(stack)
                    ? ARGB.opaque(item.getColor(stack)) : -1;
        }

        @Override
        public MapCodec<NamelessDyeTint> type() {
            return CODEC;
        }
    }
}
