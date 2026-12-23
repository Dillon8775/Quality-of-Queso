package net.dillon.qualityofqueso.mixin.client.screen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.dillon.dillonlib.util.TickValue;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.DraftIconButton;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.dillon.qualityofqueso.option.ClientOptionInstances.client;

@Mixin(PauseScreen.class)
public class PauseScreenMixin extends Screen {
    @Unique
    private DraftIconButton disconnectButton;
    @Unique
    private int disconnectButtonCooldown = -1;

    public PauseScreenMixin(Component pTitle) {
        super(pTitle);
    }

    /**
     * Grays out the disconnect button if anti-rage quit is enabled.
     * @return the new button.
     */
    @ModifyExpressionValue(method = "createPauseMenu", at = @At(value = "NEW", target = "(IILnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/client/gui/components/Tooltip;Ljava/util/function/Predicate;)Lnet/minecraft/client/gui/screens/reporting/DraftIconButton;"))
    private DraftIconButton grayoutButton(DraftIconButton button) {
        if (!client().gui().antiRageQuit) {
            return button;
        }

        int antiRageCooldown = client().gui().antiRageCooldown;
        if (antiRageCooldown != 0) {
            disconnectButtonCooldown = new TickValue(antiRageCooldown).toTicksSeconds();
        }

        button.active = false;
        button.setTooltip(Tooltip.create(Component.translatable("qualityofqueso.gui.disconnect")));
        disconnectButton = button;
        return button;
    }

    /**
     * Ticks the cooldown for the disconnect button to be active.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void tickDisconnectButtonCooldown(CallbackInfo ci) {
        if (!client().gui().antiRageQuit || client().gui().antiRageCooldown == 0 || disconnectButtonCooldown == -1 || disconnectButton == null) {
            return;
        }

        if (disconnectButtonCooldown > 0) {
            disconnectButtonCooldown--;
        }

        if (disconnectButtonCooldown == 0) {
            disconnectButton.active = true;
            disconnectButtonCooldown = client().gui().antiRageCooldown;
        }
    }
}