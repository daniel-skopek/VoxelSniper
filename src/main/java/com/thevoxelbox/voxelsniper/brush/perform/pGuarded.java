package com.thevoxelbox.voxelsniper.brush.perform;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeSession;
import com.thevoxelbox.voxelsniper.Undo;
import org.bukkit.block.Block;

/**
 * Passes only blocks that the player can change to another performer.
 */
class pGuarded extends vPerformer
{
    private final vPerformer performer;

    pGuarded(final vPerformer performer)
    {
        this.performer = performer;
        this.name = performer.name;
    }

    vPerformer getPerformer()
    {
        return this.performer;
    }

    @Override
    public void info(final Message vm)
    {
        this.performer.info(vm);
    }

    @Override
    public void init(final SnipeData v)
    {
        this.performer.init(v);
    }

    @Override
    public void setUndo()
    {
        this.performer.setUndo();
    }

    @Override
    public Undo getUndo()
    {
        return this.performer.getUndo();
    }

    @Override
    public boolean isUsingReplaceMaterial()
    {
        return this.performer.isUsingReplaceMaterial();
    }

    @Override
    public void perform(final Block b)
    {
        if (SnipeSession.canChange(b))
        {
            this.performer.perform(b);
        }
    }
}
