package com.visual_recipe_editor;

import com.visual_recipe_editor.command.RecipeCommands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(VisualRecipeEditorMod.MODID)
public class VisualRecipeEditorMod {
    public static final String MODID = "visual_recipe_editor";

    public VisualRecipeEditorMod(IEventBus modEventBus) {
        RecipeMenuTypes.MENUS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        RecipeCommands.register(event.getDispatcher());
    }
}
