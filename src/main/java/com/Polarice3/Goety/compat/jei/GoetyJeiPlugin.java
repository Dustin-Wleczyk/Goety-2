package com.Polarice3.Goety.compat.jei;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.ClientGoetyRecipes;
import com.Polarice3.Goety.api.ritual.IRitualType;
import com.Polarice3.Goety.api.ritual.RitualType;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.crafting.*;
import com.Polarice3.Goety.common.items.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.List;

@JeiPlugin
public class GoetyJeiPlugin implements IModPlugin {
    public static IJeiHelpers jeiHelper;

    public void registerCategories(IRecipeCategoryRegistration registration) {
        jeiHelper = registration.getJeiHelpers();
        registration.addRecipeCategories(new CursedInfuserCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ModRitualCategory(registration.getJeiHelpers().getGuiHelper(), ""));
        for (IRitualType ritualType : RitualType.getAllRitualType()) {
            registration.addRecipeCategories(new ModRitualCategory(registration.getJeiHelpers().getGuiHelper(), ritualType.getName()));
        }
        registration.addRecipeCategories(new ModBrazierCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ModCauldronCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PulverizeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SoulAbsorberCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new WitchBrewCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CURSED_INFUSER.get()), JeiRecipeTypes.CURSED_INFUSER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.GRIM_INFUSER.get()), JeiRecipeTypes.CURSED_INFUSER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.DARK_ALTAR.get()), JeiRecipeTypes.RITUAL);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.PEDESTAL.get()), JeiRecipeTypes.RITUAL);
        for (IRitualType ritualType : RitualType.getAllRitualType()) {
            registration.addRecipeCatalyst(ritualType.getJeiIcon(), JeiRecipeTypes.getRitual(ritualType.getName()));
        }
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.NECRO_BRAZIER.get()), JeiRecipeTypes.BRAZIER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.BREWING_CAULDRON.get()), JeiRecipeTypes.CAULDRON);
        registration.addRecipeCatalyst(new ItemStack(ModItems.PULVERIZE_FOCUS.get()), JeiRecipeTypes.PULVERIZE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SOUL_ABSORBER.get()), JeiRecipeTypes.SOUL_ABSORBER);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.BREWING_CAULDRON.get()), JeiRecipeTypes.BREWING);
    }

    public void registerRecipes(IRecipeRegistration registration) {
        RecipeMap recipes = ClientGoetyRecipes.get();
        IIngredientManager ingredientManager = registration.getIngredientManager();
        List<CursedInfuserRecipes> cursedRecipes = recipes.byType(ModRecipeSerializer.CURSED_INFUSER.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.CURSED_INFUSER, cursedRecipes);
        List<RitualRecipe> ritualRecipes = recipes.byType(ModRecipeSerializer.RITUAL_TYPE.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.RITUAL, ritualRecipes);
        for (IRitualType ritualType : RitualType.getAllRitualType()) {
            String type = ritualType.getName();
            registration.addRecipes(JeiRecipeTypes.getRitual(type),
                    ritualRecipes.stream().filter(recipe -> recipe.getCraftType().contains(type)).toList());
        }
        List<BrazierRecipe> brazierRecipes = recipes.byType(ModRecipeSerializer.BRAZIER_TYPE.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.BRAZIER, brazierRecipes);
        List<CauldronRecipe> cauldronRecipes = recipes.byType(ModRecipeSerializer.CAULDRON_TYPE.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.CAULDRON, cauldronRecipes);
        List<PulverizeRecipe> pulverizeRecipes = recipes.byType(ModRecipeSerializer.PULVERIZE_TYPE.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.PULVERIZE, pulverizeRecipes);
        List<SoulAbsorberRecipes> soulAbsorberRecipes = recipes.byType(ModRecipeSerializer.SOUL_ABSORBER.get()).stream().map(RecipeHolder::value).toList();
        registration.addRecipes(JeiRecipeTypes.SOUL_ABSORBER, soulAbsorberRecipes);
        registration.addRecipes(JeiRecipeTypes.BREWING, WitchBrewMaker.getRecipes(recipes, ingredientManager));
    }

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Goety.MOD_ID, "jei_plugin");
    }
}
