package com.thevoxelbox.voxelsniper.brush;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeLimits;
import com.thevoxelbox.voxelsniper.Undo;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;

/**
 * http://www.voxelwiki.com/minecraft/Voxelsniper#The_Canyon_Selection_Brush
 *
 * @author Voxel
 */
public class CanyonSelectionBrush extends CanyonBrush
{
    private static final int MAX_CHUNKS = 64;
    private boolean first = true;
    private String worldName;
    private int fx;
    private int fz;

    /**
     *
     */
    public CanyonSelectionBrush()
    {
        this.setName("Canyon Selection");
    }

    private void execute(final SnipeData v)
    {
        final Chunk chunk = getTargetBlock().getChunk();

        if (this.first)
        {
            this.worldName = chunk.getWorld().getName();
            this.fx = chunk.getX();
            this.fz = chunk.getZ();

            v.sendMessage(ChatColor.YELLOW + "First point selected!");
            this.first = !this.first;
        }
        else if (!chunk.getWorld().getName().equals(this.worldName))
        {
            v.sendMessage(ChatColor.RED + "You selected points in different worlds!");
            this.first = true;
        }
        else
        {
            v.sendMessage(ChatColor.YELLOW + "Second point selected!");
            selection(Math.min(fx, chunk.getX()), Math.min(fz, chunk.getZ()), Math.max(fx, chunk.getX()), Math.max(fz, chunk.getZ()), v);

            this.first = !this.first;
        }
    }

    private void selection(final int lowX, final int lowZ, final int highX, final int highZ, final SnipeData v)
    {
        if (SnipeLimits.volume(lowX, 0, lowZ, highX, 0, highZ) > MAX_CHUNKS)
        {
            v.sendMessage(ChatColor.RED + "Selection is too big, the limit is " + MAX_CHUNKS + " chunks.");
            return;
        }

        final Undo undo = new Undo();

        for (int x = lowX; x <= highX; x++)
        {
            for (int z = lowZ; z <= highZ; z++)
            {
                canyon(getWorld().getChunkAt(x, z), undo);
            }
        }

        v.owner().storeUndo(undo);
    }

    @Override
    protected final void arrow(final SnipeData v)
    {
        execute(v);
    }

    @Override
    protected final void powder(final SnipeData v)
    {
        execute(v);
    }

    @Override
    public final void info(final Message vm)
    {
        vm.brushName(this.getName());
        vm.custom(ChatColor.GREEN + "Shift Level set to " + this.getYLevel());
    }

    @Override
    public String getPermissionNode()
    {
        return "voxelsniper.brush.canyonselection";
    }
}
