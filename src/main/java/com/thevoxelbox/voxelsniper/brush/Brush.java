package com.thevoxelbox.voxelsniper.brush;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.RangeBlockHelper;
import com.thevoxelbox.voxelsniper.SnipeAction;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeLimits;
import com.thevoxelbox.voxelsniper.SnipeSession;
import com.thevoxelbox.voxelsniper.Undo;
import com.thevoxelbox.voxelsniper.brush.perform.PerformBrush;
import com.thevoxelbox.voxelsniper.util.BlockWrapper;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

/**
 * Abstract implementation of the {@link IBrush} interface.
 */
public abstract class Brush implements IBrush
{
    protected static final int CHUNK_SIZE = 16;
    /**
     * Targeted Block.
     */
    private Block targetBlock;
    /**
     * Last Block before targeted Block.
     */
    private Block lastBlock;
    /**
     * Brush name.
     */
    private String name = "Undefined";

    /**
     * Returns the block at the position. Positions above and below the world are not moved to the closest valid block, they behave like air
     * that can not be changed.
     *
     * @param x
     * @param y
     * @param z
     * @return {@link Block}
     */
    public final Block clampY(final int x, final int y, final int z)
    {
        return this.getWorld().getBlockAt(x, y, z);
    }

    /**
     * @param world World to look for
     * @return true if the brush was last used in the world
     */
    public final boolean isIn(final World world)
    {
        return (this.targetBlock != null && world.equals(this.targetBlock.getWorld())) || (this.lastBlock != null && world.equals(this.lastBlock.getWorld()));
    }

    /**
     * Changes a block if the player is allowed to do it. Brushes have to use this instead of changing blocks directly.
     *
     * @return true if the block was changed
     */
    @SuppressWarnings("deprecation")
    protected static boolean changeBlock(final Block block, final int id, final boolean applyPhysics)
    {
        return SnipeSession.canChange(block) && block.setTypeId(id, applyPhysics);
    }

    /**
     * Changes a block with its data if the player is allowed to do it.
     *
     * @return true if the block was changed
     */
    @SuppressWarnings("deprecation")
    protected static boolean changeBlock(final Block block, final int id, final byte data, final boolean applyPhysics)
    {
        return SnipeSession.canChange(block) && block.setTypeIdAndData(id, data, applyPhysics);
    }

    /**
     * Changes data of a block if the player is allowed to do it.
     */
    @SuppressWarnings("deprecation")
    protected static void changeData(final Block block, final byte data)
    {
        if (SnipeSession.canChange(block))
        {
            block.setData(data);
        }
    }

    /**
     * Places a copied block and records the original one, unless the material is restricted for the player.
     */
    protected static void pasteBlock(final Undo undo, final Block block, final int id, final byte data, final boolean applyPhysics)
    {
        if (SnipeSession.canPlace(id))
        {
            undo.put(block);
            changeBlock(block, id, data, applyPhysics);
        }
    }

    /**
     * Limits a radius, depth or similar parameter of a brush, tells the player if it was too big.
     *
     * @return value in the range from 0 to the largest size the player can use
     */
    protected static int limitSize(final SnipeData v, final int value)
    {
        return SnipeLimits.limitSize(v.owner().getPlayer(), value);
    }

    private boolean preparePerform(final SnipeData v, final Block clickedBlock, final BlockFace clickedFace)
    {
        if (this.getTarget(v, clickedBlock, clickedFace))
        {
            if (this instanceof PerformBrush)
            {
                ((PerformBrush) this).initP(v);
            }
            return true;
        }

        return false;
    }

    @Override
    public boolean perform(SnipeAction action, SnipeData data, Block targetBlock, Block lastBlock)
    {
        this.setTargetBlock(targetBlock);
        this.setLastBlock(lastBlock);
        switch (action)
        {
            case ARROW:
                this.arrow(data);
                return true;
            case GUNPOWDER:
                this.powder(data);
                return true;
            default:
                return false;
        }
    }

    /**
     * The arrow action. Executed when a player RightClicks with an Arrow
     *
     * @param v Sniper caller
     */
    protected void arrow(final SnipeData v)
    {
    }

    /**
     * The powder action. Executed when a player RightClicks with Gunpowder
     *
     * @param v Sniper caller
     */
    protected void powder(final SnipeData v)
    {
    }

    @Override
    public abstract void info(Message vm);

    @Override
    public void parameters(final String[] par, final SnipeData v)
    {
        v.sendMessage(ChatColor.RED + "This brush does not accept additional parameters.");
    }

    /**
     * Overridable getTarget method.
     *
     * @param v
     * @param clickedBlock
     * @param clickedFace
     * @return boolean
     */
    protected final boolean getTarget(final SnipeData v, final Block clickedBlock, final BlockFace clickedFace)
    {
        if (clickedBlock != null)
        {
            this.setTargetBlock(clickedBlock);
            this.setLastBlock(clickedBlock.getRelative(clickedFace));
            if (this.getLastBlock() == null)
            {
                v.sendMessage(ChatColor.RED + "Snipe target block must be visible.");
                return false;
            }
            if (v.owner().getSnipeData(v.owner().getCurrentToolId()).isLightningEnabled())
            {
                this.getWorld().strikeLightning(this.getTargetBlock().getLocation());
            }
            return true;
        }
        else
        {
            RangeBlockHelper rangeBlockHelper;
            if (v.owner().getSnipeData(v.owner().getCurrentToolId()).isRanged())
            {
                rangeBlockHelper = new RangeBlockHelper(v.owner().getPlayer(), v.owner().getPlayer().getWorld(), (double) v.owner().getSnipeData(v.owner().getCurrentToolId()).getRange());
                this.setTargetBlock(rangeBlockHelper.getRangeBlock());
            }
            else
            {
                rangeBlockHelper = new RangeBlockHelper(v.owner().getPlayer(), v.owner().getPlayer().getWorld());
                this.setTargetBlock(rangeBlockHelper.getTargetBlock());
            }
            if (this.getTargetBlock() != null)
            {
                this.setLastBlock(rangeBlockHelper.getLastBlock());
                if (this.getLastBlock() == null)
                {
                    v.sendMessage(ChatColor.RED + "Snipe target block must be visible.");
                    return false;
                }
                if (v.owner().getSnipeData(v.owner().getCurrentToolId()).isLightningEnabled())
                {
                    this.getWorld().strikeLightning(this.getTargetBlock().getLocation());
                }
                return true;
            }
            else
            {
                v.sendMessage(ChatColor.RED + "Snipe target block must be visible.");
                return false;
            }
        }
    }

    @Override
    public final String getName()
    {
        return this.name;
    }

    @Override
    public final void setName(final String name)
    {
        this.name = name;
    }

    @Override
    public String getBrushCategory()
    {
        return "General";
    }

    /**
     * @return the targetBlock
     */
    protected final Block getTargetBlock()
    {
        return this.targetBlock;
    }

    /**
     * @param targetBlock the targetBlock to set
     */
    protected final void setTargetBlock(final Block targetBlock)
    {
        this.targetBlock = targetBlock;
    }

    /**
     * @return the world
     */
    protected final World getWorld()
    {
        return targetBlock.getWorld();
    }

    /**
     * Looks up Type ID of Block at given coordinates in the world of the targeted Block.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @return Type ID of Block at given coordinates in the world of the targeted Block.
     */
    @SuppressWarnings("deprecation")
	protected int getBlockIdAt(int x, int y, int z)
    {
        return getWorld().getBlockTypeIdAt(x, y, z);
    }

    /**
     * Looks up Block Data Value of Block at given coordinates in the world of the targeted Block.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @return Block Data Value of Block at given coordinates in the world of the targeted Block.
     */
    @SuppressWarnings("deprecation")
	protected byte getBlockDataAt(int x, int y, int z)
    {
        return this.getWorld().getBlockAt(x, y, z).getData();
    }

    /**
     * @return Block before target Block.
     */
    protected final Block getLastBlock()
    {
        return this.lastBlock;
    }

    /**
     * @param lastBlock Last Block before target Block.
     */
    protected final void setLastBlock(Block lastBlock)
    {
        this.lastBlock = lastBlock;
    }

    /**
     * Set block data with supplied data over BlockWrapper.
     *
     * @param blockWrapper Block data wrapper
     */
    @Deprecated
    protected final void setBlock(BlockWrapper blockWrapper)
    {
        changeBlock(this.getWorld().getBlockAt(blockWrapper.getX(), blockWrapper.getY(), blockWrapper.getZ()), blockWrapper.getId(), true);
    }

    /**
     * Sets the Id of the block at the passed coordinate.
     *
     * @param z  Z coordinate
     * @param x  X coordinate
     * @param y  Y coordinate
     * @param id The id the block will be set to
     */
    @SuppressWarnings("deprecation")
	protected final void setBlockIdAt(int z, int x, int y, int id)
    {
        changeBlock(this.getWorld().getBlockAt(x, y, z), id, true);
    }

    /**
     * Sets the id and data value of the block at the passed coordinate.
     *
     * @param x    X coordinate
     * @param y    Y coordinate
     * @param z    Z coordinate
     * @param id   The id the block will be set to
     * @param data The data value the block will be set to
     */
    @SuppressWarnings("deprecation")
	protected final void setBlockIdAndDataAt(int x, int y, int z, int id, byte data)
    {
        changeBlock(this.getWorld().getBlockAt(x, y, z), id, data, true);
    }
}
