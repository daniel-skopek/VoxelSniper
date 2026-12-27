package com.thevoxelbox.voxelsniper.brush;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeLimits;
import com.thevoxelbox.voxelsniper.Undo;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;

/**
 * @author Voxel
 */
public class SetRedstoneRotateBrush extends Brush
{
    private static final int SELECTION_SIZE_MAX = 5000000;
    private Block block = null;
    private Undo undo;

    /**
     *
     */
    public SetRedstoneRotateBrush()
    {
        this.setName("Set Redstone Rotate");
    }

    private boolean set(final Block bl, final SnipeData v)
    {
        if (this.block == null)
        {
            this.block = bl;
            return true;
        }
        else
        {
            this.undo = new Undo();
            if (!this.block.getWorld().equals(bl.getWorld()) || SnipeLimits.volume(this.block, bl) > SELECTION_SIZE_MAX)
            {
                v.sendMessage(ChatColor.RED + "Both points have to be in the same world and the selection must not be bigger than " + SELECTION_SIZE_MAX + " blocks.");
                this.block = null;
                return false;
            }
            final int lowX = (this.block.getX() <= bl.getX()) ? this.block.getX() : bl.getX();
            final int lowY = (this.block.getY() <= bl.getY()) ? this.block.getY() : bl.getY();
            final int lowZ = (this.block.getZ() <= bl.getZ()) ? this.block.getZ() : bl.getZ();
            final int highX = (this.block.getX() >= bl.getX()) ? this.block.getX() : bl.getX();
            final int highY = (this.block.getY() >= bl.getY()) ? this.block.getY() : bl.getY();
            final int highZ = (this.block.getZ() >= bl.getZ()) ? this.block.getZ() : bl.getZ();

            for (int y = lowY; y <= highY; y++)
            {
                for (int x = lowX; x <= highX; x++)
                {
                    for (int z = lowZ; z <= highZ; z++)
                    {
                        this.perform(this.clampY(x, y, z));
                    }
                }
            }
            this.block = null;
            return false;
        }
    }

    @SuppressWarnings("deprecation")
	private void perform(final Block bl)
    {
        if (bl.getType() == Material.DIODE_BLOCK_ON || bl.getType() == Material.DIODE_BLOCK_OFF)
        {
            this.undo.put(bl);
            // the lower two bits are the direction, the others the delay
            changeData(bl, (byte) ((bl.getData() & 12) | ((bl.getData() + 1) & 3)));
        }
    }

    @Override
    protected final void arrow(final SnipeData v)
    {
        if (this.set(this.getTargetBlock(), v))
        {
            v.owner().getPlayer().sendMessage(ChatColor.GRAY + "Point one");
        }
        else
        {
            v.owner().storeUndo(this.undo);
        }
    }

    @Override
    protected final void powder(final SnipeData v)
    {
        if (this.set(this.getLastBlock(), v))
        {
            v.owner().getPlayer().sendMessage(ChatColor.GRAY + "Point one");
        }
        else
        {
            v.owner().storeUndo(this.undo);
        }
    }

    @Override
    public final void info(final Message vm)
    {
        this.block = null;
        vm.brushName(this.getName());
    }

    @Override
    public final void parameters(final String[] par, final SnipeData v)
    {
        super.parameters(par, v);
    }

    @Override
    public String getPermissionNode()
    {
        return "voxelsniper.brush.setredstonerotate";
    }
}
