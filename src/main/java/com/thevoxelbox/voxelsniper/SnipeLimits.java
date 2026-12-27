package com.thevoxelbox.voxelsniper;

import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

/**
 * Limits that protect the server from oversized snipes.
 */
public final class SnipeLimits
{
    public static final String IGNORE_LIMITATIONS_PERMISSION = "voxelsniper.ignorelimitations";
    /**
     * Largest voxel height and cylinder center, the height of a world.
     */
    public static final int MAX_VOXEL_HEIGHT = 256;

    private SnipeLimits()
    {
    }

    /**
     * @return value moved into the range from min to max
     */
    public static int clamp(final int value, final int min, final int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Volume of the cuboid between two corners, both of them included.
     *
     * @return number of blocks, Long.MAX_VALUE if it does not fit
     */
    public static long volume(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2)
    {
        final long width = Math.abs((long) x1 - x2) + 1;
        final long height = Math.abs((long) y1 - y2) + 1;
        final long depth = Math.abs((long) z1 - z2) + 1;
        final long base = width * height;
        if (base < 0 || base / width != height || depth > Long.MAX_VALUE / base)
        {
            return Long.MAX_VALUE;
        }
        return base * depth;
    }

    /**
     * @return volume of the cuboid between two blocks, both of them included
     */
    public static long volume(final Block block1, final Block block2)
    {
        return volume(block1.getX(), block1.getY(), block1.getZ(), block2.getX(), block2.getY(), block2.getZ());
    }

    /**
     * @return largest brush size and per brush radius the player can use
     */
    public static int getMaxSize(final Player player)
    {
        final VoxelSniperConfiguration configuration = VoxelSniper.getInstance().getVoxelSniperConfiguration();
        final int maxSize = Math.max(0, configuration.getMaxBrushSize());
        return player.hasPermission(IGNORE_LIMITATIONS_PERMISSION) ? maxSize : clamp(configuration.getLiteSniperMaxBrushSize(), 0, maxSize);
    }

    /**
     * @return largest voxel height and cylinder center the player can use
     */
    public static int getMaxHeight(final Player player)
    {
        return player.hasPermission(IGNORE_LIMITATIONS_PERMISSION) ? MAX_VOXEL_HEIGHT : Math.min(MAX_VOXEL_HEIGHT, getMaxSize(player));
    }

    /**
     * Limits a radius, depth or similar value of a brush and tells the player if it was too big.
     *
     * @return value in the range from 0 to the largest size
     */
    public static int limitSize(final Player player, final int value)
    {
        final int maxSize = getMaxSize(player);
        if (value > maxSize)
        {
            player.sendMessage(ChatColor.RED + "Size is restricted to " + maxSize + " for you.");
        }
        return clamp(value, 0, maxSize);
    }

    /**
     * Limits a voxel height or cylinder center and tells the player if it was out of range.
     *
     * @return value in the range from -limit to limit
     */
    public static int limitHeight(final Player player, final int value)
    {
        final int maxHeight = getMaxHeight(player);
        final int limited = clamp(value, -maxHeight, maxHeight);
        if (limited != value)
        {
            player.sendMessage(ChatColor.RED + "Voxel height and center are restricted to " + maxHeight + " for you.");
        }
        return limited;
    }

    /**
     * @return true if the player is not allowed to place the material
     */
    public static boolean isRestricted(final Player player, final int typeId)
    {
        return !player.hasPermission(IGNORE_LIMITATIONS_PERMISSION) && VoxelSniper.getInstance().getVoxelSniperConfiguration().getLiteSniperRestrictedItems().contains(typeId);
    }
}
