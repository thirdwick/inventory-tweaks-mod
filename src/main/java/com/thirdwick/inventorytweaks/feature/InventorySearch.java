package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class InventorySearch {
    public static final int REGEX_BUTTON_ID = 0x71A0;
    private static String query = "";
    private static boolean regex;
    private static boolean fieldOpen;
    private static Pattern compiledPattern;

    private InventorySearch() {
    }

    public static String getQuery() {
        return query;
    }

    public static void setQuery(String value) {
        query = value == null ? "" : value;
        compilePattern();
    }

    public static boolean isRegex() {
        return regex;
    }

    public static void toggleRegex() {
        regex = !regex;
        compilePattern();
    }

    public static boolean isFieldOpen() {
        return fieldOpen;
    }

    public static void setFieldOpen(boolean open) {
        fieldOpen = open;
    }

    public static boolean matches(ItemStack stack) {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.searchBoxEnabled || query.trim().isEmpty()
                || stack == null) {
            return true;
        }
        String text = searchableText(stack);
        if (regex) {
            return compiledPattern != null && compiledPattern.matcher(text).find();
        }
        return text.toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT));
    }

    private static String searchableText(ItemStack stack) {
        StringBuilder text = new StringBuilder(stripFormatting(stack.getDisplayName()));
        if (stack.hasTagCompound()) {
            NBTTagCompound display = stack.getTagCompound().getCompoundTag("display");
            NBTTagList lore = display.getTagList("Lore", 8);
            for (int index = 0; index < lore.tagCount(); index++) {
                text.append(' ').append(stripFormatting(lore.getStringTagAt(index)));
            }
        }
        for (Map.Entry<Integer, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
            Enchantment enchantment = Enchantment.getEnchantmentById(entry.getKey());
            if (enchantment != null) {
                text.append(' ').append(stripFormatting(enchantment.getTranslatedName(entry.getValue())));
            }
        }
        return text.toString();
    }

    private static String stripFormatting(String value) {
        return value == null ? "" : value.replaceAll("(?i)§[0-9A-FK-OR]", "");
    }

    private static void compilePattern() {
        compiledPattern = null;
        if (!regex || query.isEmpty()) {
            return;
        }
        try {
            compiledPattern = Pattern.compile(query, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        } catch (PatternSyntaxException ignored) {
            compiledPattern = null;
        }
    }
}
