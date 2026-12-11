package com.thirdwick.inventorytweaks.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.annotations.Button;
import cc.polyfrost.oneconfig.config.annotations.Text;
import com.thirdwick.inventorytweaks.hud.FreeSlotsHud;
import com.thirdwick.inventorytweaks.hud.PickupLogHud;
import com.thirdwick.inventorytweaks.hud.ItemCounterHud;
import com.thirdwick.inventorytweaks.hud.HeldItemCountHud;
import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.util.ItemStackUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventoryTweaksConfig extends Config {
    @Switch(name = "Enabled", category = "Durability Display")
    public boolean durabilityEnabled = true;

    @Dropdown(name = "Display", options = { "Off", "Number remaining", "Percent" }, category = "Durability Display")
    public int durabilityDisplay = 1;

    @Switch(name = "Enabled", category = "Dim Items About to Break")
    public boolean dimBreakingItems = true;

    @Slider(name = "Threshold percent", min = 1, max = 50, step = 1, category = "Dim Items About to Break")
    public float breakThresholdPercent = 10.0F;

    @Color(name = "Tint", allowAlpha = true, category = "Dim Items About to Break")
    public OneColor breakTint = new OneColor(255, 0, 0, 80);

    @Switch(name = "Enabled", category = "Stack-Count Color")
    public boolean stackCountColorEnabled = true;

    @Slider(name = "Low-count threshold percent", min = 1, max = 99, step = 1, category = "Stack-Count Color")
    public float lowCountThresholdPercent = 25.0F;

    @Color(name = "Full-stack color", category = "Stack-Count Color")
    public OneColor fullStackColor = new OneColor(0, 255, 0);

    @Color(name = "Low-count color", category = "Stack-Count Color")
    public OneColor lowStackColor = new OneColor(255, 0, 0);

    @Switch(name = "Enabled", category = "Rarity Slot Borders")
    public boolean rarityBordersEnabled = true;

    @Switch(name = "Include common", category = "Rarity Slot Borders")
    public boolean includeCommonRarity = false;

    @Slider(name = "Border opacity", min = 0, max = 100, step = 1, category = "Rarity Slot Borders")
    public float rarityBorderOpacity = 80.0F;

    @Switch(name = "Enabled", category = "Enchantment Abbreviations")
    public boolean enchantmentAbbreviationsEnabled = true;

    @Switch(name = "Enabled", category = "Potion Duration")
    public boolean potionDurationEnabled = true;

    @Switch(name = "Enabled", category = "Potion Effect Symbol")
    public boolean potionSymbolEnabled = true;

    @Dropdown(name = "Display", options = { "Off", "Corner badge", "Replace icon" }, category = "Potion Effect Symbol")
    public int potionSymbolDisplay = 1;

    @Switch(name = "Enabled", category = "Hotbar Slot Numbers")
    public boolean hotbarSlotNumbersEnabled = true;

    @Switch(name = "Food value", category = "Tooltip Info Lines")
    public boolean foodTooltipInfoEnabled = true;

    @Switch(name = "Armor value", category = "Tooltip Info Lines")
    public boolean armorTooltipInfoEnabled = true;

    @Switch(name = "Enabled", category = "Scrollable Tooltips")
    public boolean scrollableTooltipsEnabled = true;

    @Dropdown(name = "Modifier key", options = { "None", "Shift", "Ctrl", "Alt" }, category = "Scrollable Tooltips")
    public int tooltipScrollModifier;

    @Switch(name = "Enabled", category = "Search Box")
    public boolean searchBoxEnabled = true;

    @Switch(name = "Enabled", category = "Free Slots Counter")
    public boolean freeSlotsEnabled = true;

    @Slider(name = "Warning threshold", min = 0, max = 36, step = 1, category = "Free Slots Counter")
    public float freeSlotsWarningThreshold = 3.0F;

    @HUD(name = "Free Slots", category = "Free Slots Counter")
    public FreeSlotsHud freeSlotsHud = new FreeSlotsHud();

    @Switch(name = "Enabled", category = "Item Pickup Log")
    public boolean pickupLogEnabled = true;

    @Slider(name = "Fade time (seconds)", min = 1, max = 15, step = 1, category = "Item Pickup Log")
    public float pickupLogFadeSeconds = 4.0F;

    @Switch(name = "Show decreases", category = "Item Pickup Log")
    public boolean pickupLogShowDecreases;

    @HUD(name = "Pickup Log", category = "Item Pickup Log")
    public PickupLogHud pickupLogHud = new PickupLogHud();

    @Switch(name = "Enabled", category = "Hide Held Item Name")
    public boolean hideHeldItemNameEnabled = true;

    @Switch(name = "Enabled", category = "Best Tool Highlight")
    public boolean bestToolHighlightEnabled = true;

    @Color(name = "Highlight color", allowAlpha = true, category = "Best Tool Highlight")
    public OneColor bestToolHighlightColor = new OneColor(0, 255, 0, 200);

    @Switch(name = "Enabled", category = "Open Chest Total")
    public boolean chestTotalEnabled = true;

    @Switch(name = "Enabled", category = "Item Counter")
    public boolean itemCounterEnabled = true;

    @Switch(name = "Enabled", category = "Held Item Count")
    public boolean heldItemCountEnabled = true;

    @Switch(name = "Show item name", category = "Held Item Count")
    public boolean heldItemCountShowName = true;

    @HUD(name = "Held Item Count", category = "Held Item Count")
    public HeldItemCountHud heldItemCountHud = new HeldItemCountHud();

    public float heldItemCountHudX = 16.0F;
    public float heldItemCountHudY = 110.0F;
    public float heldItemCountHudScale = 1.0F;

    @Switch(name = "Enabled", category = "Dropped Item Labels")
    public boolean droppedItemLabelsEnabled = true;

    @Slider(name = "Maximum distance", min = 4, max = 64, step = 1, category = "Dropped Item Labels")
    public float droppedItemLabelDistance = 24.0F;

    @Switch(name = "Uncommon rarity and above only", category = "Dropped Item Labels")
    public boolean droppedItemLabelRarityFilter;

    @Text(name = "Bulk item IDs", placeholder = "minecraft:stone, minecraft:iron_ingot", category = "Item Counter", subcategory = "Bulk management")
    public String bulkItemIds = "";

    @Text(name = "Tracked item IDs", placeholder = "Comma-separated registry IDs", category = "Item Counter", subcategory = "Bulk management")
    public String trackedItemIds = "";

    @Button(name = "Bulk management", text = "Add listed items", category = "Item Counter", subcategory = "Bulk management")
    public transient Runnable addItemCountersButton = new Runnable() {
        @Override
        public void run() {
            addBulkItemCounters();
        }
    };

    @Button(name = "Bulk management", text = "Apply tracked list", category = "Item Counter", subcategory = "Bulk management")
    public transient Runnable applyItemCounterListButton = new Runnable() {
        @Override
        public void run() {
            refreshItemCounterHuds();
            notifyItemCounterStatus(itemCounterStatus.isEmpty() ? "Updated item counters." : itemCounterStatus);
        }
    };

    @Button(name = "Bulk management", text = "Clear all counters", category = "Item Counter", subcategory = "Bulk management")
    public transient Runnable clearItemCountersButton = new Runnable() {
        @Override
        public void run() {
            trackedItemIds = "";
            refreshItemCounterHuds();
            notifyItemCounterStatus("Removed all item counters.");
        }
    };

    @Dropdown(name = "Display style", options = { "Icon + count", "Count only",
            "Name + count" }, category = "Item Counter", subcategory = "Appearance")
    public int itemCounterStyle;

    @Dropdown(name = "Count format", options = { "Total items", "Stack count",
            "Items + stacks" }, category = "Item Counter", subcategory = "Appearance")
    public int itemCounterFormat;

    @Slider(name = "HUD scale", min = 50, max = 200, step = 1, category = "Item Counter", subcategory = "Appearance")
    public float itemCounterScale = 120.0F;

    @Switch(name = "Background", category = "Item Counter", subcategory = "Appearance")
    public boolean itemCounterBackground = true;

    @Slider(name = "Background opacity", min = 0, max = 100, step = 1, category = "Item Counter", subcategory = "Appearance")
    public float itemCounterBackgroundOpacity = 50.0F;

    @Color(name = "Count color", allowAlpha = true, category = "Item Counter", subcategory = "Appearance")
    public OneColor itemCounterColor = new OneColor(255, 255, 255, 255);

    @Switch(name = "Low-stock warning", category = "Item Counter", subcategory = "Warnings")
    public boolean itemCounterLowStockWarning = true;

    @Slider(name = "Warn below", min = 0, max = 999, step = 1, category = "Item Counter", subcategory = "Warnings")
    public float itemCounterWarnBelow = 5.0F;

    @Switch(name = "Show when count is zero", category = "Item Counter", subcategory = "Warnings")
    public boolean itemCounterShowAtZero;

    @Switch(name = "Count worn armor", category = "Item Counter", subcategory = "Counting")
    public boolean itemCounterCountArmor;

    @Switch(name = "Count shulker contents", category = "Item Counter", subcategory = "Counting")
    public boolean itemCounterCountShulkers;

    @HUD(name = "Item Counter", category = "Item Counter")
    public transient ItemCounterHud itemCounterHud;

    private transient String itemCounterStatus = "";
    private final transient Map<String, ItemCounterHud> itemCounterHuds = new LinkedHashMap<String, ItemCounterHud>();
    private final transient Map<String, Object> itemCounterHudKeys = new LinkedHashMap<String, Object>();
    public Map<String, ItemCounterHudLayout> itemCounterHudLayouts = new LinkedHashMap<String, ItemCounterHudLayout>();

    public InventoryTweaksConfig() {
        super(new Mod("Inventory Tweaks", ModType.UTIL_QOL), "tarotinventorytweaks.json");
        initialize();
        if (heldItemCountHud != null) {
            heldItemCountHud.setSavedLayout(heldItemCountHudX, heldItemCountHudY, heldItemCountHudScale);
        }
        refreshItemCounterHuds();
    }

    private void addBulkItemCounters() {
        List<String> merged = parseItemIds(trackedItemIds);
        List<String> invalid = new ArrayList<String>();
        for (String id : new ArrayList<String>(merged)) {
            if (ItemStackUtil.create(id, 0, 1) == null) {
                invalid.add(id);
                merged.remove(id);
            }
        }
        int added = 0;
        for (String id : parseItemIds(bulkItemIds)) {
            if (ItemStackUtil.create(id, 0, 1) == null) {
                invalid.add(id);
                continue;
            }
            if (!containsIgnoreCase(merged, id)) {
                merged.add(id);
                added++;
            }
        }
        trackedItemIds = joinItemIds(merged);
        bulkItemIds = "";
        refreshItemCounterHuds();
        itemCounterStatus = "Added " + added + " item counter(s).";
        if (!invalid.isEmpty()) {
            itemCounterStatus += " Skipped unknown item ID(s): " + joinItemIds(invalid);
        }
        notifyItemCounterStatus(itemCounterStatus);
    }

    private void refreshItemCounterHuds() {
        itemCounterStatus = "";
        if (itemCounterHudLayouts == null) {
            itemCounterHudLayouts = new LinkedHashMap<String, ItemCounterHudLayout>();
        }
        List<String> ids = parseItemIds(trackedItemIds);
        List<String> validIds = new ArrayList<String>();
        for (String id : ids) {
            if (ItemStackUtil.create(id, 0, 1) != null) {
                validIds.add(id);
            } else {
                itemCounterStatus = "Unknown item registry ID: " + id;
                InventoryTweaksMod.LOGGER.warn("Ignoring unknown item counter registry ID: {}", id);
            }
        }
        trackedItemIds = joinItemIds(validIds);
        for (String id : new ArrayList<String>(itemCounterHuds.keySet())) {
            if (!containsIgnoreCase(validIds, id)) {
                unregisterItemCounterHud(id);
            }
        }
        int index = 0;
        for (String id : validIds) {
            if (!itemCounterHuds.containsKey(id)) {
                ItemCounterHud hud = new ItemCounterHud(id, 16, 16 + index * 28);
                ItemCounterHudLayout layout = itemCounterHudLayouts.get(id);
                if (layout != null) {
                    hud.setSavedLayout(layout.x, layout.y, layout.scale);
                }
                if (registerItemCounterHud(id, hud)) {
                    itemCounterHuds.put(id, hud);
                }
            }
            index++;
        }
        save();
    }

    private void notifyItemCounterStatus(String message) {
        if (Minecraft.getMinecraft().thePlayer != null) {
            Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(message));
        } else {
            InventoryTweaksMod.LOGGER.info(message);
        }
    }

    private boolean registerItemCounterHud(final String id, ItemCounterHud hud) {
        try {
            final Field hudField = InventoryTweaksConfig.class.getField("itemCounterHud");
            Map.Entry<Field, Object> key = new Map.Entry<Field, Object>() {
                @Override
                public Field getKey() {
                    return hudField;
                }

                @Override
                public Object getValue() {
                    return InventoryTweaksConfig.this;
                }

                @Override
                public Object setValue(Object value) {
                    return null;
                }
            };
            hud.position.setHud(hud);
            hud.setConfig(this);
            getHudRegistry().put(key, hud);
            itemCounterHudKeys.put(id, key);
            return true;
        } catch (ReflectiveOperationException | IllegalStateException | SecurityException exception) {
            InventoryTweaksMod.LOGGER.error("Could not register an item counter HUD.", exception);
            itemCounterStatus = "Could not register item counter HUDs.";
            return false;
        }
    }

    private void unregisterItemCounterHud(String id) {
        Object key = itemCounterHudKeys.remove(id);
        if (key == null) {
            return;
        }
        try {
            getHudRegistry().remove(key);
            itemCounterHuds.remove(id);
        } catch (ReflectiveOperationException | IllegalStateException | SecurityException exception) {
            ItemCounterHud hud = itemCounterHuds.remove(id);
            if (hud != null) {
                hud.deactivate();
            }
            InventoryTweaksMod.LOGGER.error("Could not unregister an item counter HUD.", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<Object, Object> getHudRegistry() throws ReflectiveOperationException {
        Class<?> hudCore = Class.forName("cc.polyfrost.oneconfig.internal.hud.HudCore");
        Object registry = hudCore.getField("huds").get(null);
        if (!(registry instanceof Map<?, ?>)) {
            throw new IllegalStateException("OneConfig HUD registry is not a map.");
        }
        return (Map<Object, Object>) registry;
    }

    private static List<String> parseItemIds(String value) {
        List<String> result = new ArrayList<String>();
        if (value == null) {
            return result;
        }
        for (String part : value.split("[,;\\r\\n]+")) {
            String id = part.trim().toLowerCase(java.util.Locale.ROOT);
            if (!id.isEmpty() && !containsIgnoreCase(result, id)) {
                result.add(id);
            }
        }
        return result;
    }

    private static boolean containsIgnoreCase(List<String> values, String value) {
        for (String existing : values) {
            if (existing.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private static String joinItemIds(List<String> values) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) {
                result.append(", ");
            }
            result.append(value);
        }
        return result.toString();
    }

    public String getItemCounterStatus() {
        return itemCounterStatus;
    }

    public int countItem(ItemStack stack) {
        return ItemStackUtil.countInventory(Minecraft.getMinecraft().thePlayer, stack, itemCounterCountArmor,
                itemCounterCountShulkers);
    }

    public void saveHeldItemCountLayout(float x, float y, float scale) {
        heldItemCountHudX = x;
        heldItemCountHudY = y;
        heldItemCountHudScale = scale;
        save();
    }

    public void saveItemCounterLayout(String itemId, float x, float y, float scale) {
        if (itemCounterHudLayouts == null) {
            itemCounterHudLayouts = new LinkedHashMap<String, ItemCounterHudLayout>();
        }
        itemCounterHudLayouts.put(itemId, new ItemCounterHudLayout(x, y, scale));
        save();
    }

    public static final class ItemCounterHudLayout {
        public float x;
        public float y;
        public float scale;

        public ItemCounterHudLayout() {
        }

        public ItemCounterHudLayout(float x, float y, float scale) {
            this.x = x;
            this.y = y;
            this.scale = scale;
        }
    }
}
