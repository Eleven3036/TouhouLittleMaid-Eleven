package net.neoforged.neoforge.client.event;

import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.Event;

public class RecipesReceivedEvent extends Event {
    private final RecipeMap recipeMap;

    public RecipesReceivedEvent(RecipeMap recipeMap) {
        this.recipeMap = recipeMap;
    }

    public RecipeMap getRecipeMap() {
        return recipeMap;
    }
}
