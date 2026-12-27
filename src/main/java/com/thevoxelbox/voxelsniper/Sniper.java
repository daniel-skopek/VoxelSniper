package com.thevoxelbox.voxelsniper;

import com.google.common.base.Preconditions;
import com.google.common.collect.BiMap;
import com.google.common.collect.ClassToInstanceMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.Maps;
import com.google.common.collect.MutableClassToInstanceMap;
import com.thevoxelbox.voxelsniper.brush.Brush;
import com.thevoxelbox.voxelsniper.brush.IBrush;
import com.thevoxelbox.voxelsniper.brush.PunishBrush;
import com.thevoxelbox.voxelsniper.brush.SnipeBrush;
import com.thevoxelbox.voxelsniper.brush.perform.PerformBrush;
import com.thevoxelbox.voxelsniper.brush.perform.Performer;
import com.thevoxelbox.voxelsniper.event.SniperMaterialChangedEvent;
import com.thevoxelbox.voxelsniper.event.SniperReplaceMaterialChangedEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.material.MaterialData;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.UUID;

/**
 *
 */
public class Sniper
{
    private VoxelSniper plugin;
    private final UUID player;
    private boolean enabled = true;
    private LinkedList<Undo> undoList = new LinkedList<Undo>();
    private Map<String, SniperTool> tools = Maps.newHashMap();

    public Sniper(VoxelSniper plugin, Player player)
    {
        this.plugin = plugin;
        this.player = player.getUniqueId();
        SniperTool sniperTool = new SniperTool(this);
        sniperTool.assignAction(SnipeAction.ARROW, Material.ARROW);
        sniperTool.assignAction(SnipeAction.GUNPOWDER, Material.SULPHUR);
        tools.put(null, sniperTool);
    }

    public String getCurrentToolId()
    {
        return getToolId((getPlayer().getItemInHand() != null) ? getPlayer().getItemInHand().getType() : null);
    }

    public String getToolId(Material itemInHand)
    {
        if (itemInHand == null)
        {
            return null;
        }

        for (Map.Entry<String, SniperTool> entry : tools.entrySet())
        {
            if (entry.getValue().hasToolAssigned(itemInHand))
            {
                return entry.getKey();
            }
        }
        return null;
    }

    public Player getPlayer()
    {
        return Bukkit.getPlayer(player);
    }

    /**
     * Sniper execution call.
     *
     * @param action       Action player performed
     * @param itemInHand   Item in hand of player
     * @param clickedBlock Block that the player targeted/interacted with
     * @param clickedFace  Face of that targeted Block
     * @return true if command visibly processed, false otherwise.
     */
    public boolean snipe(Action action, Material itemInHand, Block clickedBlock, BlockFace clickedFace)
    {
        String toolId = getToolId(itemInHand);
        SniperTool sniperTool = tools.get(toolId);

        switch (action)
        {
            case LEFT_CLICK_AIR:
            case LEFT_CLICK_BLOCK:
            case RIGHT_CLICK_AIR:
            case RIGHT_CLICK_BLOCK:
                break;
            default:
                return false;
        }

        if (sniperTool.hasToolAssigned(itemInHand))
        {
            if (sniperTool.getCurrentBrush() == null)
            {
                getPlayer().sendMessage("No Brush selected.");
                return true;
            }

            if (!getPlayer().hasPermission(sniperTool.getCurrentBrush().getPermissionNode()))
            {
                getPlayer().sendMessage("You are not allowed to use this brush. You're missing the permission node '" + sniperTool.getCurrentBrush().getPermissionNode() + "'");
                return true;
            }

            SnipeData snipeData = sniperTool.getSnipeData();
            if (getPlayer().isSneaking())
            {
                Block targetBlock;
                SnipeAction snipeAction = sniperTool.getActionAssigned(itemInHand);

                switch (action)
                {
                    case LEFT_CLICK_BLOCK:
                    case LEFT_CLICK_AIR:
                        if (clickedBlock != null)
                        {
                            targetBlock = clickedBlock;
                        }
                        else
                        {
                            RangeBlockHelper rangeBlockHelper = createRangeBlockHelper(snipeData);
                            targetBlock = snipeData.isRanged() ? rangeBlockHelper.getRangeBlock() : rangeBlockHelper.getTargetBlock();
                        }

                        switch (snipeAction)
                        {
                            case ARROW:
                                if (targetBlock != null)
                                {
                                    if (SnipeLimits.isRestricted(getPlayer(), targetBlock.getTypeId()))
                                    {
                                        getPlayer().sendMessage("You are not allowed to use " + targetBlock.getType().name() + ".");
                                        return true;
                                    }
                                    int originalVoxel = snipeData.getVoxelId();
                                    snipeData.setVoxelId(targetBlock.getTypeId());
                                    SniperMaterialChangedEvent event = new SniperMaterialChangedEvent(this, toolId, new MaterialData(originalVoxel, snipeData.getData()), new MaterialData(snipeData.getVoxelId(), snipeData.getData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().voxel();
                                    return true;
                                }
                                else
                                {
                                    int originalVoxel = snipeData.getVoxelId();
                                    snipeData.setVoxelId(0);
                                    SniperMaterialChangedEvent event = new SniperMaterialChangedEvent(this, toolId, new MaterialData(originalVoxel, snipeData.getData()), new MaterialData(snipeData.getVoxelId(), snipeData.getData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().voxel();
                                    return true;
                                }
                            case GUNPOWDER:
                                if (targetBlock != null)
                                {
                                    byte originalData = snipeData.getData();
                                    snipeData.setData(targetBlock.getData());
                                    SniperMaterialChangedEvent event = new SniperMaterialChangedEvent(this, toolId, new MaterialData(snipeData.getVoxelId(), originalData), new MaterialData(snipeData.getVoxelId(), snipeData.getData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().data();
                                    return true;
                                }
                                else
                                {
                                    byte originalData = snipeData.getData();
                                    snipeData.setData((byte) 0);
                                    SniperMaterialChangedEvent event = new SniperMaterialChangedEvent(this, toolId, new MaterialData(snipeData.getVoxelId(), originalData), new MaterialData(snipeData.getVoxelId(), snipeData.getData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().data();
                                    return true;
                                }
                            default:
                                break;
                        }
                        break;
                    case RIGHT_CLICK_AIR:
                    case RIGHT_CLICK_BLOCK:
                        if (clickedBlock != null)
                        {
                            targetBlock = clickedBlock;
                        }
                        else
                        {
                            RangeBlockHelper rangeBlockHelper = createRangeBlockHelper(snipeData);
                            targetBlock = snipeData.isRanged() ? rangeBlockHelper.getRangeBlock() : rangeBlockHelper.getTargetBlock();
                        }

                        switch (snipeAction)
                        {
                            case ARROW:
                                if (targetBlock != null)
                                {
                                    int originalId = snipeData.getReplaceId();
                                    snipeData.setReplaceId(targetBlock.getTypeId());
                                    SniperReplaceMaterialChangedEvent event = new SniperReplaceMaterialChangedEvent(this, toolId, new MaterialData(originalId, snipeData.getReplaceData()), new MaterialData(snipeData.getReplaceId(), snipeData.getReplaceData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().replace();
                                    return true;
                                }
                                else
                                {
                                    int originalId = snipeData.getReplaceId();
                                    snipeData.setReplaceId(0);
                                    SniperReplaceMaterialChangedEvent event = new SniperReplaceMaterialChangedEvent(this, toolId, new MaterialData(originalId, snipeData.getReplaceData()), new MaterialData(snipeData.getReplaceId(), snipeData.getReplaceData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().replace();
                                    return true;
                                }
                            case GUNPOWDER:
                                if (targetBlock != null)
                                {
                                    byte originalData = snipeData.getReplaceData();
                                    snipeData.setReplaceData(targetBlock.getData());
                                    SniperReplaceMaterialChangedEvent event = new SniperReplaceMaterialChangedEvent(this, toolId, new MaterialData(snipeData.getReplaceId(), originalData), new MaterialData(snipeData.getReplaceId(), snipeData.getReplaceData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().replaceData();
                                    return true;
                                }
                                else
                                {
                                    byte originalData = snipeData.getReplaceData();
                                    snipeData.setReplaceData((byte) 0);
                                    SniperReplaceMaterialChangedEvent event = new SniperReplaceMaterialChangedEvent(this, toolId, new MaterialData(snipeData.getReplaceId(), originalData), new MaterialData(snipeData.getReplaceId(), snipeData.getReplaceData()));
                                    Bukkit.getPluginManager().callEvent(event);
                                    snipeData.getVoxelMessage().replaceData();
                                    return true;
                                }
                            default:
                                break;
                        }
                        break;
                    default:
                        return false;
                }
            }
            else
            {
                Block targetBlock;
                Block lastBlock;
                SnipeAction snipeAction = sniperTool.getActionAssigned(itemInHand);

                switch (action)
                {
                    case RIGHT_CLICK_AIR:
                    case RIGHT_CLICK_BLOCK:
                        break;
                    default:
                        return false;
                }

                if (clickedBlock != null)
                {
                    targetBlock = clickedBlock;
                    lastBlock = clickedBlock.getRelative(clickedFace);
                    if (lastBlock == null)
                    {
                        getPlayer().sendMessage(ChatColor.RED + "Snipe target block must be visible.");
                        return true;
                    }
                }
                else
                {
                    RangeBlockHelper rangeBlockHelper = createRangeBlockHelper(snipeData);
                    targetBlock = snipeData.isRanged() ? rangeBlockHelper.getRangeBlock() : rangeBlockHelper.getTargetBlock();
                    lastBlock = rangeBlockHelper.getLastBlock();

                    if (targetBlock == null || lastBlock == null)
                    {
                        getPlayer().sendMessage(ChatColor.RED + "Snipe target block must be visible.");
                        return true;
                    }
                }

                limitSnipeData(snipeData, sniperTool.getCurrentBrush());

                SnipeSession session = SnipeSession.begin(this, getPlayer(), plugin.getVoxelSniperConfiguration());
                try
                {
                    if (sniperTool.getCurrentBrush() instanceof PerformBrush)
                    {
                        PerformBrush performerBrush = (PerformBrush) sniperTool.getCurrentBrush();
                        performerBrush.initP(snipeData);
                    }

                    return sniperTool.getCurrentBrush().perform(snipeAction, snipeData, targetBlock, lastBlock);
                }
                finally
                {
                    session.end();
                }
            }
        }
        return false;
    }

    private RangeBlockHelper createRangeBlockHelper(SnipeData snipeData)
    {
        int maxRange = Math.max(0, plugin.getVoxelSniperConfiguration().getMaxRange());
        int range = snipeData.isRanged() ? SnipeLimits.clamp(snipeData.getRange(), 0, maxRange) : maxRange;
        return new RangeBlockHelper(getPlayer(), getPlayer().getWorld(), range);
    }

    /**
     * Limits the settings right before they are used. Brush parameters and other plugins can set them without any check.
     */
    private void limitSnipeData(SnipeData snipeData, IBrush brush)
    {
        // The punish brush uses the size, height and center for the range, duration and level of a punishment.
        if (brush instanceof PunishBrush)
        {
            return;
        }
        snipeData.setBrushSize(SnipeLimits.limitSize(getPlayer(), snipeData.getBrushSize()));
        snipeData.setVoxelHeight(SnipeLimits.limitHeight(getPlayer(), snipeData.getVoxelHeight()));
        snipeData.setcCen(SnipeLimits.limitHeight(getPlayer(), snipeData.getcCen()));
    }

    /**
     * Passes parameters of a command to a brush. Some brushes change blocks while they read them.
     *
     * @param brush      Brush to configure
     * @param parameters Parameters of the command
     * @param snipeData  Data of the current tool
     */
    public void parseParameters(IBrush brush, String[] parameters, SnipeData snipeData)
    {
        SnipeSession session = SnipeSession.begin(this, getPlayer(), plugin.getVoxelSniperConfiguration());
        try
        {
            if (brush instanceof Performer)
            {
                ((Performer) brush).parse(parameters, snipeData);
            }
            else
            {
                brush.parameters(parameters, snipeData);
            }
        }
        catch (NumberFormatException exception)
        {
            getPlayer().sendMessage(ChatColor.RED + "Invalid brush parameters, a number was expected.");
        }
        catch (ArrayIndexOutOfBoundsException exception)
        {
            getPlayer().sendMessage(ChatColor.RED + "Invalid brush parameters, a value is missing.");
        }
        finally
        {
            session.end();
        }
    }

    public IBrush setBrush(String toolId, Class<? extends IBrush> brush)
    {
        if (!tools.containsKey(toolId))
        {
            return null;
        }

        return tools.get(toolId).setCurrentBrush(brush);
    }

    public IBrush getBrush(String toolId)
    {
        if (!tools.containsKey(toolId))
        {
            return null;
        }

        return tools.get(toolId).getCurrentBrush();
    }

    public IBrush previousBrush(String toolId)
    {
        if (!tools.containsKey(toolId))
        {
            return null;
        }

        return tools.get(toolId).previousBrush();
    }

    public boolean setTool(String toolId, SnipeAction action, Material itemInHand)
    {
        for (Map.Entry<String, SniperTool> entry : tools.entrySet())
        {
            if (entry.getKey() != toolId && entry.getValue().hasToolAssigned(itemInHand))
            {
                return false;
            }
        }

        if (!tools.containsKey(toolId))
        {
            SniperTool tool = new SniperTool(this);
            tools.put(toolId, tool);
        }
        tools.get(toolId).assignAction(action, itemInHand);
        return true;
    }

    public void removeTool(String toolId, Material itemInHand)
    {
        if (!tools.containsKey(toolId))
        {
            SniperTool tool = new SniperTool(this);
            tools.put(toolId, tool);
        }
        tools.get(toolId).unassignAction(itemInHand);
    }

    public void removeTool(String toolId)
    {
        if (toolId == null)
        {
            return;
        }
        tools.remove(toolId);
    }

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public void storeUndo(Undo undo)
    {
        SnipeSession.undoStored(undo);
        if (VoxelSniper.getInstance().getVoxelSniperConfiguration().getUndoCacheSize() <= 0)
        {
            return;
        }
        if (undo != null && undo.getSize() > 0)
        {
            while (undoList.size() >= plugin.getVoxelSniperConfiguration().getUndoCacheSize())
            {
                this.undoList.pollLast();
            }
            undoList.push(undo);
            trimUndoBlocks();
        }
    }

    /**
     * Drops the oldest undos when they hold too many blocks. The most recent one is always kept.
     */
    private void trimUndoBlocks()
    {
        int maxBlocks = plugin.getVoxelSniperConfiguration().getMaxUndoBlocks();
        long blocks = 0;
        for (Iterator<Undo> it = undoList.iterator(); it.hasNext(); )
        {
            Undo undo = it.next();
            blocks += undo.getSize();
            if (blocks > maxBlocks && undo != undoList.peek())
            {
                it.remove();
            }
        }
    }

    /**
     * Drops everything that refers to an unloaded world.
     *
     * @param world Unloaded world
     */
    void forgetWorld(World world)
    {
        for (Iterator<Undo> it = undoList.iterator(); it.hasNext(); )
        {
            if (it.next().isIn(world))
            {
                it.remove();
            }
        }
        for (SniperTool tool : tools.values())
        {
            tool.forgetWorld(world);
        }
    }

    public void undo()
    {
        undo(1);
    }

    public void undo(int amount)
    {
        int sum = 0;
        if (this.undoList.isEmpty())
        {
            getPlayer().sendMessage(ChatColor.GREEN + "There's nothing to undo.");
        }
        else
        {
            for (int x = 0; x < amount && !undoList.isEmpty(); x++)
            {
                Undo undo = this.undoList.pop();
                if (undo != null)
                {
                    undo.undo();
                    sum += undo.getSize();
                }
                else
                {
                    break;
                }
            }
            getPlayer().sendMessage(ChatColor.GREEN + "Undo successful:  " + ChatColor.RED + sum + ChatColor.GREEN + " blocks have been replaced.");
        }
    }

    public void reset(String toolId)
    {
        SniperTool backup = tools.remove(toolId);
        SniperTool newTool = new SniperTool(this);

        for (Map.Entry<SnipeAction, Material> entry : backup.getActionTools().entrySet())
        {
            newTool.assignAction(entry.getKey(), entry.getValue());
        }
        tools.put(toolId, newTool);
    }

    public SnipeData getSnipeData(String toolId)
    {
        return tools.containsKey(toolId) ? tools.get(toolId).getSnipeData() : null;
    }

    public void displayInfo()
    {
        String currentToolId = getCurrentToolId();
        SniperTool sniperTool = tools.get(currentToolId);
        IBrush brush = sniperTool.getCurrentBrush();
        getPlayer().sendMessage("Current Tool: " + ((currentToolId != null) ? currentToolId : "Default Tool"));
        if (brush == null)
        {
            getPlayer().sendMessage("No brush selected.");
            return;
        }
        brush.info(sniperTool.getMessageHelper());
        if (brush instanceof Performer)
        {
            ((Performer) brush).showInfo(sniperTool.getMessageHelper());
        }
    }

    public SniperTool getSniperTool(String toolId)
    {
        return tools.get(toolId);
    }

    public class SniperTool
    {
        private BiMap<SnipeAction, Material> actionTools = HashBiMap.create();
        private ClassToInstanceMap<IBrush> brushes = MutableClassToInstanceMap.create();
        private Class<? extends IBrush> currentBrush;
        private Class<? extends IBrush> previousBrush;
        private SnipeData snipeData;
        private Message messageHelper;

        private SniperTool(Sniper owner)
        {
            this(SnipeBrush.class, new SnipeData(owner));
        }

        private SniperTool(Class<? extends IBrush> currentBrush, SnipeData snipeData)
        {
            this.snipeData = snipeData;
            messageHelper = new Message(snipeData);
            snipeData.setVoxelMessage(messageHelper);

            IBrush newBrushInstance = instanciateBrush(currentBrush);
            if (snipeData.owner().getPlayer().hasPermission(newBrushInstance.getPermissionNode()))
            {
                brushes.put(currentBrush, newBrushInstance);
                this.currentBrush = currentBrush;
            }
        }

        public boolean hasToolAssigned(Material material)
        {
            return actionTools.containsValue(material);
        }

        public SnipeAction getActionAssigned(Material itemInHand)
        {
            return actionTools.inverse().get(itemInHand);
        }

        public Material getToolAssigned(SnipeAction action)
        {
            return actionTools.get(action);
        }

        public void assignAction(SnipeAction action, Material itemInHand)
        {
            actionTools.forcePut(action, itemInHand);
        }

        public void unassignAction(Material itemInHand)
        {
            actionTools.inverse().remove(itemInHand);
        }

        public BiMap<SnipeAction, Material> getActionTools()
        {
            return ImmutableBiMap.copyOf(actionTools);
        }

        public SnipeData getSnipeData()
        {
            return snipeData;
        }

        public Message getMessageHelper()
        {
            return messageHelper;
        }

        public IBrush getCurrentBrush()
        {
            if (currentBrush == null)
            {
                return null;
            }
            return brushes.getInstance(currentBrush);
        }

        public IBrush setCurrentBrush(Class<? extends IBrush> brush)
        {
            Preconditions.checkNotNull(brush, "Can't set brush to null.");
            IBrush brushInstance = brushes.get(brush);
            if (brushInstance == null)
            {
                brushInstance = instanciateBrush(brush);
                Preconditions.checkNotNull(brushInstance, "Could not instanciate brush class.");
                if (snipeData.owner().getPlayer().hasPermission(brushInstance.getPermissionNode()))
                {
                    brushes.put(brush, brushInstance);
                    previousBrush = currentBrush;
                    currentBrush = brush;
                    return brushInstance;
                }
            }

            if (snipeData.owner().getPlayer().hasPermission(brushInstance.getPermissionNode()))
            {
                previousBrush = currentBrush;
                currentBrush = brush;
                return brushInstance;
            }

            return null;
        }

        public IBrush previousBrush()
        {
            if (previousBrush == null)
            {
                return null;
            }
            return setCurrentBrush(previousBrush);
        }

        private void forgetWorld(World world)
        {
            for (Class<? extends IBrush> brushClass : new ArrayList<Class<? extends IBrush>>(brushes.keySet()))
            {
                IBrush brush = brushes.get(brushClass);
                if (brush instanceof Brush && ((Brush) brush).isIn(world))
                {
                    // Brushes keep blocks in their own fields, a new instance is the only way to get rid of all of them.
                    IBrush newBrushInstance = instanciateBrush(brushClass);
                    if (newBrushInstance != null)
                    {
                        brushes.put(brushClass, newBrushInstance);
                    }
                }
            }
        }

        private IBrush instanciateBrush(Class<? extends IBrush> brush)
        {
            try
            {
                return brush.newInstance();
            }
            catch (InstantiationException e)
            {
                return null;
            }
            catch (IllegalAccessException e)
            {
                return null;
            }
        }
    }
}
