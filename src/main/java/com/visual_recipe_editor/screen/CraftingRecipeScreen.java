package com.visual_recipe_editor.screen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.visual_recipe_editor.menu.CraftingRecipeMenu;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CraftingRecipeScreen extends AbstractContainerScreen<CraftingRecipeMenu> {
    private static final ResourceLocation CRAFTING_TABLE_LOCATION = ResourceLocation.withDefaultNamespace(
    "textures/gui/container/crafting_table.png");
    private static final int CRAFTING_GRID_SIZE = 9;
    private static final int GRID_WIDTH = 3;
    private static final int GRID_HEIGHT = 3;
    private static final int BUTTON_WIDTH = 40;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_SPACING = 4;
    private static final int CHECKBOX_WIDTH = 50;
    private static final int CHECKBOX_HEIGHT = 20;
    private static final int INPUT_BOX_WIDTH = 48;
    private static final int INPUT_BOX_HEIGHT = 16;

    private Button exportJsonButton;
    private Button exportKubeJSButton;
    private Checkbox shapelessCheckbox;
    private Checkbox useNbtCheckbox;

    private boolean isShapeless = false;
    private boolean useNbt = true;

    public CraftingRecipeScreen(CraftingRecipeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.minecraft = Minecraft.getInstance();
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        int startX = this.leftPos + 85;
        int checkboxX = startX - 170;

        this.shapelessCheckbox = Checkbox.builder(
                        Component.translatable("gui.visual_recipe_editor.button.shapeless"), this.font)
                .pos(checkboxX, this.topPos + 30)
                .maxWidth(CHECKBOX_WIDTH)
                .selected(this.isShapeless)
                .onValueChange((checkbox, selected) -> this.isShapeless = selected)
                .build();

        this.useNbtCheckbox = Checkbox.builder(
                        Component.translatable("gui.visual_recipe_editor.button.use_nbt"), this.font)
                .pos(checkboxX, this.topPos + 60)
                .maxWidth(CHECKBOX_WIDTH)
                .selected(this.useNbt)
                .onValueChange((checkbox, selected) -> this.useNbt = selected)
                .build();

        this.exportJsonButton = Button
                .builder(Component.translatable("gui.visual_recipe_editor.button.json"), button -> {
                    if (!isRecipeValid())
                        return;
                    if (Screen.hasControlDown()) {
                        String json = isShapeless ? generateShapelessJson() : generateJson();
                        Minecraft.getInstance().keyboardHandler.setClipboard(json);
                    } else {
                        if (isShapeless) {
                            exportShapelessRecipe();
                        } else {
                            exportRecipe();
                        }
                    }
                })
                .pos(startX, this.topPos + 58)
                .size(BUTTON_WIDTH, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(Component.translatable("gui.visual_recipe_editor.tooltip.json")))
                .build();

        this.exportKubeJSButton = Button
                .builder(Component.translatable("gui.visual_recipe_editor.button.kubejs"), button -> {
                    if (!isRecipeValid())
                        return;
                    if (Screen.hasControlDown()) {
                        String kubeJs = isShapeless ? generateShapelessKubeJS() : generateKubeJS();
                        Minecraft.getInstance().keyboardHandler.setClipboard(kubeJs);
                    } else {
                        if (isShapeless) {
                            exportShapelessKubeJSRecipe();
                        } else {
                            exportKubeJSRecipe();
                        }
                    }
                })
                .pos(startX + BUTTON_WIDTH + BUTTON_SPACING, this.topPos + 58)
                .size(BUTTON_WIDTH, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(Component.translatable("gui.visual_recipe_editor.tooltip.kubejs")))
                .build();

        this.addRenderableWidget(shapelessCheckbox);
        this.addRenderableWidget(useNbtCheckbox);
        this.addRenderableWidget(exportJsonButton);
        this.addRenderableWidget(exportKubeJSButton);
        this.titleLabelX = 28;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(CRAFTING_TABLE_LOCATION, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    private boolean isRecipeValid() {
        boolean hasItems = false;
        boolean hasResult = !this.menu.getSlot(0).getItem().isEmpty();

        for (int i = 1; i <= CRAFTING_GRID_SIZE; i++) {
            if (!this.menu.getSlot(i).getItem().isEmpty()) {
                hasItems = true;
                break;
            }
        }

        return hasItems && hasResult;
    }

    private boolean requiresNBT(ItemStack stack) {
        if (stack.isEmpty())
            return false;

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null)
            return false;

        String itemName = itemId.toString();

        return itemName.equals("minecraft:enchanted_book") ||
                itemName.equals("minecraft:potion") ||
                itemName.equals("minecraft:splash_potion") ||
                itemName.equals("minecraft:lingering_potion") ||
                itemName.equals("minecraft:tipped_arrow") ||
                itemName.contains("spawn_egg") ||
                itemName.equals("minecraft:written_book") ||
                itemName.equals("minecraft:player_head") ||
                itemName.equals("minecraft:suspicious_stew");
    }

    private JsonObject serializeItem(ItemStack stack) {
        JsonObject item = new JsonObject();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return item;
        }

        JsonObject components = serializeComponentPatch(stack);
        if ((useNbt || requiresNBT(stack)) && !components.isEmpty()) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("type", "neoforge:components");
            JsonArray items = new JsonArray();
            items.add(itemId.toString());
            ingredient.add("items", items);
            ingredient.add("components", components);
            ingredient.addProperty("strict", false);
            return ingredient;
        }

        item.addProperty("item", itemId.toString());
        return item;
    }

    private JsonObject serializeResult(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return new JsonObject();
        }
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, minecraft.level.registryAccess());
        return ItemStack.CODEC.encodeStart(ops, stack).result()
                .filter(JsonElement::isJsonObject)
                .map(JsonElement::getAsJsonObject)
                .orElseGet(JsonObject::new);
    }

    private JsonObject serializeComponentPatch(ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (stack.isEmpty() || stack.isComponentsPatchEmpty() || minecraft.level == null) {
            return new JsonObject();
        }

        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, minecraft.level.registryAccess());
        return DataComponentPatch.CODEC.encodeStart(ops, stack.getComponentsPatch()).result()
                .filter(JsonElement::isJsonObject)
                .map(JsonElement::getAsJsonObject)
                .map(encoded -> {
                    encoded.entrySet().removeIf(entry -> entry.getKey().startsWith("!"));
                    return encoded;
                })
                .orElseGet(JsonObject::new);
    }

    private String asKubeJsItem(ItemStack stack, boolean includeComponents) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId == null) {
            return "'minecraft:air'";
        }

        JsonObject components = includeComponents ? serializeComponentPatch(stack) : new JsonObject();
        StringBuilder item = new StringBuilder();
        if (components.isEmpty()) {
            item.append("Item.of('").append(itemId).append("')");
        } else {
            item.append("Item.of('").append(itemId).append("', ").append(components).append(")");
        }
        if (stack.getCount() > 1) {
            item.append(".withCount(").append(stack.getCount()).append(")");
        }
        return item.toString();
    }

    private String generateJson() {
        List<ItemStack> inputs = new ArrayList<>();
        ItemStack output = this.menu.getSlot(0).getItem();

        for (int i = 1; i <= CRAFTING_GRID_SIZE; i++) {
            inputs.add(this.menu.getSlot(i).getItem());
        }

        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:crafting_shaped");

        JsonArray pattern = new JsonArray();
        JsonObject key = new JsonObject();
        char currentKey = 'A';

        for (int row = 0; row < GRID_HEIGHT; row++) {
            StringBuilder patternRow = new StringBuilder();
            for (int col = 0; col < GRID_WIDTH; col++) {
                ItemStack stack = inputs.get(row * GRID_WIDTH + col);
                if (!stack.isEmpty()) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if (itemId != null) {
                        key.add(String.valueOf(currentKey), serializeItem(stack));
                        patternRow.append(currentKey++);
                    }
                } else {
                    patternRow.append(" ");
                }
            }
            pattern.add(patternRow.toString());
        }

        json.add("pattern", pattern);
        json.add("key", key);
        json.add("result", serializeResult(output));

        return new GsonBuilder().setPrettyPrinting().create().toJson(json);
    }

    private String generateShapelessJson() {
        List<ItemStack> inputs = new ArrayList<>();
        ItemStack output = this.menu.getSlot(0).getItem();

        for (int i = 1; i <= CRAFTING_GRID_SIZE; i++) {
            ItemStack stack = this.menu.getSlot(i).getItem();
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:crafting_shapeless");

        JsonArray ingredients = new JsonArray();
        for (int i = 0; i < inputs.size(); i++) {
            ingredients.add(serializeItem(inputs.get(i)));
        }

        json.add("ingredients", ingredients);
        json.add("result", serializeResult(output));

        return new GsonBuilder().setPrettyPrinting().create().toJson(json);
    }

    private void exportRecipe() {
        try {
            Path recipesDir = FMLPaths.GAMEDIR.get().resolve("exported_recipes");
            Files.createDirectories(recipesDir);
            Path recipePath = recipesDir.resolve("crafting_recipe_" + System.currentTimeMillis() + ".json");
            Files.writeString(recipePath, generateJson());
        } catch (Exception ignored) {
        }
    }

    private void exportShapelessRecipe() {
        try {
            Path recipesDir = FMLPaths.GAMEDIR.get().resolve("exported_recipes");
            Files.createDirectories(recipesDir);
            Path recipePath = recipesDir.resolve("shapeless_recipe_" + System.currentTimeMillis() + ".json");
            Files.writeString(recipePath, generateShapelessJson());
        } catch (Exception ignored) {
        }
    }

    private String generateKubeJS() {
        List<ItemStack> inputs = new ArrayList<>();
        ItemStack output = this.menu.getSlot(0).getItem();

        for (int i = 1; i <= CRAFTING_GRID_SIZE; i++) {
            inputs.add(this.menu.getSlot(i).getItem());
        }

        StringBuilder script = new StringBuilder();
        script.append("    event.shaped(\n");
        script.append("        ").append(asKubeJsItem(output, useNbt || requiresNBT(output))).append(",\n");

        script.append("        [\n");

        char currentKey = 'A';
        Map<String, Character> itemToKey = new LinkedHashMap<>();
        Map<Character, ItemStack> keyToItem = new LinkedHashMap<>();

        for (int row = 0; row < GRID_HEIGHT; row++) {
            script.append("            '");
            for (int col = 0; col < GRID_WIDTH; col++) {
                ItemStack stack = inputs.get(row * GRID_WIDTH + col);
                if (!stack.isEmpty()) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if (itemId != null) {
                        boolean includeComponents = useNbt || requiresNBT(stack);
                        String key = itemId + "\u0000" + (includeComponents ? serializeComponentPatch(stack) : "");
                        Character symbol = itemToKey.get(key);
                        if (symbol == null) {
                            symbol = currentKey++;
                            itemToKey.put(key, symbol);
                            keyToItem.put(symbol, stack.copy());
                        }
                        script.append(symbol);
                    } else {
                        script.append(" ");
                    }
                } else {
                    script.append(" ");
                }
            }
            script.append(row < GRID_HEIGHT - 1 ? "',\n" : "'\n");
        }
        script.append("        ],\n");

        script.append("        {\n");
        boolean first = true;
        for (Map.Entry<Character, ItemStack> entry : keyToItem.entrySet()) {
            if (!first) {
                script.append(",\n");
            }
            ItemStack ingredient = entry.getValue();
            script.append("            ").append(entry.getKey()).append(": ")
                    .append(asKubeJsItem(ingredient, useNbt || requiresNBT(ingredient)));
            first = false;
        }
        script.append("\n        }\n    )");

        return script.toString();
    }

    private String generateShapelessKubeJS() {
        List<ItemStack> inputs = new ArrayList<>();
        ItemStack output = this.menu.getSlot(0).getItem();

        for (int i = 1; i <= CRAFTING_GRID_SIZE; i++) {
            ItemStack stack = this.menu.getSlot(i).getItem();
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        StringBuilder script = new StringBuilder();
        script.append("    event.shapeless(\n");
        script.append("        ").append(asKubeJsItem(output, useNbt || requiresNBT(output))).append(",\n");

        script.append("        [\n");

        for (int i = 0; i < inputs.size(); i++) {
            ItemStack input = inputs.get(i);
            script.append("            ")
                    .append(asKubeJsItem(input, useNbt || requiresNBT(input)));

            if (i < inputs.size() - 1) {
                script.append(",");
            }
            script.append("\n");
        }

        script.append("        ]\n    )");

        return script.toString();
    }

    private void exportKubeJSRecipe() {
        try {
            Path scriptsDir = FMLPaths.GAMEDIR.get().resolve("kubejs/server_scripts");
            Files.createDirectories(scriptsDir);
            Path recipePath = scriptsDir.resolve("exported_recipes.js");

            String newRecipe = generateKubeJS();
            String existingContent = "";

            if (Files.exists(recipePath)) {
                existingContent = Files.readString(recipePath);
            }

            if (!existingContent.contains("ServerEvents.recipes")) {
                existingContent = "ServerEvents.recipes(event => {\n\n});\n";
            }

            if (!existingContent.contains(newRecipe.trim())) {
                String updatedContent = existingContent.replace("});", newRecipe + "\n});");
                Files.writeString(recipePath, updatedContent);
            }
        } catch (Exception ignored) {
        }
    }

    private void exportShapelessKubeJSRecipe() {
        try {
            Path scriptsDir = FMLPaths.GAMEDIR.get().resolve("kubejs/server_scripts");
            Files.createDirectories(scriptsDir);
            Path recipePath = scriptsDir.resolve("exported_recipes.js");

            String newRecipe = generateShapelessKubeJS();
            String existingContent = "";

            if (Files.exists(recipePath)) {
                existingContent = Files.readString(recipePath);
            }

            if (!existingContent.contains("ServerEvents.recipes")) {
                existingContent = "ServerEvents.recipes(event => {\n\n});\n";
            }

            if (!existingContent.contains(newRecipe.trim())) {
                String updatedContent = existingContent.replace("});", newRecipe + "\n});");
                Files.writeString(recipePath, updatedContent);
            }
        } catch (Exception e) {
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
