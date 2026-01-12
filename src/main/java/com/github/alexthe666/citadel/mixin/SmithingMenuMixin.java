package com.github.alexthe666.citadel.mixin;

import com.github.alexthe666.citadel.CitadelConstants;
import com.github.alexthe666.citadel.server.item.CitadelRecipes;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

// SmithingMenu mixin disabled for 1.21.1 - RecipeInput interface change requires major refactor
// @Mixin(net.minecraft.world.inventory.SmithingMenu.class)
public class SmithingMenuMixin {
    // The getRecipesFor signature changed from Container to RecipeInput in 1.21
    // SmithingRecipeInput is a new class that wraps the template, base, and addition slots
    // Citadel's custom smithing recipe system needs to be reimplemented to work with this new API
}