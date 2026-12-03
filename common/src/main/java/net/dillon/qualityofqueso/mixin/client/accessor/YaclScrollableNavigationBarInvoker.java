package net.dillon.qualityofqueso.mixin.client.accessor;

import dev.isxander.yacl3.gui.tab.ScrollableNavigationBar;
import net.minecraft.client.gui.components.TabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ScrollableNavigationBar.class)
public interface YaclScrollableNavigationBarInvoker {
    @Invoker("ensureVisible")
    void invokeEnsureVisible(TabButton tabButton);
}