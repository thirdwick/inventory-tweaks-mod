package com.thirdwick.inventorytweaks.command;

import com.thirdwick.inventorytweaks.InventoryTweaksMod;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;

public class InventoryTweaksCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "invtweaks";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/invtweaks";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 0) {
            throw new CommandException(getCommandUsage(sender));
        }
        InventoryTweaksMod.config.openGui();
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }
}
