package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BestToolHighlight {
    @SubscribeEvent
    public void onHotbarOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || InventoryTweaksMod.config == null
                || !InventoryTweaksMod.config.bestToolHighlightEnabled) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        MovingObjectPosition hit = minecraft.objectMouseOver;
        if (player == null || minecraft.currentScreen != null || hit == null
                || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }
        BlockPos position = hit.getBlockPos();
        Block block = minecraft.theWorld.getBlockState(position).getBlock();
        ItemStack held = player.getHeldItem();
        float handStrength = held == null ? 1.0F : held.getStrVsBlock(block);
        float bestStrength = handStrength;
        int bestSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack candidate = player.inventory.getStackInSlot(slot);
            if (candidate == null) {
                continue;
            }
            float strength = candidate.getStrVsBlock(block);
            if (strength > bestStrength) {
                bestStrength = strength;
                bestSlot = slot;
            }
        }
        if (bestSlot < 0 || InventoryTweaksMod.config.bestToolHighlightColor == null) {
            return;
        }
        ScaledResolution resolution = event.resolution;
        int x = resolution.getScaledWidth() / 2 - 91 + bestSlot * 20;
        int y = resolution.getScaledHeight() - 22;
        int color = InventoryTweaksMod.config.bestToolHighlightColor.getRGB();
        Gui.drawRect(x, y, x + 22, y + 2, color);
        Gui.drawRect(x, y + 20, x + 22, y + 22, color);
        Gui.drawRect(x, y + 2, x + 2, y + 20, color);
        Gui.drawRect(x + 20, y + 2, x + 22, y + 20, color);
    }
}
