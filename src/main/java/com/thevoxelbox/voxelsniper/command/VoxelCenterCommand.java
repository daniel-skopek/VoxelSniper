package com.thevoxelbox.voxelsniper.command;

import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeLimits;
import com.thevoxelbox.voxelsniper.Sniper;
import com.thevoxelbox.voxelsniper.VoxelSniper;
import com.thevoxelbox.voxelsniper.api.command.VoxelCommand;
import com.thevoxelbox.voxelsniper.brush.PunishBrush;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class VoxelCenterCommand extends VoxelCommand
{
    public VoxelCenterCommand(final VoxelSniper plugin)
    {
        super("VoxelCenter", plugin);
        setIdentifier("vc");
        setPermission("voxelsniper.sniper");
    }

    @Override
    public boolean onCommand(Player player, String[] args)
    {
        Sniper sniper = plugin.getSniperManager().getSniperForPlayer(player);
        SnipeData snipeData = sniper.getSnipeData(sniper.getCurrentToolId());

        try
        {
            int center = Integer.parseInt(args[0]);
            // The punish brush uses this value for the duration or level of a punishment.
            snipeData.setcCen(sniper.getBrush(sniper.getCurrentToolId()) instanceof PunishBrush ? center : SnipeLimits.limitHeight(player, center));
            snipeData.getVoxelMessage().center();
            return true;
        }
        catch (final Exception exception)
        {
            player.sendMessage(ChatColor.RED + "Invalid input.");
            return true;
        }
    }
}
