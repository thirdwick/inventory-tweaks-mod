package com.thirdwick.inventorytweaks.hud;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.config.InventoryTweaksConfig;
import com.thirdwick.inventorytweaks.util.ItemStackUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

public class ItemCounterHud extends BasicHud {
    private final String itemId;
    private long layoutSaveAt;
    private boolean layoutDirty;

    public ItemCounterHud(String itemId, float x, float y) {
        super(true, x, y, 1.0F, false, false, 0.0F, 0.0F, 0.0F, new OneColor(0, 0, 0, 0), false, 0.0F,
                new OneColor(0, 0, 0, 0));
        this.itemId = itemId;
        position.setHud(this);
    }

    public void deactivate() {
        enabled = false;
    }

    public void setSavedLayout(float x, float y, float savedScale) {
        position.setHud(this);
        setScale(Math.max(0.3F, Math.min(10.0F, savedScale)), false);
        position.setPosition(x, y);
    }

    @Override
    protected void draw(UMatrixStack matrices, float x, float y, float hudScale, boolean example) {
        InventoryTweaksConfig config = InventoryTweaksMod.config;
        if (!example && (config == null || !config.itemCounterEnabled)) {
            return;
        }
        syncLayout(x, y, hudScale, example, config);
        Cell cell = createCell(config, example, hudScale);
        if (cell == null) {
            return;
        }
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.scale(cell.scale, cell.scale, 1.0F);
            if (cell.backgroundColor != 0) {
                Gui.drawRect(0, 0, cell.width, cell.height, cell.backgroundColor);
            }
            if (cell.stack != null && cell.iconSize > 0) {
                Minecraft minecraft = Minecraft.getMinecraft();
                GlStateManager.enableRescaleNormal();
                RenderHelper.enableGUIStandardItemLighting();
                minecraft.getRenderItem().renderItemAndEffectIntoGUI(cell.stack, 2, 1);
                minecraft.getRenderItem().renderItemOverlays(minecraft.fontRendererObj, cell.stack, 2, 1);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableRescaleNormal();
            }
            int labelX = cell.iconSize == 0 ? 2 : 23;
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(cell.text, labelX, 5, cell.textColor);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private void syncLayout(float x, float y, float hudScale, boolean example, InventoryTweaksConfig config) {
        if (config == null || (example && !isHudEditorOpen())) {
            return;
        }
        InventoryTweaksConfig.ItemCounterHudLayout layout = config.itemCounterHudLayouts == null ? null
                : config.itemCounterHudLayouts.get(itemId);
        if (layout == null || Math.abs(x - layout.x) > 0.5F || Math.abs(y - layout.y) > 0.5F
                || Math.abs(hudScale - layout.scale) > 0.001F) {
            config.itemCounterHudLayouts.put(itemId, new InventoryTweaksConfig.ItemCounterHudLayout(x, y, hudScale));
            layoutDirty = true;
            layoutSaveAt = System.currentTimeMillis() + 750L;
        } else if (layoutDirty && System.currentTimeMillis() >= layoutSaveAt) {
            layoutDirty = false;
            config.saveItemCounterLayout(itemId, x, y, hudScale);
        }
    }

    private static boolean isHudEditorOpen() {
        return Minecraft.getMinecraft().currentScreen != null && "cc.polyfrost.oneconfig.internal.gui.HudGui"
                .equals(Minecraft.getMinecraft().currentScreen.getClass().getName());
    }

    @Override
    protected float getWidth(float hudScale, boolean example) {
        Cell cell = createCell(InventoryTweaksMod.config, example, hudScale);
        return cell == null ? 0.0F : cell.width * cell.scale;
    }

    @Override
    protected float getHeight(float hudScale, boolean example) {
        Cell cell = createCell(InventoryTweaksMod.config, example, hudScale);
        return cell == null ? 0.0F : cell.height * cell.scale;
    }

    private Cell createCell(InventoryTweaksConfig config, boolean example, float hudScale) {
        ItemStack stack = ItemStackUtil.create(itemId, 0, 1);
        if (stack == null) {
            return null;
        }
        String text;
        int itemCount;
        int stackCount;
        if (example) {
            itemCount = 64;
            stackCount = 1;
            text = formatText(stack.getDisplayName(), itemCount, stackCount,
                    config == null ? 0 : config.itemCounterStyle, config == null ? 0 : config.itemCounterFormat);
        } else {
            if (config == null) {
                return null;
            }
            itemCount = config.countItem(stack);
            if (itemCount == 0 && !config.itemCounterShowAtZero) {
                return null;
            }
            stackCount = ItemStackUtil.countStacks(Minecraft.getMinecraft().thePlayer, stack,
                    config.itemCounterCountArmor, config.itemCounterCountShulkers);
            text = formatText(stack.getDisplayName(), itemCount, stackCount, config.itemCounterStyle,
                    config.itemCounterFormat);
        }
        int iconSize = config != null && config.itemCounterStyle == 1 ? 0 : 16;
        float scale = hudScale * (config == null ? 1.2F : config.itemCounterScale / 100.0F);
        int textColor = config == null || config.itemCounterColor == null ? 0xFFFFFFFF
                : config.itemCounterColor.getRGB();
        if (!example && config.itemCounterLowStockWarning && itemCount <= config.itemCounterWarnBelow) {
            textColor = 0xFFFF7777;
        }
        int width = Math.max(24,
                (iconSize == 0 ? 0 : 21) + Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) + 4);
        int backgroundColor = 0;
        if (config != null && config.itemCounterBackground && config.itemCounterBackgroundOpacity > 0) {
            int alpha = Math.round(Math.max(0.0F, Math.min(100.0F, config.itemCounterBackgroundOpacity)) * 2.55F);
            backgroundColor = alpha << 24;
        }
        return new Cell(stack, text, width, 18, iconSize, scale, textColor, backgroundColor);
    }

    private static String formatText(String itemName, int items, int stacks, int style, int format) {
        String count = format == 1 ? stacks + " stacks"
                : format == 2 ? items + " items, " + stacks + " stacks" : Integer.toString(items);
        if (style == 1) {
            return count;
        }
        return style == 2 ? itemName + "  " + count : count;
    }

    private static final class Cell {
        private final ItemStack stack;
        private final String text;
        private final int width;
        private final int height;
        private final int iconSize;
        private final float scale;
        private final int textColor;
        private final int backgroundColor;

        private Cell(ItemStack stack, String text, int width, int height, int iconSize, float scale, int textColor,
                int backgroundColor) {
            this.stack = stack;
            this.text = text;
            this.width = width;
            this.height = height;
            this.iconSize = iconSize;
            this.scale = scale;
            this.textColor = textColor;
            this.backgroundColor = backgroundColor;
        }
    }
}
