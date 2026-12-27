package com.thevoxelbox.voxelsniper.command;

import com.thevoxelbox.voxelsniper.VoxelSniper;
import com.thevoxelbox.voxelsniper.api.command.VoxelCommand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class VoxelUndoUserCommand extends VoxelCommand
{
    public VoxelUndoUserCommand(final VoxelSniper plugin)
    {
        super("VoxelUndoUser", plugin);
        setIdentifier("uu");
        setPermission("voxelsniper.sniper");
    }

    @Override
    public boolean onCommand(Player player, String[] args)
    {
        Player target = args.length == 0 ? null : Bukkit.getPlayer(args[0]);
        if (target == null)
        {
            player.sendMessage(ChatColor.GREEN + "Player not found.");
            return true;
        }

        if (!target.equals(player) && !player.hasPermission("voxelsniper.undouser"))
        {
            player.sendMessage(ChatColor.RED + "Insufficient Permissions.");
            return true;
        }

        plugin.getSniperManager().getSniperForPlayer(target).undo();
        if (!target.equals(player))
        {
            player.sendMessage(ChatColor.GREEN + "Undid the last snipe of " + target.getName() + ".");
            plugin.getLogger().info("Player \"" + player.getName() + "\" used /uu on \"" + target.getName() + "\"");
        }
        return true;
    }
}
