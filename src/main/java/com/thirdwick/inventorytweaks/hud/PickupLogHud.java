package com.thirdwick.inventorytweaks.hud;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.feature.PickupLogTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

import java.util.List;

public class PickupLogHud extends BasicHud {
    public PickupLogHud() {
        super(true, 16, 60, 1.0F, false, false, 0.0F, 0.0F, 0.0F, new OneColor(0, 0, 0, 0), false, 0.0F,
                new OneColor(0, 0, 0, 0));
    }

    @Override
    protected void draw(UMatrixStack matrixStack, float x, float y, float scale, boolean example) {
        if (!example && (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.pickupLogEnabled)) {
            return;
        }
        List<PickupLogTracker.Entry> visible = PickupLogTracker.getVisibleEntries();
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.scale(scale, scale, 1.0F);
            int row = 0;
            if (example) {
                Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("+3 Cobblestone", 0, 0, 0xFFFFFFFF);
                return;
            }
            long now = System.currentTimeMillis();
            for (PickupLogTracker.Entry entry : visible) {
                float fade = Math.max(0.0F, Math.min(1.0F, (entry.expiresAt - now) / (float) entry.duration));
                int alpha = Math.round(fade * 255.0F);
                int color = (alpha << 24) | 0x00FFFFFF;
                String line = (entry.amount > 0 ? "+" : "") + entry.amount + " " + entry.name;
                Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(line, 0, row * 10, color);
                row++;
            }
        } finally {
            GlStateManager.popMatrix();
        }
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        if (example) {
            return Minecraft.getMinecraft().fontRendererObj.getStringWidth("+3 Cobblestone");
        }
        int width = 0;
        for (PickupLogTracker.Entry entry : PickupLogTracker.getVisibleEntries()) {
            String line = (entry.amount > 0 ? "+" : "") + entry.amount + " " + entry.name;
            width = Math.max(width, Minecraft.getMinecraft().fontRendererObj.getStringWidth(line));
        }
        return width;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return Math.max(1, example ? 1 : PickupLogTracker.getVisibleEntries().size()) * 10.0F;
    }
}
