package net.dillon.qualityofqueso.mixin.client.hud;

import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.dillon.qualityofqueso.widget.SearchBar;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.dillonlib.task.ClientTasks.getScreen;
import static net.dillon.qualityofqueso.helper.MethodHelper.getSearchBoxInsideRecipeBook;
import static net.dillon.qualityofqueso.helper.ModConstants.NAVIGATOR_PREFIX;
import static net.dillon.qualityofqueso.helper.ModHelper.modEnabled;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget {
    @Shadow
    @Final
    private Font font;
    @Shadow
    private int textX;
    @Shadow
    public abstract boolean isBordered();
    @Shadow
    private String value;
    @Shadow
    private int displayPos;
    @Shadow
    public abstract int getInnerWidth();

    @Shadow
    public abstract String getValue();

    public EditBoxMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    /**
     * @return this self edit box.
     */
    @Unique
    private EditBox self() {
        return (EditBox)(Object)this;
    }

    /**
     * Changes the cursor when utilizing the Recipe Navigator feature.
     */
    @ModifyArg(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;requestCursor(Lcom/mojang/blaze3d/platform/cursor/CursorType;)V"))
    private CursorType changeCursorForRecipeNavigator(CursorType cursorType) {
        if (!modEnabled()
                || !client().gui().recipeNavigator
                || !client().gui().enhancedCursor
                || !(getScreen() instanceof AbstractRecipeBookScreen<?> abstractRecipeBookScreen)
                || !self().equals(getSearchBoxInsideRecipeBook(abstractRecipeBookScreen)
        )) {
            return cursorType;
        }

        // Cancel out if not using navigator feature
        if (!this.getValue().startsWith(NAVIGATOR_PREFIX)) {
            return cursorType;
        }

        // Return scroll cursor
        return CursorTypes.RESIZE_NS;
    }

    /**
     * Applies a vanilla-like search bar texture.
     */
    @ModifyArg(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"), index = 1)
    private Identifier applySearchBarTexture(Identifier original) {
        if (!modEnabled() || !(self() instanceof SearchBar)) {
            return original;
        }

        Identifier newId = SearchBar.getSprites().get(this.isActive(), this.isFocused() || (client().searching().saveSearchText && !this.getValue().isEmpty()));
        if (client().searching().searchBarAppearance.black()) {
            return original;
        } else if (client().general().theme.searchBarTransparent()) {
            return qoqIdentifier("widget/search/transparent/search_bar_transparent");
        } else {
            return newId;
        }
    }

    /**
     * Right-aligns the text if the search bar is transparent.
     */
    @Inject(method = "updateTextPosition", at = @At("TAIL"))
    private void rightAlignText(CallbackInfo ci) {
        if (!(self() instanceof SearchBar) || this.font == null
                || client().searching().searchBarAppearance.black() || !client().general().theme.searchBarTransparent()) {
            return;
        }

        while (this.displayPos > 0
                && this.font.width(this.value.substring(this.displayPos - 1)) <= this.getInnerWidth()) {
            this.displayPos--;
        }

        String displayed = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
        int textWidth = this.font.width(displayed);
        this.textX = this.getX() + this.getWidth() - textWidth - (this.isBordered() ? 4 : 0);
    }
}