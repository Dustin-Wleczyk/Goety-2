package com.Polarice3.Goety.dependency_replacements.patchouli;

import com.Polarice3.Goety.client.ClientGoetyRecipes;
import com.Polarice3.Goety.common.crafting.BrazierRecipe;
import com.Polarice3.Goety.common.crafting.CauldronRecipe;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.effects.brew.BrewEffects;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.ritual.EnchantItemRitual;
import com.Polarice3.Goety.common.ritual.LocateRitual;
import com.klikli_dev.modonomicon.client.render.page.BookTextPageRenderer;
import com.klikli_dev.modonomicon.client.render.page.PageRendererRegistry;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class GoetyGuideRecipeRenderer extends BookTextPageRenderer {
    private static final int PAGE_WIDTH = 124;
    private static final int ICON_WIDTH = 18;
    private static final int COLUMNS = PAGE_WIDTH / ICON_WIDTH;

    private final GoetyGuideRecipePage recipePage;
    private BrewEffects brewEffects;
    private int endOfRecipe;

    private record Display(List<List<ItemStack>> slots, List<Component> details) {
    }

    public GoetyGuideRecipeRenderer(GoetyGuideRecipePage page) {
        super(page);
        this.recipePage = page;
    }

    public static void register() {
        for (var kind : GoetyGuideRecipePage.Kind.values()) {
            PageRendererRegistry.registerPageRenderer(kind.id, page -> new GoetyGuideRecipeRenderer((GoetyGuideRecipePage) page));
        }
    }

    @Override
    public void render(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick) {
        int y = super.getTextY() + 8;
        var display = display();
        if (display.isPresent()) {
            List<List<ItemStack>> slots = display.get().slots();
            int time = (int) (Util.getMillis() / 1250L);
            for (int index = 0; index < slots.size(); index++) {
                List<ItemStack> candidates = slots.get(index);
                if (candidates.isEmpty()) {
                    continue;
                }
                int x = (index % COLUMNS) * ICON_WIDTH;
                int iconY = y + (index / COLUMNS) * ICON_WIDTH;
                ItemStack stack = candidates.get(Math.floorMod(time, candidates.size()));
                gui.item(stack, x, iconY);
                if (mouseX >= x && mouseX < x + 16 && mouseY >= iconY && mouseY < iconY + 16) {
                    gui.setTooltipForNextFrame(this.font, stack, mouseX + this.left + this.parentScreen.getBookLeft(),
                            mouseY + this.top + this.parentScreen.getBookTop());
                }
            }
            y += ((slots.size() + COLUMNS - 1) / COLUMNS) * ICON_WIDTH;
            for (Component detail : display.get().details()) {
                var lines = this.font.split(detail, PAGE_WIDTH);
                for (var line : lines) {
                    gui.text(this.font, line, 0, y, 0xFF292018, false);
                    y += this.font.lineHeight;
                }
            }
        } else {
            var label = Component.translatableWithFallback("goety.guide.recipe_unavailable", "Recipe unavailable");
            gui.text(this.font, label, 0, y, 0xFF292018, false);
            y += this.font.lineHeight;
        }
        this.endOfRecipe = y + 3;
        super.render(gui, mouseX, mouseY, partialTick);
    }

    @Override
    public int getTextY() {
        return Math.max(super.getTextY(), this.endOfRecipe);
    }

    private Optional<Display> display() {
        if (this.mc.level == null) {
            return Optional.empty();
        }
        var kind = this.recipePage.kind();
        if (kind == GoetyGuideRecipePage.Kind.CATALYST || kind == GoetyGuideRecipePage.Kind.SACRIFICE) {
            return brew(kind == GoetyGuideRecipePage.Kind.SACRIFICE);
        }
        Identifier id = Identifier.tryParse(this.recipePage.recipe());
        if (id == null) {
            return Optional.empty();
        }
        var holder = ClientGoetyRecipes.get().byKey(ResourceKey.create(Registries.RECIPE, id));
        return holder == null ? Optional.empty() : switch (holder.value()) {
            case RitualRecipe ritual -> Optional.of(ritual(ritual));
            case CauldronRecipe cauldron -> Optional.of(machine(cauldron.getIngredients(), cauldron.getTakeWith(),
                    cauldron.getResultItem(this.mc.level.registryAccess()), cauldron.getSoulCost()));
            case BrazierRecipe brazier -> Optional.of(machine(brazier.getIngredients(), null,
                    brazier.getResultItem(this.mc.level.registryAccess()), brazier.getSoulCost()));
            default -> Optional.empty();
        };
    }

    private Display ritual(RitualRecipe recipe) {
        var slots = new ArrayList<List<ItemStack>>();
        var details = new ArrayList<Component>();
        var enchantment = recipe.getEnchantmentHolder();
        if (recipe.getRitual() instanceof EnchantItemRitual && enchantment != null) {
            slots.add(List.of(new ItemStack(Items.BOOK)));
        } else {
            slots.add(stacks(recipe.getActivationItem()));
        }
        recipe.getIngredients().forEach(ingredient -> slots.add(stacks(ingredient)));
        if (recipe.getRitual() instanceof EnchantItemRitual && enchantment != null) {
            slots.add(IntStream.rangeClosed(1, enchantment.value().getMaxLevel()).mapToObj(level -> {
                ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                EnchantmentHelper.updateEnchantments(book, enchantments -> enchantments.set(enchantment, level));
                return book;
            }).toList());
            details.add(Component.translatable("jei.goety.enchantment", enchantment.value().description()));
            details.add(Component.translatable("jei.goety.xp", recipe.getXPLevelCost()));
        } else if (recipe.getRitual() instanceof LocateRitual && recipe.getStructureTag() != null) {
            ItemStack map = new ItemStack(Items.FILLED_MAP);
            String name = recipe.getStructureName() == null ? "filled_map.goety.magic" : recipe.getStructureName();
            map.set(DataComponents.CUSTOM_NAME, Component.translatable(name));
            slots.add(List.of(map));
        } else {
            ItemStack output = recipe.getResultItem(this.mc.level.registryAccess());
            if (!output.isEmpty() && !output.is(ModItems.JEI_DUMMY_NONE.get())) {
                slots.add(List.of(output));
            }
        }
        if (recipe.getCraftType() != null) {
            details.add(Component.translatable("jei.goety.craftType")
                    .append(Component.translatable("jei.goety.craftType." + recipe.getCraftType())));
        }
        if (recipe.getEntityToSummon() != null) {
            details.add(Component.translatable("jei.goety.summon", recipe.getEntityToSummon().getDescription()));
        }
        if (recipe.requiresSacrifice()) {
            details.add(Component.translatable("jei.goety.sacrifice", Component.translatable(recipe.getEntityToSacrificeDisplayName())));
        }
        if (recipe.getEntityToConvert() != null) {
            details.add(Component.translatable("jei.goety.convert", Component.translatable(recipe.getEntityToConvertDisplayName())));
        }
        if (recipe.getEntityToConvertInto() != null) {
            details.add(Component.translatable("jei.goety.convertInto", recipe.getEntityToConvertInto().getDescription()));
        }
        details.add(Component.translatable("jei.goety.soulCost", recipe.getSoulCost()));
        details.add(Component.translatable("jei.goety.duration", recipe.getDuration()));
        return new Display(slots, details);
    }

    private static Display machine(Collection<Ingredient> ingredients, Ingredient tool, ItemStack result, int souls) {
        var slots = new ArrayList<List<ItemStack>>();
        ingredients.forEach(ingredient -> slots.add(stacks(ingredient)));
        if (tool != null) {
            slots.add(stacks(tool));
        }
        slots.add(List.of(result));
        return new Display(slots, List.of(Component.translatable("jei.goety.single.soulcost", souls)));
    }

    private Optional<Display> brew(boolean sacrifice) {
        if (this.brewEffects == null) {
            this.brewEffects = new BrewEffects();
        }
        var effect = this.brewEffects.getBrewEffect(this.recipePage.recipe());
        if (effect == null) {
            return Optional.empty();
        }
        ItemStack ingredient = this.brewEffects.getCatalystFromEffect(effect.getEffectID());
        if (sacrifice) {
            var entity = this.brewEffects.getSacrificeFromEffect(effect.getEffectID());
            if (entity != null) {
                ingredient = SpawnEggItem.byId(entity).map(egg -> new ItemStack(egg.value())).orElseGet(() -> {
                    ItemStack icon = new ItemStack(ModItems.JEI_DUMMY_REQUIRE_SACRIFICE.get());
                    icon.set(DataComponents.CUSTOM_NAME, entity.getDescription());
                    return icon;
                });
            }
        }
        var details = new ArrayList<Component>();
        details.add(Component.translatable(effect.getDescriptionId()));
        if (effect.getCapacityExtra() > 0) {
            details.add(Component.translatable("jei.goety.capacityUse", effect.getCapacityExtra()));
        }
        details.add(Component.translatable("jei.goety.single.soulcost", effect.getSoulCost()));
        details.add(effect.getDuration() > 40
                ? Component.translatable("jei.goety.single.duration", StringUtil.formatTickDuration(effect.getDuration(), 20.0F))
                : Component.translatable("jei.goety.instant.duration"));
        if (!effect.canLinger()) {
            details.add(Component.translatable("jei.goety.linger"));
        }
        return Optional.of(new Display(ingredient == null ? List.of() : List.of(List.of(ingredient)), details));
    }

    private static List<ItemStack> stacks(Ingredient ingredient) {
        return ingredient.getValues().stream().map(item -> new ItemStack(item.value())).toList();
    }
}
