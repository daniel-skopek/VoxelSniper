package com.thevoxelbox.voxelsniper;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;

/**
 *
 */
public class VoxelSniperConfigurationTest
{
    @Test
    public void testMissingKeysUseDefaults() throws Exception
    {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString("litesniper-max-brush-size: 7\nundo-cache-size: 3\n");
        VoxelSniperConfiguration configuration = new VoxelSniperConfiguration(yaml);

        Assert.assertEquals(7, configuration.getLiteSniperMaxBrushSize());
        Assert.assertEquals(3, configuration.getUndoCacheSize());
        assertDefaults(configuration);
    }

    @Test
    public void testBundledConfigurationMatchesDefaults() throws Exception
    {
        VoxelSniperConfiguration configuration = new VoxelSniperConfiguration(YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml")));

        Assert.assertEquals(VoxelSniperConfiguration.DEFAULT_LITESNIPER_MAX_BRUSH_SIZE, configuration.getLiteSniperMaxBrushSize());
        Assert.assertEquals(VoxelSniperConfiguration.DEFAULT_UNDO_CACHE_SIZE, configuration.getUndoCacheSize());
        assertDefaults(configuration);
    }

    private void assertDefaults(VoxelSniperConfiguration configuration)
    {
        Assert.assertEquals(100, configuration.getMaxBrushSize());
        Assert.assertEquals(250, configuration.getMaxRange());
        Assert.assertEquals(5000000, configuration.getMaxUndoBlocks());
        Assert.assertTrue(configuration.isWorldGuardRespected());
    }
}
