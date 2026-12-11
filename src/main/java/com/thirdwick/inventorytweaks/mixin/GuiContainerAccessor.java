package com.thirdwick.inventorytweaks.mixin;

import net.minecraft.client.gui.inventory.GuiContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiContainer.class)
public interface GuiContainerAccessor {
    @Accessor("guiLeft")
    int tarotinventorytweaks$getGuiLeft();

    @Accessor("guiTop")
    int tarotinventorytweaks$getGuiTop();
}
