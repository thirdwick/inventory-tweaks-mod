package com.thirdwick.inventorytweaks;

import com.thirdwick.inventorytweaks.command.InventoryTweaksCommand;
import com.thirdwick.inventorytweaks.config.InventoryTweaksConfig;
import com.thirdwick.inventorytweaks.feature.HotbarSlotNumbers;
import com.thirdwick.inventorytweaks.feature.TooltipInfoLines;
import com.thirdwick.inventorytweaks.feature.ScrollableTooltips;
import com.thirdwick.inventorytweaks.feature.PickupLogTracker;
import com.thirdwick.inventorytweaks.feature.BestToolHighlight;
import com.thirdwick.inventorytweaks.feature.DroppedItemLabels;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = InventoryTweaksMod.MOD_ID, name = InventoryTweaksMod.NAME, version = InventoryTweaksMod.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class InventoryTweaksMod {
    public static final String MOD_ID = "tarotinventorytweaks";
    public static final String NAME = "Inventory Tweaks";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public static InventoryTweaksConfig config;

    @Mod.EventHandler
    public void onInitialize(FMLInitializationEvent event) {
        config = new InventoryTweaksConfig();
        ClientCommandHandler.instance.registerCommand(new InventoryTweaksCommand());
        MinecraftForge.EVENT_BUS.register(new HotbarSlotNumbers());
        MinecraftForge.EVENT_BUS.register(new TooltipInfoLines());
        MinecraftForge.EVENT_BUS.register(new ScrollableTooltips());
        MinecraftForge.EVENT_BUS.register(new PickupLogTracker());
        MinecraftForge.EVENT_BUS.register(new BestToolHighlight());
        MinecraftForge.EVENT_BUS.register(new DroppedItemLabels());
    }
}
