package com.thirdwick.inventorytweaks.hud;

import cc.polyfrost.oneconfig.hud.SingleTextHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.util.ItemStackUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;

public class HeldItemCountHud extends SingleTextHud {
    private long layoutSaveAt;
    private boolean layoutDirty;

    public HeldItemCountHud() {
        super("Held Item Count", true, 16, 110);
    }

    @Override
    protected String getText(boolean example) {
        if (example) {
            return InventoryTweaksMod.config == null || InventoryTweaksMod.config.heldItemCountShowName ? "Wool: 134"
                    : "134";
        }
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.heldItemCountEnabled) {
            return "";
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return "";
        }
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return "";
        }
        ItemStack target = held;
        if (held.getItem() instanceof ItemBow) {
            target = new ItemStack(Items.arrow);
        }
        int count = ItemStackUtil.countInventory(player, target, false, false);
        if (InventoryTweaksMod.config.heldItemCountShowName) {
            return target.getDisplayName() + ": " + count;
        }
        return Integer.toString(count);
    }

    public void setSavedLayout(float x, float y, float savedScale) {
        position.setHud(this);
        setScale(Math.max(0.3F, Math.min(10.0F, savedScale)), false);
        position.setPosition(x, y);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float hudScale, boolean example) {
        super.draw(matrices, x, y, hudScale, example);
        if (InventoryTweaksMod.config == null || (example && !isHudEditorOpen())) {
            return;
        }
        if (Math.abs(x - InventoryTweaksMod.config.heldItemCountHudX) > 0.5F
                || Math.abs(y - InventoryTweaksMod.config.heldItemCountHudY) > 0.5F
                || Math.abs(hudScale - InventoryTweaksMod.config.heldItemCountHudScale) > 0.001F) {
            InventoryTweaksMod.config.heldItemCountHudX = x;
            InventoryTweaksMod.config.heldItemCountHudY = y;
            InventoryTweaksMod.config.heldItemCountHudScale = hudScale;
            layoutDirty = true;
            layoutSaveAt = System.currentTimeMillis() + 750L;
        } else if (layoutDirty && System.currentTimeMillis() >= layoutSaveAt) {
            layoutDirty = false;
            InventoryTweaksMod.config.save();
        }
    }

    private static boolean isHudEditorOpen() {
        return Minecraft.getMinecraft().currentScreen != null && "cc.polyfrost.oneconfig.internal.gui.HudGui"
                .equals(Minecraft.getMinecraft().currentScreen.getClass().getName());
    }
}
