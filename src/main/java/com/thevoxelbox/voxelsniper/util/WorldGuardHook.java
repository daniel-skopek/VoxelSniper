package com.thevoxelbox.voxelsniper.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.logging.Level;

/**
 * Optional access to WorldGuard 5 and 6, without a dependency on it.
 */
public final class WorldGuardHook
{
    private static WorldGuardHook instance;

    private final Plugin plugin;
    private final Method canBuild;
    private boolean failureLogged;

    private WorldGuardHook(final Plugin plugin)
    {
        this.plugin = plugin;
        Method method = null;
        try
        {
            method = plugin.getClass().getMethod("canBuild", Player.class, Location.class);
        }
        catch (final NoSuchMethodException exception)
        {
            Bukkit.getLogger().warning("[VoxelSniper] This version of WorldGuard is not supported, brushes will ignore its regions.");
        }
        this.canBuild = method;
    }

    /**
     * @return hook of the running WorldGuard, null if there is no supported one
     */
    public static WorldGuardHook find()
    {
        final Plugin plugin = Bukkit.getPluginManager().getPlugin("WorldGuard");
        if (plugin == null || !plugin.isEnabled())
        {
            instance = null;
            return null;
        }
        if (instance == null || instance.plugin != plugin)
        {
            instance = new WorldGuardHook(plugin);
        }
        return instance.canBuild == null ? null : instance;
    }

    /**
     * @return true if the player can build at the location, false also when WorldGuard fails
     */
    public boolean canBuild(final Player player, final Location location)
    {
        try
        {
            return (Boolean) this.canBuild.invoke(this.plugin, player, location);
        }
        catch (final Exception exception)
        {
            if (!this.failureLogged)
            {
                this.failureLogged = true;
                Bukkit.getLogger().log(Level.WARNING, "[VoxelSniper] WorldGuard check failed, blocks are treated as protected.", exception);
            }
            return false;
        }
    }
}
