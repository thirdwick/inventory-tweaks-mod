package com.thirdwick.inventorytweaks.mixin;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GuiIngameMixin {
    @Inject(method = "renderSelectedItem", at = @At("HEAD"), cancellable = true)
    private void tarotinventorytweaks$hideHeldItemName(ScaledResolution resolution, CallbackInfo callback) {
        if (InventoryTweaksMod.config != null && InventoryTweaksMod.config.hideHeldItemNameEnabled) {
            callback.cancel();
        }
    }
}
