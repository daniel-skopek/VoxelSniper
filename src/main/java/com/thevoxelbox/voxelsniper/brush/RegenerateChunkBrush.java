package com.thevoxelbox.voxelsniper.brush;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeSession;
import com.thevoxelbox.voxelsniper.Undo;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;

/**
 * Regenerates the target chunk.
 *
 * @author Mick
 */
public class RegenerateChunkBrush extends Brush
{
    /**
     *
     */
    public RegenerateChunkBrush()
    {
        this.setName("Chunk Generator 40k");
    }

    private boolean canChangeChunk(final Chunk chunk)
    {
        for (int x = 0; x < CHUNK_SIZE; x++)
        {
            for (int z = 0; z < CHUNK_SIZE; z++)
            {
                for (int y = 0; y < this.getWorld().getMaxHeight(); y++)
                {
                    if (!SnipeSession.canChange(chunk.getBlock(x, y, z)))
                    {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void generateChunk(final SnipeData v)
    {
        final Chunk chunk = this.getTargetBlock().getChunk();
        // Checked before anything is recorded, a refused snipe must not leave an undo behind.
        if (!this.canChangeChunk(chunk))
        {
            v.sendMessage(ChatColor.RED + "The chunk was not generated because a part of it is protected.");
            return;
        }

        final Undo undo = new Undo();
        for (int z = CHUNK_SIZE - 1; z >= 0; z--)
        {
            for (int x = CHUNK_SIZE - 1; x >= 0; x--)
            {
                for (int y = this.getWorld().getMaxHeight() - 1; y >= 0; y--)
                {
                    undo.put(chunk.getBlock(x, y, z));
                }
            }
        }
        v.owner().storeUndo(undo);

        v.sendMessage("Generate that chunk! " + chunk.getX() + " " + chunk.getZ());
        this.getWorld().regenerateChunk(chunk.getX(), chunk.getZ());
        this.getWorld().refreshChunk(chunk.getX(), chunk.getZ());
    }

    @Override
    protected final void arrow(final SnipeData v)
    {
        this.generateChunk(v);
    }

    @Override
    protected final void powder(final SnipeData v)
    {
        this.generateChunk(v);
    }

    @Override
    public final void info(final Message vm)
    {
        vm.brushName(this.getName());
        vm.brushMessage("Tread lightly.");
        vm.brushMessage("This brush will melt your spleen and sell your kidneys.");
    }

    @Override
    public String getPermissionNode()
    {
        return "voxelsniper.brush.regeneratechunk";
    }
}
