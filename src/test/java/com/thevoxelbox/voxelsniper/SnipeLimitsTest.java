package com.thevoxelbox.voxelsniper;

import org.junit.Assert;
import org.junit.Test;

/**
 *
 */
public class SnipeLimitsTest
{
    @Test
    public void testClamp() throws Exception
    {
        Assert.assertEquals(0, SnipeLimits.clamp(-3, 0, 100));
        Assert.assertEquals(30, SnipeLimits.clamp(30, 0, 100));
        Assert.assertEquals(100, SnipeLimits.clamp(Integer.MAX_VALUE, 0, 100));
    }

    @Test
    public void testVolumeCountsBothCorners() throws Exception
    {
        Assert.assertEquals(1, SnipeLimits.volume(5, 5, 5, 5, 5, 5));
        // a flat selection has a volume too
        Assert.assertEquals(121, SnipeLimits.volume(0, 64, 0, 10, 64, -10));
        Assert.assertEquals(24, SnipeLimits.volume(3, 2, 1, 0, 0, 0));
    }

    @Test
    public void testVolumeDoesNotOverflow() throws Exception
    {
        Assert.assertEquals(65537L * 256 * 65537, SnipeLimits.volume(0, 0, 0, 65536, 255, 65536));
        Assert.assertEquals(60000001L * 256 * 60000001L, SnipeLimits.volume(-30000000, 0, -30000000, 30000000, 255, 30000000));
        Assert.assertEquals(Long.MAX_VALUE, SnipeLimits.volume(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
    }
}
