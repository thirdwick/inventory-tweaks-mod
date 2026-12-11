package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public class ScrollableTooltips {
    private static ItemStack hoveredStack;
    private static boolean scrollable;
    private static int scrollOffset;
    private static int maximumOffset;

    public static void beginFrame() {
        scrollable = false;
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.scrollableTooltipsEnabled) {
            hoveredStack = null;
            scrollable = false;
            scrollOffset = 0;
            return;
        }
        if (hoveredStack == null || !ItemStack.areItemStacksEqual(hoveredStack, event.itemStack)) {
            hoveredStack = event.itemStack.copy();
            scrollOffset = 0;
        }

        List<String> lines = new ArrayList<String>(event.toolTip);
        ScaledResolution resolution = new ScaledResolution(Minecraft.getMinecraft());
        int lineLimit = Math.max(4, (resolution.getScaledHeight() - 40) / 10);
        if (lines.size() <= lineLimit || !isModifierActive()) {
            scrollable = false;
            maximumOffset = 0;
            return;
        }

        int contentLimit = lineLimit - 2;
        maximumOffset = Math.max(0, lines.size() - contentLimit);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maximumOffset));
        event.toolTip.clear();
        if (scrollOffset > 0) {
            event.toolTip.add("\u25B2");
        }
        int end = Math.min(lines.size(), scrollOffset + contentLimit);
        event.toolTip.addAll(lines.subList(scrollOffset, end));
        if (end < lines.size()) {
            event.toolTip.add("\u25BC");
        }
        scrollable = true;
    }

    public static boolean consumeWheel(int wheelDelta) {
        if (wheelDelta == 0 || !scrollable || !isModifierActive()) {
            return false;
        }
        scrollOffset = Math.max(0, Math.min(maximumOffset, scrollOffset - Integer.signum(wheelDelta)));
        return true;
    }

    private static boolean isModifierActive() {
        if (InventoryTweaksMod.config == null) {
            return false;
        }
        switch (InventoryTweaksMod.config.tooltipScrollModifier) {
        case 1:
            return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
        case 2:
            return Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        case 3:
            return Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        default:
            return true;
        }
    }
}
