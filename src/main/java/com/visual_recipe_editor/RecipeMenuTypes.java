package com.visual_recipe_editor;

import com.visual_recipe_editor.menu.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class RecipeMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, VisualRecipeEditorMod.MODID);

    public static final Supplier<MenuType<CraftingRecipeMenu>> CRAFTING_TYPE = MENUS.register("crafting_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new CraftingRecipeMenu(windowId, inv.player)));

    public static final Supplier<MenuType<FurnaceRecipeMenu>> FURNACE_TYPE = MENUS.register("furnace_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new FurnaceRecipeMenu(windowId, inv.player)));

    public static final Supplier<MenuType<BlastFurnaceRecipeMenu>> BLAST_FURNACE_TYPE = MENUS.register("blast_furnace_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new BlastFurnaceRecipeMenu(windowId, inv.player)));

    public static final Supplier<MenuType<SmokerRecipeMenu>> SMOKER_TYPE = MENUS.register("smoker_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new SmokerRecipeMenu(windowId, inv.player)));

    public static final Supplier<MenuType<SmithingRecipeMenu>> SMITHING_TYPE = MENUS.register("smithing_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new SmithingRecipeMenu(windowId, inv.player)));

    public static final Supplier<MenuType<StonecutterRecipeMenu>> STONECUTTER_TYPE = MENUS.register("stonecutter_recipe",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> new StonecutterRecipeMenu(windowId, inv.player)));
}
