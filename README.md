# Inventory Tweaks

Client-only Minecraft 1.8.9 Forge mod using OneConfig. It adds local item
overlays, tooltip helpers, container search, draggable HUD readouts, and dropped
item labels. It does not send inventory actions or other feature-specific data
to the server.

## Use

- Run `/invtweaks` to open the OneConfig settings.
- Find every feature and its controls grouped by feature in that config.
- Move HUD readouts, including each tracked item counter, in OneConfig's HUD
  editor. Held-item and tracked-item-counter HUD positions and HUD-editor
  scales are saved after you finish moving or resizing them.
- In **Held Item Count**, turn off **Show item name** to display only the
  count.
- In the Item Counter section, add multiple registry IDs at once using
  commas, semicolons, or newlines, then click **Add listed items**. Use
  **Apply tracked list** after manually editing the saved list.
- Press Ctrl+F in an inventory or container to search item names, lore, and
  enchantment names. Use the Regex button to toggle regular expressions.

Settings are stored in `.minecraft/config/tarotinventorytweaks.json`.

## Build

Use JDK 17 or newer to run Gradle. The mod itself targets Java 8 bytecode.
On Windows, run:

```powershell
.\gradlew.bat build
```

The distributable jar is written to `build\libs\` with the `-all.jar` suffix.
