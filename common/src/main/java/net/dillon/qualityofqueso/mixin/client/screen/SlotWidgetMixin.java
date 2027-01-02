package net.dillon.qualityofqueso.mixin.client.screen;

import net.dillon.qualityofqueso.event.QuesoScreenHolder;
import net.dillon.qualityofqueso.event.screen.TooltipEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget implements QuesoScreenHolder {
    @Shadow
    @Final
    private Slot slot;

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    /**
     * @return the current instance of the abstract container screen, null if not an instance of it.
     */
    @Override
    public AbstractContainerScreen<?> screen() {
        if (getScreen() instanceof AbstractContainerScreen<?> abstractContainerScreen) {
            return abstractContainerScreen;
        }

        return null;
    }

    /**
     * Vanilla calls the tooltip method for every slot on every frame, but the mod tooltips only depend on the currently hovered slot or button.
     * <p>The last slot is always included, so that tooltips and cursors still update when no slot is hovered.</p>
     *
     * @return if this slot should handle the mod tooltips.
     */
    @Unique
    private boolean shouldHandleTooltips(AbstractContainerScreen<?> screen) {
        return this.isHovered() || this.isFocused() || this.slot == screen.getMenu().slots.getLast();
    }

    /**
     * Renders mod tooltips with the help of the {@link TooltipEvents} record.
     */
    @Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true)
    private void modifyExistingAndNewTooltips(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!modEnabled()) {
            return;
        }

        AbstractContainerScreen<?> screen = screen();
        if (screen == null || !shouldHandleTooltips(screen)) {
            return;
        }

        events().tooltips().handle(graphics, ci);
    }
}