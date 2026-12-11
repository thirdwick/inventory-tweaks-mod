package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HotbarSlotNumbers {
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || InventoryTweaksMod.config == null
                || !InventoryTweaksMod.config.hotbarSlotNumbersEnabled) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null || minecraft.currentScreen != null) {
            return;
        }
        ScaledResolution resolution = event.resolution;
        int left = resolution.getScaledWidth() / 2 - 91;
        int top = resolution.getScaledHeight() - 22;
        drawLabels(minecraft.fontRendererObj, left + 1, top + 2, 20);
    }

    public static void drawLabels(FontRenderer fontRenderer, int left, int top, int slotSpacing) {
        for (int slot = 0; slot < 9; slot++) {
            drawLabel(fontRenderer, slot, left + slot * slotSpacing, top);
        }
    }

    public static void drawLabel(FontRenderer fontRenderer, int slot, int x, int y) {
        int keyCode = Minecraft.getMinecraft().gameSettings.keyBindsHotbar[slot].getKeyCode();
        String label = GameSettings.getKeyDisplayString(keyCode);
        fontRenderer.drawStringWithShadow(label, x, y, 0xFFFFFFFF);
    }
}
