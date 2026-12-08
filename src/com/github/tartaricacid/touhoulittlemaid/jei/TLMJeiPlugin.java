package com.github.tartaricacid.touhoulittlemaid.jei;

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * JEI 祭坛配方展示。
 * Fabric 下 JEI 通过 jei_mod_plugin 入口发现插件（见 fabric.mod.json）。
 */
@JeiPlugin
public class TLMJeiPlugin implements IModPlugin {
    public static final IRecipeType<AltarRecipe> ALTAR_TYPE =
            IRecipeType.create(Identifier.parse("touhou_little_maid_eleven:altar"), AltarRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.parse("touhou_little_maid_eleven:jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new AltarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager manager = getRecipeManager();
        if (manager == null) {
            return;
        }
        List<AltarRecipe> recipes = manager.getRecipes().stream()
                .map(RecipeHolder::value)
                .filter(AltarRecipe.class::isInstance)
                .map(AltarRecipe.class::cast)
                .sorted(Comparator.comparingInt(recipe -> recipe.getIngredients().size()))
                .toList();
        registration.addRecipes(ALTAR_TYPE, recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // 与上游一致：御币是祭坛合成的催化剂
        registration.addCraftingStation(ALTAR_TYPE, InitItems.HAKUREI_GOHEI.get(), InitItems.SANAE_GOHEI.get());
    }

    @Nullable
    private static RecipeManager getRecipeManager() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSingleplayerServer() != null) {
            return minecraft.getSingleplayerServer().getRecipeManager();
        }
        if (minecraft.level != null && minecraft.level.recipeAccess() instanceof RecipeManager manager) {
            return manager;
        }
        return null;
    }
}
