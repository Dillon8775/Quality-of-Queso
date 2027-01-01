package net.dillon.qualityofqueso.helper;

import net.dillon.dillonlib.mixin.accessor.ScreenInvoker;
import net.dillon.qualityofqueso.mixin.client.accessor.*;
import net.dillon.qualityofqueso.mixin.main.AbstractContainerMenuInvoker;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/**
 * A class which allows for easier access of private fields and methods.
 */
public class MethodHelper {

    /**
     * @return a recipe book component on a screen.
     */
    public static RecipeBookComponent<?> getRecipeBookComponent(AbstractRecipeBookScreen<?> recipeBookScreen) {
        return ((AbstractRecipeBookScreenAccessor) recipeBookScreen).getRecipeBookComponent();
    }

    /**
     * @return a search box in the recipe book component.
     */
    public static EditBox getSearchBoxInsideRecipeBook(AbstractRecipeBookScreen<?> recipeBookScreen) {
        return ((RecipeBookComponentAccessor) getRecipeBookComponent(recipeBookScreen)).getSearchBox();
    }

    /**
     * Adds a renderable widget to a screen.
     */
    public static <T extends GuiEventListener & Renderable & NarratableEntry> void addRenderableModWidget(Screen screen, T widget) {
        ((ScreenInvoker) screen).addRenderableModWidget(widget);
    }

    /**
     * Removes a widget from a screen.
     */
    public static void removeModWidget(Screen screen, GuiEventListener widget) {
        ((ScreenInvoker) screen).removeModWidget(widget);
    }

    /**
     * Refreshes the elements on the screen.
     */
    public static void refreshWidgets(AbstractContainerScreen<?> screen) {
        ((ScreenInvoker) screen).refreshWidgets();
    }

    /**
     * @return the bar width for a screen.
     */
    public static int getImageWidth(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor) screen).getImageWidth();
    }

    /**
     * @return the left position for a container screen.
     */
    public static int getLeftPos(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor)screen).getLeftPos();
    }

    /**
     * @return the top position for a container screen.
     */
    public static int getTopPos(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor)screen).getTopPos();
    }

    /**
     * @return the title label Y-position for a container screen.
     */
    public static int getTitleLabelY(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor)screen).getTitleLabelY();
    }

    /**
     * Moves an item stack using the new quick move functionality.
     */
    public static boolean moveItemStack(AbstractContainerMenu menu, ItemStack itemStack, int startSlot, int endSlot, boolean backwards) {
        return ((AbstractContainerMenuInvoker) menu).invokeMoveItemStackTo(itemStack, startSlot, endSlot, backwards);
    }

    /**
     * @return a hovered slot.
     */
    public static SlotWidget getHoveredSlot(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor) screen).invokeGetHoveredSlot();
    }

    /**
     * Sends a basic click slot packet without a slot widget.
     */
    public static void performClickSlot(AbstractContainerScreen<?> screen, int slotId, int buttonNum, ContainerInput containerInput) {
        ((AbstractContainerScreenAccessor)screen).performClickSlot(null, slotId, buttonNum, containerInput);
    }

    /**
     * @return the brewing stand screen container.
     */
    public static Container brewingStand(BrewingStandScreen brewingStandScreen) {
        return ((BrewingStandMenuAccessor) brewingStandScreen.getMenu()).getBrewingStandContainer();
    }

    /**
     * @return the dispenser screen container.
     */
    public static Container dispenser(DispenserScreen dispenserScreen) {
        return ((DispenserMenuAccessor) dispenserScreen.getMenu()).getDispenserContainer();
    }

    /**
     * @return the hopper screen container.
     */
    public static Container hopper(HopperScreen hopperScreen) {
        return ((HopperMenuAccessor) hopperScreen.getMenu()).getHopperContainer();
    }

    /**
     * @return the shulker box screen container.
     */
    public static Container shulkerBox(ShulkerBoxScreen shulkerBoxScreen) {
        return ((ShulkerBoxMenuAccessor) shulkerBoxScreen.getMenu()).getShulkerBoxContainer();
    }
}