package com.thevoxelbox.voxelsniper;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Looks along the positive Z axis.
 */
public class RangeBlockHelperTest
{
    private World world;
    private int solidZ;

    @Before
    public void setUp() throws Exception
    {
        world = Mockito.mock(World.class);
        solidZ = Integer.MAX_VALUE;
        Mockito.when(world.isChunkLoaded(Mockito.anyInt(), Mockito.anyInt())).thenReturn(true);
        Mockito.when(world.getBlockAt(Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt())).thenAnswer(new Answer<Block>()
        {
            @Override
            public Block answer(InvocationOnMock invocation) throws Throwable
            {
                int z = (Integer) invocation.getArguments()[2];
                Block block = Mockito.mock(Block.class);
                Mockito.when(block.getZ()).thenReturn(z);
                Mockito.when(block.getTypeId()).thenReturn(z >= solidZ ? 1 : 0);
                return block;
            }
        });
    }

    private RangeBlockHelper look(int range)
    {
        return new RangeBlockHelper(new Location(world, 0.5, 64.5, 0.5, 0, 0), range, 0.2);
    }

    @Test
    public void testTargetBlock() throws Exception
    {
        solidZ = 20;
        RangeBlockHelper helper = look(250);
        Assert.assertEquals(20, helper.getTargetBlock().getZ());
        Assert.assertEquals(19, helper.getLastBlock().getZ());
    }

    @Test
    public void testTargetBlockOutOfRange() throws Exception
    {
        solidZ = 20;
        Assert.assertNull(look(10).getTargetBlock());
    }

    @Test
    public void testRangeBlockInAir() throws Exception
    {
        Assert.assertEquals(10, look(10).getRangeBlock().getZ());
    }

    @Test
    public void testRangeBlockStopsAtSolidBlock() throws Exception
    {
        solidZ = 5;
        Assert.assertEquals(5, look(10).getRangeBlock().getZ());
    }

    @Test
    public void testLongRangeDoesNotOverflowTheStack() throws Exception
    {
        Assert.assertEquals(20000, look(20000).getRangeBlock().getZ());
    }

    @Test
    public void testUnloadedChunksAreNotUsed() throws Exception
    {
        solidZ = 40;
        Mockito.when(world.isChunkLoaded(0, 1)).thenReturn(false);
        Assert.assertNull(look(250).getTargetBlock());
        Assert.assertEquals(15, look(250).getRangeBlock().getZ());
        Mockito.verify(world, Mockito.never()).getBlockAt(Mockito.anyInt(), Mockito.anyInt(), Mockito.eq(16));
    }
}
