package com.thirdwick.inventorytweaks.feature;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemFood;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;

public class TooltipInfoLines {
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if (InventoryTweaksMod.config == null || event.itemStack == null) {
            return;
        }
        if (InventoryTweaksMod.config.foodTooltipInfoEnabled && event.itemStack.getItem() instanceof ItemFood) {
            ItemFood food = (ItemFood) event.itemStack.getItem();
            int hunger = food.getHealAmount(event.itemStack);
            float saturation = hunger * food.getSaturationModifier(event.itemStack) * 2.0F;
            event.toolTip.add(String.format(Locale.ROOT, "Hunger +%d, Saturation +%.1f", hunger, saturation));
        }
        if (InventoryTweaksMod.config.armorTooltipInfoEnabled && event.itemStack.getItem() instanceof ItemArmor) {
            ItemArmor armor = (ItemArmor) event.itemStack.getItem();
            event.toolTip.add("Armor +" + armor.damageReduceAmount);
        }
    }
}
