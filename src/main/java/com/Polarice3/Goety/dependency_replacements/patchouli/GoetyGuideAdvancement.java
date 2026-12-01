package com.Polarice3.Goety.dependency_replacements.patchouli;

import com.Polarice3.Goety.Goety;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.data.BookConditionType;
import com.klikli_dev.modonomicon.registry.BookConditionTypeRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

final class GoetyGuideAdvancement extends BookCondition {
    private static BookConditionType<GoetyGuideAdvancement> type;
    private final Identifier advancement;

    private GoetyGuideAdvancement(Identifier advancement) {
        super(null);
        this.advancement = advancement;
    }

    static void register() {
        var codec = Identifier.CODEC.fieldOf("advancement").xmap(GoetyGuideAdvancement::new, rule -> rule.advancement);
        type = BookConditionTypeRegistry.register(Goety.location("guide_advancement"), codec,
                ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
    }

    @Override
    public BookConditionType<?> type() {
        return type;
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            var holder = serverPlayer.level().getServer().getAdvancements().get(this.advancement);
            return holder != null && serverPlayer.getAdvancements().getOrStartProgress(holder).isDone();
        }
        return player != null && GoetyGuideClientSetup.hasAdvancement(this.advancement);
    }
}
