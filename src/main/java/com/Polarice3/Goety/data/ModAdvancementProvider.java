package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModAdvancementProvider extends AdvancementSubProvider {
    public ModAdvancementProvider(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        Advancement.Builder advancement = Advancement.Builder.advancement()
                .parent(Goety.location("goety/craft_empty_focus"))
                .display(ModItems.FOCUS_PACK.get(),
                        Component.translatable("advancements.goety.craft_all_focus.title"),
                        Component.translatable("advancements.goety.craft_all_focus.description"),
                        AdvancementType.CHALLENGE, true, true, false)
                .rewards(AdvancementRewards.Builder.experience(100));
        ModItems.ITEMS.getEntries().stream().map(DeferredHolder::get).forEach(item -> {
            if (item instanceof MagicFocus) {
                advancement.addCriterion(item.getDescriptionId(), InventoryChangeTrigger.TriggerInstance.hasItems(item));
            }
        });
        advancement.save(this.output, "goety:goety/craft_all_focus");
    }
}
