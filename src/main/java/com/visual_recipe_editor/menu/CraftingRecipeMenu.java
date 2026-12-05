package com.visual_recipe_editor.menu;

import com.visual_recipe_editor.RecipeMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;

public class CraftingRecipeMenu extends AbstractContainerMenu {
    private final TransientCraftingContainer craftSlots;
    private final ResultContainer resultSlots;

    public CraftingRecipeMenu(int id, Player player) {
        super(RecipeMenuTypes.CRAFTING_TYPE.get(), id);
        this.craftSlots = new TransientCraftingContainer(this, 3, 3);
        this.resultSlots = new ResultContainer();

        this.addSlot(new ResultSlot(player, this.craftSlots, this.resultSlots, 0, 124, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return true;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                this.addSlot(new Slot(this.craftSlots, column + row * 3, 30 + column * 18, 17 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(player.getInventory(), column + row * 9 + 9,
                        8 + column * 18, 84 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(player.getInventory(), column, 8 + column * 18, 142));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        // This menu is a recipe editor: the output is entered manually and is not
        // recalculated from the input grid.
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.clearContainer(player, this.craftSlots);
        this.clearContainer(player, this.resultSlots);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack original = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack moving = slot.getItem();
            original = moving.copy();

            if (index == 0) {
                if (!this.moveItemStackTo(moving, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 10 && index < 37) {
                if (!this.moveItemStackTo(moving, 37, 46, false)
                        && !this.moveItemStackTo(moving, 1, 10, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 37 && index < 46) {
                if (!this.moveItemStackTo(moving, 10, 37, false)
                        && !this.moveItemStackTo(moving, 1, 10, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(moving, 10, 46, false)) {
                return ItemStack.EMPTY;
            }

            if (moving.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }
            slot.setChanged();
            if (moving.getCount() == original.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, moving);
            this.broadcastChanges();
        }
        return original;
    }
}
