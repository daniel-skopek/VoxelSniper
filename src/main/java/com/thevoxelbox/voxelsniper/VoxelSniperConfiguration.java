package com.thevoxelbox.voxelsniper;

import com.google.common.base.Preconditions;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

/**
 * Configuration storage defining global configurations for VoxelSniper.
 */
public class VoxelSniperConfiguration
{
    public static final String CONFIG_IDENTIFIER_LITESNIPER_MAX_BRUSH_SIZE = "litesniper-max-brush-size";
    public static final String CONFIG_IDENTIFIER_UNDO_CACHE_SIZE = "undo-cache-size";
    public static final String CONFIG_IDENTIFIER_LITESNIPER_RESTRICTED_ITEMS = "litesniper-restricted-items";
    public static final String CONFIG_IDENTIFIER_MESSAGE_ON_LOGIN_ENABLED = "message-on-login-enabled";
    public static final String CONFIG_IDENTIFIER_MAX_BRUSH_SIZE = "max-brush-size";
    public static final String CONFIG_IDENTIFIER_MAX_RANGE = "max-range";
    public static final String CONFIG_IDENTIFIER_MAX_UNDO_BLOCKS = "max-undo-blocks";
    public static final String CONFIG_IDENTIFIER_RESPECT_WORLDGUARD = "respect-worldguard";
    public static final int DEFAULT_LITESNIPER_MAX_BRUSH_SIZE = 5;
    public static final int DEFAULT_UNDO_CACHE_SIZE = 20;
    public static final boolean DEFAULT_MESSAGE_ON_LOGIN_ENABLED = true;
    public static final int DEFAULT_MAX_BRUSH_SIZE = 100;
    public static final int DEFAULT_MAX_RANGE = 250;
    public static final int DEFAULT_MAX_UNDO_BLOCKS = 5000000;
    public static final boolean DEFAULT_RESPECT_WORLDGUARD = true;
    private FileConfiguration configuration;

    /**
     * @param configuration Configuration that is going to be used.
     */
    public VoxelSniperConfiguration(FileConfiguration configuration)
    {
        this.configuration = configuration;
    }

    /**
     * Returns the maximum amount of snipes stored in the undo cache of snipers.
     *
     * @return the maximum amount of snipes stored in the undo cache of snipers
     */
    public int getUndoCacheSize()
    {
        return configuration.getInt(CONFIG_IDENTIFIER_UNDO_CACHE_SIZE, DEFAULT_UNDO_CACHE_SIZE);
    }

    /**
     * Set the maximum amount of snipes stored in the undo cache of snipers.
     *
     * @param size size of undo cache
     */
    public void setUndoCacheSize(int size)
    {
        configuration.set(CONFIG_IDENTIFIER_UNDO_CACHE_SIZE, size);
    }

    /**
     * Returns maximum size of brushes that LiteSnipers can use.
     *
     * @return maximum size
     */
    public int getLiteSniperMaxBrushSize()
    {
        return configuration.getInt(CONFIG_IDENTIFIER_LITESNIPER_MAX_BRUSH_SIZE, DEFAULT_LITESNIPER_MAX_BRUSH_SIZE);
    }

    /**
     * Set maximum size of brushes that LiteSnipers can use.
     *
     * @param size maximum size
     */
    public void setLiteSniperMaxBrushSize(int size)
    {
        configuration.set(CONFIG_IDENTIFIER_LITESNIPER_MAX_BRUSH_SIZE, size);
    }

    /**
     * Returns maximum size of brushes for everyone, including players that ignore limitations.
     *
     * @return maximum size
     */
    public int getMaxBrushSize()
    {
        return configuration.getInt(CONFIG_IDENTIFIER_MAX_BRUSH_SIZE, DEFAULT_MAX_BRUSH_SIZE);
    }

    /**
     * Returns the maximum distance of the targeted block.
     *
     * @return maximum range
     */
    public int getMaxRange()
    {
        return configuration.getInt(CONFIG_IDENTIFIER_MAX_RANGE, DEFAULT_MAX_RANGE);
    }

    /**
     * Returns the maximum amount of blocks in all undos of one sniper. The most recent undo is always kept.
     *
     * @return maximum amount of blocks
     */
    public int getMaxUndoBlocks()
    {
        return configuration.getInt(CONFIG_IDENTIFIER_MAX_UNDO_BLOCKS, DEFAULT_MAX_UNDO_BLOCKS);
    }

    /**
     * Returns if brushes skip blocks that the player can not build on according to WorldGuard.
     *
     * @return true if WorldGuard regions are respected
     */
    public boolean isWorldGuardRespected()
    {
        return configuration.getBoolean(CONFIG_IDENTIFIER_RESPECT_WORLDGUARD, DEFAULT_RESPECT_WORLDGUARD);
    }

    /**
     * Returns List of restricted Litesniper Items.
     *
     * @return List of restricted Litesniper Items
     */
    public List<Integer> getLiteSniperRestrictedItems()
    {
        return configuration.getIntegerList(CONFIG_IDENTIFIER_LITESNIPER_RESTRICTED_ITEMS);
    }

    /**
     * Set new list of restricted Litesniper Items.
     *
     * @param restrictedItems List of restricted Litesniper Items
     */
    public void setLitesniperRestrictedItems(List<Integer> restrictedItems)
    {
        Preconditions.checkNotNull(restrictedItems, "Restricted items must be a list.");
        configuration.set(CONFIG_IDENTIFIER_LITESNIPER_RESTRICTED_ITEMS, restrictedItems);
    }

    /**
     * Returns if the login message is enabled.
     *
     * @return true if message on login is enabled, false otherwise.
     */
    public boolean isMessageOnLoginEnabled()
    {
        return configuration.getBoolean(CONFIG_IDENTIFIER_MESSAGE_ON_LOGIN_ENABLED, DEFAULT_MESSAGE_ON_LOGIN_ENABLED);
    }

    /**
     * Set the message on login to be enabled or disabled.
     *
     * @param enabled Message on Login enabled
     */
    public void setMessageOnLoginEnabled(boolean enabled)
    {
        configuration.set(CONFIG_IDENTIFIER_MESSAGE_ON_LOGIN_ENABLED, enabled);
    }
}
