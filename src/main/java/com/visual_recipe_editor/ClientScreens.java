package com.visual_recipe_editor;

import com.visual_recipe_editor.screen.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = VisualRecipeEditorMod.MODID, dist = Dist.CLIENT)
public final class ClientScreens {
    public ClientScreens(IEventBus modEventBus) {
        modEventBus.addListener(this::registerScreens);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(RecipeMenuTypes.CRAFTING_TYPE.get(), CraftingRecipeScreen::new);
        event.register(RecipeMenuTypes.FURNACE_TYPE.get(), FurnaceRecipeScreen::new);
        event.register(RecipeMenuTypes.BLAST_FURNACE_TYPE.get(), BlastFurnaceRecipeScreen::new);
        event.register(RecipeMenuTypes.SMOKER_TYPE.get(), SmokerRecipeScreen::new);
        event.register(RecipeMenuTypes.SMITHING_TYPE.get(), SmithingRecipeScreen::new);
        event.register(RecipeMenuTypes.STONECUTTER_TYPE.get(), StonecutterRecipeScreen::new);
    }
}
