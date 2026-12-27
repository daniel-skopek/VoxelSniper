package com.thevoxelbox.voxelsniper;

import com.thevoxelbox.voxelsniper.api.command.VoxelCommand;
import com.thevoxelbox.voxelsniper.brush.IBrush;
import com.thevoxelbox.voxelsniper.command.*;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.WorldUnloadEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

/**
 * @author Voxel
 */
public class VoxelSniperListener implements Listener
{

    private static final String SNIPER_PERMISSION = "voxelsniper.sniper";
    private final VoxelSniper plugin;
    private Map<String, VoxelCommand> commands = new HashMap<String, VoxelCommand>();

    /**
     * @param plugin
     */
    public VoxelSniperListener(final VoxelSniper plugin)
    {
        this.plugin = plugin;
        addCommand(new VoxelBrushCommand(plugin));
        addCommand(new VoxelBrushToolCommand(plugin));
        addCommand(new VoxelCenterCommand(plugin));
        addCommand(new VoxelChunkCommand(plugin));
        addCommand(new VoxelDefaultCommand(plugin));
        addCommand(new VoxelGoToCommand(plugin));
        addCommand(new VoxelHeightCommand(plugin));
        addCommand(new VoxelInkCommand(plugin));
        addCommand(new VoxelInkReplaceCommand(plugin));
        addCommand(new VoxelListCommand(plugin));
        addCommand(new VoxelPaintCommand(plugin));
        addCommand(new VoxelPerformerCommand(plugin));
        addCommand(new VoxelReplaceCommand(plugin));
        addCommand(new VoxelSniperCommand(plugin));
        addCommand(new VoxelUndoCommand(plugin));
        addCommand(new VoxelUndoUserCommand(plugin));
        addCommand(new VoxelVoxelCommand(plugin));
    }

    private void addCommand(final VoxelCommand command)
    {
        this.commands.put(command.getIdentifier().toLowerCase(), command);
    }

    /**
     * @param player
     * @param split
     * @param command
     * @return boolean Success.
     */
    public boolean onCommand(final Player player, final String[] split, final String command)
    {
        VoxelCommand found = this.commands.get(command.toLowerCase());
        if (found == null)
        {
            return false;
        }

        if (!hasPermission(found, player))
        {
            player.sendMessage(ChatColor.RED + "Insufficient Permissions.");
            return true;
        }

        return found.onCommand(player, split);
    }

    private boolean hasPermission(final VoxelCommand command, final Player player)
    {
        if (command == null || player == null)
        {
            // Just a usual check for nulls
            return false;
        }
        else if (command.getPermission() == null || command.getPermission().isEmpty())
        {
            // This is for commands that do not require a permission node to be executed
            return true;
        }
        else
        {
            // Should utilize Vault for permission checks if available
            return player.hasPermission(command.getPermission());
        }
    }

    /**
     * @param event
     */
    @EventHandler(ignoreCancelled = false)
    public final void onPlayerInteract(final PlayerInteractEvent event)
    {
        Player player = event.getPlayer();

        if (!player.hasPermission(SNIPER_PERMISSION))
        {
            return;
        }

        // Air clicks always have the block denied. A denied block click means that another plugin protects the block.
        if (event.getClickedBlock() != null && event.useInteractedBlock() == Event.Result.DENY)
        {
            return;
        }

        try
        {
            Sniper sniper = plugin.getSniperManager().getSniperForPlayer(player);
            if (sniper.isEnabled() && sniper.snipe(event.getAction(), event.getMaterial(), event.getClickedBlock(), event.getBlockFace()))
            {
                event.setCancelled(true);
            }
        }
        catch (final Exception exception)
        {
            event.setCancelled(true);
            plugin.getLogger().log(Level.SEVERE, "Snipe of " + player.getName() + " failed, brush: " + getBrushName(player, event.getMaterial()), exception);
            player.sendMessage(ChatColor.RED + "The brush failed, see the server log. Blocks changed so far can be reverted with /u.");
        }
    }

    private String getBrushName(final Player player, final Material itemInHand)
    {
        final Sniper sniper = plugin.getSniperManager().getSniperForPlayer(player);
        final IBrush brush = sniper.getBrush(sniper.getToolId(itemInHand));
        return brush == null ? "none" : brush.getName();
    }

    /**
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public final void onPlayerQuit(final PlayerQuitEvent event)
    {
        plugin.getSniperManager().removeSniper(event.getPlayer());
    }

    /**
     * @param event
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public final void onWorldUnload(final WorldUnloadEvent event)
    {
        plugin.getSniperManager().forgetWorld(event.getWorld());
    }

    /**
     * @param event
     */
    @EventHandler
    public final void onPlayerJoin(final PlayerJoinEvent event)
    {
        Player player = event.getPlayer();

        if (player.hasPermission(SNIPER_PERMISSION) && plugin.getVoxelSniperConfiguration().isMessageOnLoginEnabled())
        {
            plugin.getSniperManager().getSniperForPlayer(player).displayInfo();
        }
    }
}
