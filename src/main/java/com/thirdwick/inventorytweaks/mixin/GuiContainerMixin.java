package com.thirdwick.inventorytweaks.mixin;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import com.thirdwick.inventorytweaks.feature.HotbarSlotNumbers;
import com.thirdwick.inventorytweaks.feature.InventorySearch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {
    @Unique
    private GuiTextField tarotinventorytweaks$searchField;
    @Unique
    private GuiButton tarotinventorytweaks$regexButton;

    @Inject(method = "initGui", at = @At("TAIL"))
    private void tarotinventorytweaks$initSearch(CallbackInfo callback) {
        int screenWidth = new ScaledResolution(Minecraft.getMinecraft()).getScaledWidth();
        tarotinventorytweaks$searchField = new GuiTextField(0, Minecraft.getMinecraft().fontRendererObj,
                screenWidth / 2 - 100, 8, 178, 18);
        tarotinventorytweaks$searchField.setMaxStringLength(128);
        tarotinventorytweaks$searchField.setText(InventorySearch.getQuery());
        tarotinventorytweaks$regexButton = new GuiButton(InventorySearch.REGEX_BUTTON_ID, screenWidth / 2 + 81, 8, 45,
                18, regexButtonText());
        ((GuiScreenAccessor) this).tarotinventorytweaks$getButtonList().add(tarotinventorytweaks$regexButton);
        tarotinventorytweaks$updateSearchVisibility();
    }

    @Inject(method = "drawScreen", at = @At("TAIL"))
    private void tarotinventorytweaks$drawSearch(int mouseX, int mouseY, float partialTicks, CallbackInfo callback) {
        if (tarotinventorytweaks$searchField != null && InventorySearch.isFieldOpen()) {
            tarotinventorytweaks$searchField.drawTextBox();
            if (tarotinventorytweaks$searchField.getText().isEmpty()) {
                int screenWidth = new ScaledResolution(Minecraft.getMinecraft()).getScaledWidth();
                Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Search items", screenWidth / 2 - 96, 13,
                        0xFFAAAAAA);
            }
        }
        tarotinventorytweaks$drawChestTotal();
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void tarotinventorytweaks$handleSearchKeys(char typedChar, int keyCode, CallbackInfo callback)
            throws IOException {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.searchBoxEnabled) {
            return;
        }
        if (keyCode == Keyboard.KEY_F
                && (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL))) {
            InventorySearch.setFieldOpen(true);
            tarotinventorytweaks$updateSearchVisibility();
            callback.cancel();
            return;
        }
        if (tarotinventorytweaks$searchField == null || !InventorySearch.isFieldOpen()) {
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            InventorySearch.setFieldOpen(false);
            tarotinventorytweaks$searchField.setFocused(false);
            tarotinventorytweaks$updateSearchVisibility();
            callback.cancel();
            return;
        }
        if (tarotinventorytweaks$searchField.isFocused()) {
            tarotinventorytweaks$searchField.textboxKeyTyped(typedChar, keyCode);
            InventorySearch.setQuery(tarotinventorytweaks$searchField.getText());
            callback.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("TAIL"))
    private void tarotinventorytweaks$focusSearch(int mouseX, int mouseY, int mouseButton, CallbackInfo callback)
            throws IOException {
        if (tarotinventorytweaks$searchField != null && InventorySearch.isFieldOpen()) {
            tarotinventorytweaks$searchField.mouseClicked(mouseX, mouseY, mouseButton);
            int screenWidth = new ScaledResolution(Minecraft.getMinecraft()).getScaledWidth();
            tarotinventorytweaks$searchField.setFocused(
                    mouseX >= screenWidth / 2 - 100 && mouseX < screenWidth / 2 + 78 && mouseY >= 8 && mouseY < 26);
        }
    }

    @Inject(method = "drawSlot", at = @At("TAIL"))
    private void tarotinventorytweaks$drawHotbarKeyLabel(Slot slot, CallbackInfo callback) {
        if (slot == null) {
            return;
        }
        if (!InventorySearch.getQuery().trim().isEmpty() && !InventorySearch.matches(slot.getStack())) {
            Gui.drawRect(slot.xDisplayPosition, slot.yDisplayPosition, slot.xDisplayPosition + 18,
                    slot.yDisplayPosition + 18, 0xB0000000);
        }
        if (InventoryTweaksMod.config != null && InventoryTweaksMod.config.hotbarSlotNumbersEnabled
                && slot.inventory instanceof InventoryPlayer && slot.getSlotIndex() >= 0 && slot.getSlotIndex() < 9) {
            HotbarSlotNumbers.drawLabel(Minecraft.getMinecraft().fontRendererObj, slot.getSlotIndex(),
                    slot.xDisplayPosition + 1, slot.yDisplayPosition + 1);
        }
    }

    @Unique
    private void tarotinventorytweaks$drawChestTotal() {
        if (InventoryTweaksMod.config == null || !InventoryTweaksMod.config.chestTotalEnabled
                || Minecraft.getMinecraft().thePlayer == null
                || !(Minecraft.getMinecraft().thePlayer.openContainer instanceof ContainerChest)) {
            return;
        }
        ContainerChest container = (ContainerChest) Minecraft.getMinecraft().thePlayer.openContainer;
        IInventory chest = container.getLowerChestInventory();
        int total = 0;
        int stacks = 0;
        int free = 0;
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
            ItemStack stack = chest.getStackInSlot(slot);
            if (stack == null) {
                free++;
            } else {
                total += stack.stackSize;
                stacks++;
            }
        }
        GuiContainerAccessor access = (GuiContainerAccessor) this;
        int x = access.tarotinventorytweaks$getGuiLeft();
        int y = Math.max(2, access.tarotinventorytweaks$getGuiTop() - 23);
        String text = "Total: " + total + " items in " + stacks + " stacks, " + free + " free slots";
        int panelWidth = Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) + 10;
        Gui.drawRect(x, y, x + panelWidth, y + 20, 0xC0000000);
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(text, x + 5, y + 6, 0xFFFFFFFF);
    }

    @Unique
    private String regexButtonText() {
        return InventorySearch.isRegex() ? "Regex: On" : "Regex: Off";
    }

    @Unique
    private void tarotinventorytweaks$updateSearchVisibility() {
        if (tarotinventorytweaks$searchField == null || tarotinventorytweaks$regexButton == null) {
            return;
        }
        boolean enabled = InventoryTweaksMod.config != null && InventoryTweaksMod.config.searchBoxEnabled
                && InventorySearch.isFieldOpen();
        tarotinventorytweaks$searchField.setVisible(enabled);
        tarotinventorytweaks$regexButton.visible = enabled;
        tarotinventorytweaks$regexButton.enabled = enabled;
        tarotinventorytweaks$searchField.setFocused(enabled);
    }
}
