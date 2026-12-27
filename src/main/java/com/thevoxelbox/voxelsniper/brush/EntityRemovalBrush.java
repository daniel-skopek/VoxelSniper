package com.thevoxelbox.voxelsniper.brush;

import com.thevoxelbox.voxelsniper.Message;
import com.thevoxelbox.voxelsniper.SnipeData;
import com.thevoxelbox.voxelsniper.SnipeSession;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.NPC;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;

/**
 *
 */
public class EntityRemovalBrush extends Brush
{
    /**
     *
     */
    public EntityRemovalBrush()
    {
        this.setName("Entity Removal");
    }

    private void radialRemoval(SnipeData v)
    {
        final Location center = getTargetBlock().getLocation().add(0.5, 0.5, 0.5);
        final double radius = v.getBrushSize() + 0.5;
        int entityCount = 0;
        int chunkCount = 0;

        for (int x = floorChunk(center.getX() - radius); x <= floorChunk(center.getX() + radius); x++)
        {
            for (int z = floorChunk(center.getZ() - radius); z <= floorChunk(center.getZ() + radius); z++)
            {
                if (getWorld().isChunkLoaded(x, z))
                {
                    entityCount += removeEntities(getWorld().getChunkAt(x, z), center, radius * radius);
                    chunkCount++;
                }
            }
        }
        v.sendMessage(ChatColor.GREEN + "Removed " + ChatColor.RED + entityCount + ChatColor.GREEN + " entities out of " + ChatColor.BLUE + chunkCount + ChatColor.GREEN + " chunks.");
    }

    private static int floorChunk(double coordinate)
    {
        return (int) Math.floor(coordinate) >> 4;
    }

    /**
     * @return true for players, decorations and entities that belong to somebody
     */
    private static boolean isKept(Entity entity)
    {
        // Armor stands are not a part of the API that this plugin is compiled with.
        return entity instanceof Player || entity instanceof Hanging || entity instanceof NPC || entity.getType().name().equals("ARMOR_STAND")
                || (entity instanceof LivingEntity && ((LivingEntity) entity).getCustomName() != null)
                || (entity instanceof Tameable && ((Tameable) entity).isTamed());
    }

    private int removeEntities(Chunk chunk, Location center, double radiusSquared)
    {
        int entityCount = 0;

        for (Entity entity : chunk.getEntities())
        {
            if (isKept(entity) || entity.getLocation().distanceSquared(center) > radiusSquared || !SnipeSession.canChange(entity.getLocation().getBlock()))
            {
                continue;
            }
            entity.remove();
            entityCount++;
        }

        return entityCount;
    }

    @Override
    protected void arrow(SnipeData v)
    {
        this.radialRemoval(v);
    }

    @Override
    protected void powder(SnipeData v)
    {
        this.radialRemoval(v);
    }

    @Override
    public void info(Message vm)
    {
        vm.brushName(getName());
        vm.size();
    }

    @Override
    public String getPermissionNode()
    {
        return "voxelsniper.brush.entityremoval";
    }
}
