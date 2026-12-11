package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class DroppedItemLabels {
    @SubscribeEvent
    public void onWorldRender(RenderWorldLastEvent event) {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.droppedItemLabelsEnabled) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.thePlayer == null) {
            return;
        }
        float maxDistance = InventoryTweaksMod.config.droppedItemLabelDistance;
        double maximumDistanceSq = maxDistance * maxDistance;
        for (Object entity : minecraft.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityItem)) {
                continue;
            }
            EntityItem dropped = (EntityItem) entity;
            ItemStack stack = dropped.getEntityItem();
            if (stack == null || minecraft.thePlayer.getDistanceSqToEntity(dropped) > maximumDistanceSq) {
                continue;
            }
            if (InventoryTweaksMod.config.droppedItemLabelRarityFilter
                    && stack.getRarity().ordinal() < EnumRarity.UNCOMMON.ordinal()) {
                continue;
            }
            drawLabel(minecraft, dropped, stack, event.partialTicks, maxDistance);
        }
    }

    private static void drawLabel(Minecraft minecraft, EntityItem entity, ItemStack stack, float partialTicks,
            float maxDistance) {
        RenderManager renderManager = minecraft.getRenderManager();
        double distance = minecraft.thePlayer.getDistanceToEntity(entity);
        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - renderManager.viewerPosX;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - renderManager.viewerPosY
                + entity.height + 0.35D;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - renderManager.viewerPosZ;
        String text = stack.getDisplayName() + " x" + stack.stackSize;
        FontRenderer font = minecraft.fontRendererObj;
        int textWidth = font.getStringWidth(text);
        float scale = 0.025F + (float) Math.min(maxDistance, distance) * 0.0012F;

        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, z);
            GlStateManager.rotate(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-scale, -scale, scale);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            Gui.drawRect(-textWidth / 2 - 3, -2, textWidth / 2 + 3, font.FONT_HEIGHT + 2, 0x90000000);
            font.drawStringWithShadow(text, -textWidth / 2, 0, 0xFFFFFFFF);
        } finally {
            GlStateManager.depthMask(true);
            GlStateManager.enableDepth();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }
}
