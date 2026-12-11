package com.thirdwick.inventorytweaks.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;

public final class ItemStackUtil {
    private ItemStackUtil() {
    }

    public static ItemStack create(String itemId, int metadata, int stackSize) {
        if (itemId == null || itemId.trim().isEmpty()) {
            return null;
        }
        Item item;
        try {
            item = Item.itemRegistry.getObject(new ResourceLocation(itemId.trim()));
        } catch (IllegalArgumentException exception) {
            return null;
        }
        return item == null ? null : new ItemStack(item, Math.max(1, Math.min(64, stackSize)), Math.max(0, metadata));
    }

    public static int countInventory(EntityPlayer player, ItemStack target, boolean countArmor, boolean countShulkers) {
        if (player == null || target == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            count += matchingItems(stack, target, countShulkers);
        }
        if (countArmor) {
            for (ItemStack stack : player.inventory.armorInventory) {
                count += matchingItems(stack, target, countShulkers);
            }
        }
        return count;
    }

    public static int countStacks(EntityPlayer player, ItemStack target, boolean countArmor, boolean countShulkers) {
        if (player == null || target == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            count += matchingStacks(stack, target, countShulkers);
        }
        if (countArmor) {
            for (ItemStack stack : player.inventory.armorInventory) {
                count += matchingStacks(stack, target, countShulkers);
            }
        }
        return count;
    }

    private static int matchingItems(ItemStack stack, ItemStack target, boolean countShulkers) {
        if (stack == null) {
            return 0;
        }
        return (matches(stack, target) ? stack.stackSize : 0)
                + (countShulkers ? countShulkerContents(stack, target, false) : 0);
    }

    private static int matchingStacks(ItemStack stack, ItemStack target, boolean countShulkers) {
        if (stack == null) {
            return 0;
        }
        return (matches(stack, target) ? 1 : 0) + (countShulkers ? countShulkerContents(stack, target, true) : 0);
    }

    private static int countShulkerContents(ItemStack container, ItemStack target, boolean countStacks) {
        if (!container.hasTagCompound()) {
            return 0;
        }
        NBTTagCompound blockEntityTag = container.getTagCompound().getCompoundTag("BlockEntityTag");
        NBTTagList items = blockEntityTag.getTagList("Items", 10);
        int count = 0;
        for (int index = 0; index < items.tagCount(); index++) {
            NBTTagCompound itemTag = items.getCompoundTagAt(index);
            Item item = Item.getByNameOrId(itemTag.getString("id"));
            if (item == target.getItem() && itemTag.getInteger("Damage") == target.getItemDamage()) {
                count += countStacks ? 1 : itemTag.getByte("Count");
            }
        }
        return count;
    }

    private static boolean matches(ItemStack stack, ItemStack target) {
        return stack.getItem() == target.getItem() && stack.getItemDamage() == target.getItemDamage();
    }
}
