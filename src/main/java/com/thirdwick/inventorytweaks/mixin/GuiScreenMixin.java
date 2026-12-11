package com.thirdwick.inventorytweaks.mixin;

import com.thirdwick.inventorytweaks.feature.ScrollableTooltips;
import net.minecraft.client.gui.GuiScreen;
import com.thirdwick.inventorytweaks.feature.InventorySearch;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {
    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void tarotinventorytweaks$resetTooltipScrollState(int mouseX, int mouseY, float partialTicks,
            CallbackInfo callback) {
        ScrollableTooltips.beginFrame();
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"))
    private void tarotinventorytweaks$toggleSearchRegex(GuiButton button, CallbackInfo callback) {
        if (button != null && button.id == InventorySearch.REGEX_BUTTON_ID) {
            InventorySearch.toggleRegex();
            button.displayString = InventorySearch.isRegex() ? "Regex: On" : "Regex: Off";
        }
    }

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void tarotinventorytweaks$consumeTooltipScroll(CallbackInfo callback) {
        if (ScrollableTooltips.consumeWheel(Mouse.getEventDWheel())) {
            callback.cancel();
        }
    }
}
