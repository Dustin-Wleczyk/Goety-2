package com.Polarice3.Goety.dependency_replacements.patchouli;

import com.Polarice3.Goety.Goety;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyGuideClientSetup {
    private GoetyGuideClientSetup() {
    }

    public static boolean hasAdvancement(Identifier id) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return false;
        }
        var advancements = connection.getAdvancements();
        var holder = advancements.get(id);
        var progress = holder == null ? null : advancements.progress().get(holder);
        return progress != null && progress.isDone();
    }

    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        if (GoetyGuideIntegration.isLoaded()) {
            event.enqueueWork(() -> GoetyGuideRecipeRenderer.register());
        }
    }
}
