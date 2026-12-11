package com.thirdwick.inventorytweaks.render;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.config.InventoryTweaksConfig;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemPotion;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public final class ItemOverlayRenderer {
    private static final ThreadLocal<ItemStack> CURRENT_STACK = new ThreadLocal<ItemStack>();
    private static final ResourceLocation INVENTORY_TEXTURE = new ResourceLocation(
            "textures/gui/container/inventory.png");
    private static final Map<Integer, String> ENCHANTMENT_ABBREVIATIONS = new HashMap<Integer, String>();

    static {
        ENCHANTMENT_ABBREVIATIONS.put(0, "P");
        ENCHANTMENT_ABBREVIATIONS.put(1, "FP");
        ENCHANTMENT_ABBREVIATIONS.put(2, "FF");
        ENCHANTMENT_ABBREVIATIONS.put(3, "BP");
        ENCHANTMENT_ABBREVIATIONS.put(4, "PP");
        ENCHANTMENT_ABBREVIATIONS.put(5, "R");
        ENCHANTMENT_ABBREVIATIONS.put(6, "A");
        ENCHANTMENT_ABBREVIATIONS.put(7, "Th");
        ENCHANTMENT_ABBREVIATIONS.put(8, "DS");
        ENCHANTMENT_ABBREVIATIONS.put(16, "Sh");
        ENCHANTMENT_ABBREVIATIONS.put(17, "Sm");
        ENCHANTMENT_ABBREVIATIONS.put(18, "B");
        ENCHANTMENT_ABBREVIATIONS.put(19, "K");
        ENCHANTMENT_ABBREVIATIONS.put(20, "FA");
        ENCHANTMENT_ABBREVIATIONS.put(21, "L");
        ENCHANTMENT_ABBREVIATIONS.put(32, "E");
        ENCHANTMENT_ABBREVIATIONS.put(33, "ST");
        ENCHANTMENT_ABBREVIATIONS.put(34, "U");
        ENCHANTMENT_ABBREVIATIONS.put(35, "F");
        ENCHANTMENT_ABBREVIATIONS.put(48, "Pw");
        ENCHANTMENT_ABBREVIATIONS.put(49, "Pu");
        ENCHANTMENT_ABBREVIATIONS.put(50, "Fl");
        ENCHANTMENT_ABBREVIATIONS.put(51, "I");
        ENCHANTMENT_ABBREVIATIONS.put(61, "Luck");
        ENCHANTMENT_ABBREVIATIONS.put(62, "Lu");
    }

    private ItemOverlayRenderer() {
    }

    public static void draw(FontRenderer fontRenderer, ItemStack stack, int x, int y) {
        if (stack == null) {
            return;
        }
        CURRENT_STACK.set(stack);
        InventoryTweaksConfig config = InventoryTweaksMod.config;
        drawBreakTint(stack, x, y, config);
        drawRarityBorder(stack, x, y, config);
        drawEnchantments(fontRenderer, stack, x, y, config);
        drawPotionSymbol(stack, x, y, config);
        drawPotionDuration(fontRenderer, stack, x, y, config);
        drawDurability(fontRenderer, stack, x, y, InventoryTweaksMod.config);
    }

    private static void drawPotionSymbol(ItemStack stack, int x, int y, InventoryTweaksConfig config) {
        if (config == null || !config.potionSymbolEnabled || config.potionSymbolDisplay == 0
                || !(stack.getItem() instanceof ItemPotion)) {
            return;
        }
        List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
        if (effects == null || effects.isEmpty()) {
            return;
        }
        Potion potion = Potion.potionTypes[effects.get(0).getPotionID()];
        if (potion == null) {
            return;
        }
        int icon = potion.getStatusIconIndex();
        int textureX = icon % 8 * 18;
        int textureY = 198 + icon / 8 * 18;
        Minecraft.getMinecraft().getTextureManager().bindTexture(INVENTORY_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        if (config.potionSymbolDisplay == 1) {
            GlStateManager.pushMatrix();
            try {
                GlStateManager.translate(x + 8, y, 0.0F);
                GlStateManager.scale(0.5F, 0.5F, 1.0F);
                TextureDrawer.draw(0, 0, textureX, textureY);
            } finally {
                GlStateManager.popMatrix();
            }
        } else {
            Gui.drawRect(x, y, x + 16, y + 16, 0xFF202020);
            GlStateManager.pushMatrix();
            try {
                GlStateManager.translate(x, y, 0.0F);
                GlStateManager.scale(16.0F / 18.0F, 16.0F / 18.0F, 1.0F);
                TextureDrawer.draw(0, 0, textureX, textureY);
            } finally {
                GlStateManager.popMatrix();
            }
        }
    }

    private static void drawPotionDuration(FontRenderer fontRenderer, ItemStack stack, int x, int y,
            InventoryTweaksConfig config) {
        if (config == null || !config.potionDurationEnabled || !(stack.getItem() instanceof ItemPotion)) {
            return;
        }
        List<PotionEffect> effects = ((ItemPotion) stack.getItem()).getEffects(stack);
        if (effects == null || effects.isEmpty()) {
            return;
        }
        int duration = -1;
        for (PotionEffect effect : effects) {
            if (effect.getDuration() > 0) {
                duration = effect.getDuration();
                break;
            }
        }
        if (duration < 0) {
            return;
        }
        int seconds = (duration + 19) / 20;
        String text = (seconds / 60) + ":" + String.format("%02d", seconds % 60);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y + 10, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 1.0F);
            fontRenderer.drawStringWithShadow(text, 0, 0, 0xFFFFFFFF);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private static void drawEnchantments(FontRenderer fontRenderer, ItemStack stack, int x, int y,
            InventoryTweaksConfig config) {
        if (config == null || !config.enchantmentAbbreviationsEnabled || !stack.isItemEnchanted()) {
            return;
        }
        Map<Integer, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
        if (enchantments.isEmpty()) {
            return;
        }
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 1.0F);
            int line = 0;
            for (Map.Entry<Integer, Integer> entry : enchantments.entrySet()) {
                if (line >= 3) {
                    break;
                }
                Enchantment enchantment = Enchantment.getEnchantmentById(entry.getKey());
                if (enchantment == null) {
                    continue;
                }
                String abbreviation = ENCHANTMENT_ABBREVIATIONS.get(entry.getKey());
                if (abbreviation == null) {
                    String name = StatCollector.translateToLocal(enchantment.getName()).replaceAll("§.", "")
                            .replaceAll("[^A-Za-z]", "");
                    abbreviation = name.substring(0, Math.min(2, name.length()));
                }
                fontRenderer.drawStringWithShadow(abbreviation + entry.getValue(), 0, line * fontRenderer.FONT_HEIGHT,
                        0xFFFFFFFF);
                line++;
            }
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private static void drawRarityBorder(ItemStack stack, int x, int y, InventoryTweaksConfig config) {
        if (config == null || !config.rarityBordersEnabled || config.rarityBorderOpacity <= 0.0F) {
            return;
        }
        EnumRarity rarity = stack.getRarity();
        if (rarity == EnumRarity.COMMON && !config.includeCommonRarity) {
            return;
        }
        int color = rarityColor(rarity);
        int alpha = Math.round(Math.max(0.0F, Math.min(100.0F, config.rarityBorderOpacity)) * 2.55F);
        color = (color & 0x00FFFFFF) | (alpha << 24);
        Gui.drawRect(x, y, x + 16, y + 1, color);
        Gui.drawRect(x, y + 15, x + 16, y + 16, color);
        Gui.drawRect(x, y + 1, x + 1, y + 15, color);
        Gui.drawRect(x + 15, y + 1, x + 16, y + 15, color);
    }

    private static int rarityColor(EnumRarity rarity) {
        switch (rarity) {
        case UNCOMMON:
            return 0xFFFFAA00;
        case RARE:
            return 0xFF55FFFF;
        case EPIC:
            return 0xFFFF55FF;
        default:
            return 0xFFFFFFFF;
        }
    }

    private static final class TextureDrawer extends Gui {
        private static void draw(int x, int y, int textureX, int textureY) {
            new TextureDrawer().drawTexturedModalRect(x, y, textureX, textureY, 18, 18);
        }
    }

    public static void clearCurrentStack() {
        CURRENT_STACK.remove();
    }

    public static int getStackCountColor(int vanillaColor) {
        ItemStack stack = CURRENT_STACK.get();
        InventoryTweaksConfig config = InventoryTweaksMod.config;
        if (stack == null || config == null || !config.stackCountColorEnabled || stack.stackSize <= 1
                || stack.getMaxStackSize() <= 1) {
            return vanillaColor;
        }
        int maximum = stack.getMaxStackSize();
        if (stack.stackSize >= maximum) {
            return config.fullStackColor == null ? vanillaColor : config.fullStackColor.getRGB() & 0xFFFFFF;
        }
        if (stack.stackSize * 100.0F / maximum <= config.lowCountThresholdPercent) {
            return config.lowStackColor == null ? vanillaColor : config.lowStackColor.getRGB() & 0xFFFFFF;
        }
        return vanillaColor;
    }

    private static void drawBreakTint(ItemStack stack, int x, int y, InventoryTweaksConfig config) {
        if (config == null || !config.dimBreakingItems || !stack.isItemDamaged() || stack.getMaxDamage() <= 0) {
            return;
        }
        float remainingPercent = (stack.getMaxDamage() - stack.getItemDamage()) * 100.0F / stack.getMaxDamage();
        if (remainingPercent <= config.breakThresholdPercent && config.breakTint != null) {
            Gui.drawRect(x, y, x + 16, y + 16, config.breakTint.getRGB());
        }
    }

    private static void drawDurability(FontRenderer fontRenderer, ItemStack stack, int x, int y,
            InventoryTweaksConfig config) {
        if (config == null || !config.durabilityEnabled || config.durabilityDisplay == 0 || !stack.isItemDamaged()
                || stack.getMaxDamage() <= 0) {
            return;
        }
        int remaining = Math.max(0, stack.getMaxDamage() - stack.getItemDamage());
        int percent = Math.round(remaining * 100.0F / stack.getMaxDamage());
        String text = config.durabilityDisplay == 2 ? percent + "%" : Integer.toString(remaining);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y + 10, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 1.0F);
            fontRenderer.drawStringWithShadow(text, 0, 0, durabilityColor(percent));
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private static int durabilityColor(int percent) {
        float progress = Math.max(0, Math.min(100, percent)) / 50.0F;
        if (progress <= 1.0F) {
            int green = Math.round(255.0F * progress);
            return 0xFFFF0000 | (green << 8);
        }
        int red = Math.round(255.0F * (2.0F - progress));
        return 0xFF00FF00 | (red << 16);
    }
}
