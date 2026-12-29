package net.dillon.qualityofqueso.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.dillon.dillonlib.client.component.builder.TextureBuilder;
import net.dillon.qualityofqueso.helper.ModConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CancellationException;

import static net.dillon.dillonlib.task.ClientTasks.*;
import static net.dillon.qualityofqueso.helper.ButtonHelper.getWidgetPath;
import static net.dillon.qualityofqueso.helper.GuiHelper.drawTooltip;
import static net.dillon.qualityofqueso.helper.ModConstants.DEFAULT_TRANSPARENT_SEARCH_BAR_TEXT_COLOR;
import static net.dillon.qualityofqueso.helper.ModConstants.SEARCH_TEXTURE;
import static net.dillon.qualityofqueso.helper.ModHelper.qoqIdentifier;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;
import static net.dillon.qualityofqueso.option.ClientOptionInstances.updateClient;

/**
 * The search bar, offering many ways to search items and manage inventories.
 */
public class SearchBar extends EditBox {
    private static final int OVERLAY_WIDTH = 96;
    private static final int OVERLAY_HEIGHT = 18;
    private boolean changedSaveSearchText = false;
    private boolean italic = true;

    public SearchBar(int x, int y) {
        super(getFont(), x, y, 90, 12, Component.empty());

        if (client().mutable().pinnedQuery) {
            this.setValue(client().mutable().pinnedText);
            this.addFormatter((text, offset) -> FormattedCharSequence.forward(text, Style.EMPTY.withItalic(italic)));
        }

        this.setMaxLength(50);

        if (client().general().theme.searchBarTransparent() && !client().searching().searchBarAppearance.black()) {
            this.setTextShadow(false);
            int textColor = client().searching().searchBarTextColor;
            if (client().searching().searchBarTextColor == DEFAULT_TRANSPARENT_SEARCH_BAR_TEXT_COLOR
                    && (!client().general().theme.vanilla() || client().searching().searchBarAppearance.transparent())) {
                textColor = CommonColors.WHITE;
            }
            if (client().general().theme.vanilla() && client().searching().searchBarAppearance.transparent()) {
                textColor = client().searching().searchBarTextColor;
            }
            this.setTextColor(textColor);
            this.addFormatter((text, offset) -> FormattedCharSequence.forward(text, Style.EMPTY.withUnderlined(client().searching().underlineText)));
            this.setCentered(true);
        } else {
            this.setHint(Component.translatable("qualityofqueso.gui.search.placeholder").withStyle(ChatFormatting.ITALIC));
        }
    }

    /**
     * @return new widget sprites for the search bar.
     */
    public static WidgetSprites getSprites() {
        return new WidgetSprites(
                qoqIdentifier("widget/search/" + getWidgetPath(true) + "search_bar"),
                qoqIdentifier("widget/search/" + getWidgetPath(true) + "search_bar_highlighted")
        );
    }

    /**
     * Cancels out closing the screen if the search bar was pressed.
     */
    public static void hasClickedOnBox(double mx, double my, EditBox editBox, CallbackInfoReturnable<Boolean> cir) throws CancellationException {
        if (!(editBox instanceof SearchBar searchBar)) {
            return;
        }

        if (searchBar.isMouseOver(mx, my)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Updates saved text in real time.
     */
    @Override
    public void insertText(String input) {
        super.insertText(input);
        italic = false;
        updateClient(client -> client.mutable().pinnedText = this.getValue());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (this.isHovered()) {
            if (click.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                if (hasShiftDown()) {
                    updateClient(client -> {
                        client.mutable().pinnedQuery = !client.mutable().pinnedQuery;
                        italic = client.mutable().pinnedQuery;
                    });

                    if (this.getValue().isBlank()) {
                        this.setValue(client().mutable().pinnedText);
                    }

                    changedSaveSearchText = true;
                    playButtonClickSound(getSoundManager());
                } else {
                    this.setValue("");
                    this.setFocused(false);
                }

                return true;
            } else if (click.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                this.setFocused(true);
                this.onClick(click, doubled);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    /**
     * Checks if the mouse is over top of the panel.
     */
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if (!this.visible) {
            return false;
        }

        if (!client().searching().searchBarPosition.top() || client().searching().searchBarAppearance.black()) {
            return super.isMouseOver(mouseX, mouseY);
        }

        return mouseX >= (this.getX() - 4) && mouseX < (this.getX() + 4) + this.width && mouseY >= (this.getY() - 2) && mouseY < (this.getY() + 2) + this.height;
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        if (!client().searching().searchBarAppearance.black()) {
            if ((this.isFocused() || !client().searching().searchBarAppearance.transparent()) && client().searching().searchBarPosition.top()) {
                TextureBuilder.create(
                        graphics,
                        qoqIdentifier("widget/search/" + getWidgetPath(true) + "search_bar_overlay"),
                        this.getX() - 3,
                        this.getY() - 3,
                        OVERLAY_WIDTH,
                        OVERLAY_HEIGHT
                ).buildAndBlit(true);
            }

            if (!this.isFocused() && this.getValue().isEmpty() && client().general().theme.searchBarTransparent()) {
                TextureBuilder.create(
                        graphics,
                        SEARCH_TEXTURE,
                        this.getX() + (getScreen() instanceof InventoryScreen ? 78 : 80),
                        this.getY(),
                        12,
                        12
                ).buildAndBlit(true);
            }
        }

        super.extractWidgetRenderState(graphics);

        if (this.isHovered()) {
            if (changedSaveSearchText) {
                Component pinned = client().mutable().pinnedQuery
                        ? Component.literal("Pinned").withColor(ModConstants.MATCH_CASE_COLOR)
                        : Component.literal("Unpinned").withStyle(ChatFormatting.RED);

                drawTooltip(Component.translatable("qualityofqueso.gui.search_filtering.pin",
                        pinned
                ), graphics, true);
            } else if (client().general().tooltips.enabled() && this.getValue().isEmpty()) {
                Component matchCase = Component.literal(":").withStyle(ChatFormatting.BOLD).withColor(ModConstants.MATCH_CASE_COLOR);
                Component multiple = Component.literal(",").withStyle(ChatFormatting.ITALIC);
                Component tag = Component.literal("#").withStyle(ChatFormatting.ITALIC).withColor(ModConstants.TAG_COLOR);
                Component exclude = Component.literal("!").withStyle(ChatFormatting.BOLD).withColor(ModConstants.EXCLUDE_COLOR);
                Component mod = Component.literal("@").withStyle(ChatFormatting.ITALIC);

                drawTooltip(Component.translatable("qualityofqueso.gui.search_filtering",
                        multiple.copy(), tag.copy(), matchCase.copy(), exclude.copy(), mod.copy()
                ), graphics, true);
            }
        }
    }
}