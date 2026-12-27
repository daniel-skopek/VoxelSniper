package com.thevoxelbox.voxelsniper.util;

import org.junit.Assert;
import org.junit.Test;

/**
 *
 */
public class VoxelListTest
{
    @Test
    public void testSameValueIsAddedOnce() throws Exception
    {
        VoxelList list = new VoxelList();
        list.add(new int[]{ 35, 4 });
        list.add(new int[]{ 35, 4 });
        list.add(new int[]{ 35, 5 });
        Assert.assertEquals(2, list.getList().size());
    }

    @Test
    public void testRemoveByValue() throws Exception
    {
        VoxelList list = new VoxelList();
        list.add(new int[]{ 35, 4 });
        list.add(new int[]{ 35, 5 });
        Assert.assertTrue(list.removeValue(new int[]{ 35, 4 }));
        Assert.assertFalse(list.contains(new int[]{ 35, 4 }));
        Assert.assertTrue(list.contains(new int[]{ 35, 5 }));
        Assert.assertFalse(list.removeValue(new int[]{ 1, 0 }));
    }
}
