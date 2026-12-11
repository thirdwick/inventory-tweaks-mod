package com.thirdwick.inventorytweaks.hud;

import cc.polyfrost.oneconfig.hud.SingleTextHud;
import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class FreeSlotsHud extends SingleTextHud {
    public FreeSlotsHud() {
        super("Free Slots", true, 16, 16);
    }

    @Override
    protected String getText(boolean example) {
        if (example) {
            return "Free slots: 12/36";
        }
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.freeSlotsEnabled) {
            return "";
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return "Free slots: 36/36";
        }
        int free = 0;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack == null) {
                free++;
            }
        }
        String text = "Free slots: " + free + "/36";
        return free <= InventoryTweaksMod.config.freeSlotsWarningThreshold ? "\u00a7c" + text : text;
    }
}
