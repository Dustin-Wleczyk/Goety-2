package com.Polarice3.Goety.dependency_replacements.patchouli;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.compat.ICompatable;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.registry.DataComponentRegistry;
import com.klikli_dev.modonomicon.registry.ItemRegistry;
import com.klikli_dev.modonomicon.registry.PredicateRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public final class GoetyGuideIntegration implements ICompatable {
    public static final Identifier BLACK_BOOK = Goety.location("black_book");
    public static final Identifier WITCHES_BREW = Goety.location("witches_brew");

    @Override
    public void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            GoetyGuideRecipePage.register();
            GoetyGuideAdvancement.register();
            PredicateRegistry.register(Goety.location("bricks"), (level, pos, state) -> {
                var block = state.getBlock();
                return BuiltInRegistries.BLOCK.getKey(block).toString().contains("bricks")
                        && !(block instanceof SlabBlock) && !(block instanceof StairBlock) && !(block instanceof WallBlock);
            });
            PredicateRegistry.register(Goety.location("deepslate"), (level, pos, state) ->
                    BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().contains("deepslate") && state.isSolid());
        });
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded("modonomicon");
    }

    public static ItemStack bookStack(Identifier id) {
        if (!isLoaded() || BookDataManager.get().getBook(id) == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(ItemRegistry.MODONOMICON.get());
        stack.set(DataComponentRegistry.BOOK_ID.get(), id);
        stack.set(DataComponents.ITEM_MODEL, id);
        return stack;
    }
}
