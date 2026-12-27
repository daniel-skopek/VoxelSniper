package com.thevoxelbox.voxelsniper;

import com.thevoxelbox.voxelsniper.util.WorldGuardHook;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One running snipe (or a brush command that changes blocks). Decides which blocks the player can change and keeps track of the undos, so
 * that nothing is lost when a brush fails. Snipes only run on the main thread, one at a time.
 */
public final class SnipeSession
{
    private static final int WORLD_HEIGHT = 256;
    private static SnipeSession current;

    private final SnipeSession previous;
    private final Sniper sniper;
    private final Player player;
    private final WorldGuardHook worldGuard;
    private final Set<Integer> restrictedItems = new HashSet<Integer>();
    private final boolean undoEnabled;
    private final List<Undo> pendingUndos = new ArrayList<Undo>();
    private final List<Undo> usedUndos = new ArrayList<Undo>();
    private boolean protectedSkipped;
    private boolean restrictedSkipped;
    // Result for the last checked block, brushes ask for the same block several times in a row.
    private World lastWorld;
    private int lastX;
    private int lastY;
    private int lastZ;
    private boolean lastResult;

    private SnipeSession(final Sniper sniper, final Player player, final VoxelSniperConfiguration configuration)
    {
        this.previous = current;
        this.sniper = sniper;
        this.player = player;
        this.worldGuard = configuration.isWorldGuardRespected() ? WorldGuardHook.find() : null;
        this.undoEnabled = configuration.getUndoCacheSize() > 0;
        if (!player.hasPermission(SnipeLimits.IGNORE_LIMITATIONS_PERMISSION))
        {
            this.restrictedItems.addAll(configuration.getLiteSniperRestrictedItems());
        }
    }

    /**
     * Starts a session. The caller has to call {@link #end()} in a finally block.
     */
    static SnipeSession begin(final Sniper sniper, final Player player, final VoxelSniperConfiguration configuration)
    {
        current = new SnipeSession(sniper, player, configuration);
        return current;
    }

    /**
     * Ends the session, stores undos that the brush did not store itself.
     */
    void end()
    {
        current = this.previous;
        for (final Undo undo : this.usedUndos)
        {
            undo.returnInventories();
        }
        for (final Undo undo : new ArrayList<Undo>(this.pendingUndos))
        {
            this.sniper.storeUndo(undo);
        }
        if (this.protectedSkipped)
        {
            this.player.sendMessage(ChatColor.RED + "Some blocks were not changed because they are protected.");
        }
        if (this.restrictedSkipped)
        {
            this.player.sendMessage(ChatColor.RED + "Some blocks were not placed because you are not allowed to use them.");
        }
    }

    /**
     * @return true if the block is inside of the world and the sniping player can change it
     */
    public static boolean canChange(final Block block)
    {
        final int y = block.getY();
        return y >= 0 && y < WORLD_HEIGHT && (current == null || current.isAllowed(block));
    }

    /**
     * @return true if the sniping player can place the material
     */
    public static boolean canPlace(final int typeId)
    {
        if (current == null || !current.restrictedItems.contains(typeId))
        {
            return true;
        }
        current.restrictedSkipped = true;
        return false;
    }

    /**
     * @return true if contents of recorded containers are kept in the undo instead of being dropped
     */
    static boolean isKeepingInventories()
    {
        return current != null && current.undoEnabled;
    }

    /**
     * Remembers an undo that got its first block.
     */
    static void undoUsed(final Undo undo)
    {
        if (current != null)
        {
            current.pendingUndos.add(undo);
            current.usedUndos.add(undo);
        }
    }

    /**
     * Forgets an undo that has been stored.
     */
    static void undoStored(final Undo undo)
    {
        if (current != null)
        {
            current.pendingUndos.remove(undo);
        }
    }

    private boolean isAllowed(final Block block)
    {
        if (this.worldGuard == null)
        {
            return true;
        }

        final World world = block.getWorld();
        final int x = block.getX();
        final int y = block.getY();
        final int z = block.getZ();
        if (world != this.lastWorld || x != this.lastX || y != this.lastY || z != this.lastZ)
        {
            this.lastWorld = world;
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
            this.lastResult = this.worldGuard.canBuild(this.player, block.getLocation());
            this.protectedSkipped |= !this.lastResult;
        }
        return this.lastResult;
    }
}
