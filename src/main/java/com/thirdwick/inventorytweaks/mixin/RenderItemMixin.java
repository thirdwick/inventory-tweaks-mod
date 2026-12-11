package com.thirdwick.inventorytweaks.mixin;

import com.thirdwick.inventorytweaks.render.ItemOverlayRenderer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public abstract class RenderItemMixin {
    @Inject(method = "renderItemOverlayIntoGUI", at = @At("HEAD"))
    private void tarotinventorytweaks$drawItemOverlays(FontRenderer fontRenderer, ItemStack stack, int x, int y,
            String text, CallbackInfo callback) {
        ItemOverlayRenderer.draw(fontRenderer, stack, x, y);
    }

    @ModifyArg(method = "renderItemOverlayIntoGUI", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"), index = 3)
    private int tarotinventorytweaks$colorStackCount(int vanillaColor) {
        return ItemOverlayRenderer.getStackCountColor(vanillaColor);
    }

    @Inject(method = "renderItemOverlayIntoGUI", at = @At("RETURN"))
    private void tarotinventorytweaks$clearOverlayStack(FontRenderer fontRenderer, ItemStack stack, int x, int y,
            String text, CallbackInfo callback) {
        ItemOverlayRenderer.clearCurrentStack();
    }
}
