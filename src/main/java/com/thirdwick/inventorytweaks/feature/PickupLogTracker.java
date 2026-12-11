package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class PickupLogTracker {
    private static final Map<String, Snapshot> previous = new LinkedHashMap<String, Snapshot>();
    private static final Map<String, Entry> entries = new LinkedHashMap<String, Entry>();
    private static boolean baselineReady;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null) {
            previous.clear();
            baselineReady = false;
            return;
        }
        long now = System.currentTimeMillis();
        Map<String, Snapshot> current = snapshot(minecraft.thePlayer.inventory.mainInventory);
        if (baselineReady) {
            for (Map.Entry<String, Snapshot> currentEntry : current.entrySet()) {
                Snapshot old = previous.get(currentEntry.getKey());
                int difference = currentEntry.getValue().count - (old == null ? 0 : old.count);
                if (difference > 0) {
                    addEntry(currentEntry.getKey(), difference, currentEntry.getValue().name, now);
                }
            }
            if (InventoryTweaksMod.config != null && InventoryTweaksMod.config.pickupLogShowDecreases) {
                for (Map.Entry<String, Snapshot> oldEntry : previous.entrySet()) {
                    Snapshot currentValue = current.get(oldEntry.getKey());
                    int difference = oldEntry.getValue().count - (currentValue == null ? 0 : currentValue.count);
                    if (difference > 0) {
                        addEntry(oldEntry.getKey(), -difference, oldEntry.getValue().name, now);
                    }
                }
            }
        }
        previous.clear();
        previous.putAll(current);
        baselineReady = true;
        removeExpired(now);
    }

    public static List<Entry> getVisibleEntries() {
        removeExpired(System.currentTimeMillis());
        return new ArrayList<Entry>(entries.values());
    }

    private static Map<String, Snapshot> snapshot(ItemStack[] inventory) {
        Map<String, Snapshot> result = new LinkedHashMap<String, Snapshot>();
        for (ItemStack stack : inventory) {
            if (stack == null || stack.getItem().getRegistryName() == null) {
                continue;
            }
            String key = stack.getItem().getRegistryName() + ":" + stack.getItemDamage() + ":"
                    + (stack.hasTagCompound() ? stack.getTagCompound().toString() : "");
            Snapshot value = result.get(key);
            if (value == null) {
                result.put(key, new Snapshot(stack.stackSize, stack.getDisplayName()));
            } else {
                value.count += stack.stackSize;
            }
        }
        return result;
    }

    private static void addEntry(String key, int amount, String name, long now) {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.pickupLogEnabled) {
            return;
        }
        long duration = Math.max(1L, Math.round(InventoryTweaksMod.config.pickupLogFadeSeconds * 1000.0F));
        Entry entry = entries.get(key);
        if (entry == null || now >= entry.expiresAt) {
            entry = new Entry(key, amount, name, now, now + duration, duration);
            entries.put(key, entry);
        } else {
            entry.amount += amount;
            entry.expiresAt = now + duration;
            entry.duration = duration;
            if (entry.amount == 0) {
                entries.remove(key);
            }
        }
    }

    private static void removeExpired(long now) {
        Iterator<Entry> iterator = entries.values().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().expiresAt <= now) {
                iterator.remove();
            }
        }
    }

    public static final class Entry {
        public final String key;
        public int amount;
        public final String name;
        public final long createdAt;
        public long expiresAt;
        public long duration;

        private Entry(String key, int amount, String name, long createdAt, long expiresAt, long duration) {
            this.key = key;
            this.amount = amount;
            this.name = name;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
            this.duration = duration;
        }
    }

    private static final class Snapshot {
        private int count;
        private final String name;

        private Snapshot(int count, String name) {
            this.count = count;
            this.name = name;
        }
    }
}
