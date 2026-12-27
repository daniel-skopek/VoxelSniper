package com.thevoxelbox.voxelsniper.util;

import org.junit.Assert;
import org.junit.Test;

/**
 *
 */
public class FileNamesTest
{
    @Test
    public void testValidNames() throws Exception
    {
        Assert.assertTrue(FileNames.isValid("house"));
        Assert.assertTrue(FileNames.isValid("Trees_01/big-oak"));
    }

    @Test
    public void testInvalidNames() throws Exception
    {
        for (String name : new String[]{ "", "..", "../config", "trees/../../config", "/etc/passwd", "trees//oak", "trees/", "trees\\oak", "C:oak", "oak.txt", "oak\n", "oak\0", new String(new char[65]).replace('\0', 'a') })
        {
            Assert.assertFalse(name, FileNames.isValid(name));
        }
        Assert.assertFalse(FileNames.isValid(null));
    }
}
