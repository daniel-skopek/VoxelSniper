package com.thevoxelbox.voxelsniper;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.CommandBlock;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Furnace;
import org.bukkit.block.NoteBlock;
import org.bukkit.block.Sign;
import org.bukkit.block.Skull;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds {@link BlockState}s that can be later on used to reset those block locations back to the recorded states.
 */
public class Undo
{

    private static final Set<Material> FALLING_MATERIALS = EnumSet.of(
            Material.WATER,
            Material.STATIONARY_WATER,
            Material.LAVA,
            Material.STATIONARY_LAVA
    );
    private static final Set<Material> FALLOFF_MATERIALS = EnumSet.of(
            Material.SAPLING,
            Material.BED_BLOCK,
            Material.POWERED_RAIL,
            Material.DETECTOR_RAIL,
            Material.LONG_GRASS,
            Material.DEAD_BUSH,
            Material.PISTON_EXTENSION,
            Material.YELLOW_FLOWER,
            Material.RED_ROSE,
            Material.BROWN_MUSHROOM,
            Material.RED_MUSHROOM,
            Material.TORCH,
            Material.FIRE,
            Material.CROPS,
            Material.SIGN_POST,
            Material.WOODEN_DOOR,
            Material.LADDER,
            Material.RAILS,
            Material.WALL_SIGN,
            Material.LEVER,
            Material.STONE_PLATE,
            Material.IRON_DOOR_BLOCK,
            Material.WOOD_PLATE,
            Material.REDSTONE_TORCH_OFF,
            Material.REDSTONE_TORCH_ON,
            Material.REDSTONE_WIRE,
            Material.STONE_BUTTON,
            Material.SNOW,
            Material.CACTUS,
            Material.SUGAR_CANE_BLOCK,
            Material.CAKE_BLOCK,
            Material.DIODE_BLOCK_OFF,
            Material.DIODE_BLOCK_ON,
            Material.TRAP_DOOR,
            Material.PUMPKIN_STEM,
            Material.MELON_STEM,
            Material.VINE,
            Material.WATER_LILY,
            Material.NETHER_WARTS
    );
    private final Set<Position> positions = new HashSet<Position>();
    private final List<BlockState> normal = new ArrayList<BlockState>();
    private final List<BlockState> falloff = new ArrayList<BlockState>();
    private final List<BlockState> dropdown = new ArrayList<BlockState>();
    /**
     * Contents taken out of recorded containers, so that they do not drop when the container is replaced.
     */
    private final Map<BlockState, ItemStack[]> inventories = new IdentityHashMap<BlockState, ItemStack[]>();

    /**
     * Get the number of blocks in the collection.
     *
     * @return size of the Undo collection
     */
    public int getSize()
    {
        return positions.size();
    }

    /**
     * Adds a Block to the collection. Only the first state of a block is recorded.
     *
     * @param block Block to be added
     */
    public void put(Block block)
    {
        if (!SnipeSession.canChange(block) || !positions.add(new Position(block.getLocation())))
        {
            return;
        }
        if (positions.size() == 1)
        {
            SnipeSession.undoUsed(this);
        }

        BlockState blockState = block.getState();
        Material type = block.getType();
        if (Undo.FALLING_MATERIALS.contains(type))
        {
            dropdown.add(blockState);
        }
        else if (Undo.FALLOFF_MATERIALS.contains(type))
        {
            falloff.add(blockState);
        }
        else
        {
            normal.add(blockState);
        }

        if (blockState instanceof InventoryHolder && SnipeSession.isKeepingInventories())
        {
            takeInventory(blockState);
        }
    }

    /**
     * Set the blockstates of all recorded blocks back to the state when they were inserted.
     */
    public void undo()
    {
        undo(normal);
        undo(falloff);
        undo(dropdown);
    }

    private void undo(List<BlockState> blockStates)
    {
        for (BlockState blockState : blockStates)
        {
            blockState.update(true, false);
            updateSpecialBlocks(blockState);
        }
    }

    /**
     * @param world World to look for
     * @return true if any of the recorded blocks is in the world
     */
    boolean isIn(World world)
    {
        for (Position position : positions)
        {
            if (world.equals(position.world))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns taken contents to containers that were recorded, but not replaced. The undo will not touch their contents.
     */
    @SuppressWarnings("deprecation")
    void returnInventories()
    {
        for (Iterator<Map.Entry<BlockState, ItemStack[]>> it = inventories.entrySet().iterator(); it.hasNext(); )
        {
            Map.Entry<BlockState, ItemStack[]> entry = it.next();
            Block block = entry.getKey().getBlock();
            if (block.getTypeId() == entry.getKey().getTypeId() && setInventory(block.getState(), entry.getValue()))
            {
                it.remove();
            }
        }
    }

    private void takeInventory(BlockState blockState)
    {
        Inventory inventory = getInventory(blockState);
        if (inventory == null)
        {
            return;
        }

        ItemStack[] contents = inventory.getContents();
        boolean empty = true;
        for (int i = 0; i < contents.length; i++)
        {
            if (contents[i] != null)
            {
                contents[i] = contents[i].clone();
                empty = false;
            }
        }
        if (!empty)
        {
            inventories.put(blockState, contents);
            inventory.clear();
        }
    }

    private static boolean setInventory(BlockState blockState, ItemStack[] contents)
    {
        Inventory inventory = blockState instanceof InventoryHolder ? getInventory(blockState) : null;
        if (inventory == null || inventory.getSize() < contents.length)
        {
            return false;
        }
        inventory.setContents(contents);
        return true;
    }

    /**
     * @return inventory of the block alone, without the other half of a double chest
     */
    private static Inventory getInventory(BlockState blockState)
    {
        return blockState instanceof Chest ? ((Chest) blockState).getBlockInventory() : ((InventoryHolder) blockState).getInventory();
    }

    /**
     * @param blockState
     */
    private void updateSpecialBlocks(BlockState blockState)
    {
        BlockState currentState = blockState.getBlock().getState();
        ItemStack[] contents = inventories.get(blockState);
        if (contents != null)
        {
            setInventory(currentState, contents);
        }

        if (blockState instanceof CreatureSpawner && currentState instanceof CreatureSpawner)
        {
            if (((CreatureSpawner) blockState).getSpawnedType() != null)
            {
                ((CreatureSpawner) currentState).setSpawnedType(((CreatureSpawner) blockState).getSpawnedType());
            }
            ((CreatureSpawner) currentState).setDelay(((CreatureSpawner) blockState).getDelay());
            currentState.update();
        }
        else if (blockState instanceof Furnace && currentState instanceof Furnace)
        {
            ((Furnace) currentState).setBurnTime(((Furnace) blockState).getBurnTime());
            ((Furnace) currentState).setCookTime(((Furnace) blockState).getCookTime());
            currentState.update();
        }
        else if (blockState instanceof NoteBlock && currentState instanceof NoteBlock)
        {
            ((NoteBlock) currentState).setNote(((NoteBlock) blockState).getNote());
            currentState.update();
        }
        else if (blockState instanceof Sign && currentState instanceof Sign)
        {
            int i = 0;
            for (String text : ((Sign) blockState).getLines())
            {
                ((Sign) currentState).setLine(i++, text);
            }
            currentState.update();
        }
        else if (blockState instanceof CommandBlock && currentState instanceof CommandBlock)
        {
            ((CommandBlock) currentState).setCommand(((CommandBlock) blockState).getCommand());
            ((CommandBlock) currentState).setName(((CommandBlock) blockState).getName());
            currentState.update();
        }
        else if (blockState instanceof Skull && currentState instanceof Skull)
        {
            // The profile holds the texture of custom heads and there is no API for it.
            copyFields(blockState, currentState, "profile", "skullType", "rotation");
            currentState.update();
        }
        else if (blockState.getClass().getSimpleName().equals("CraftBanner") && currentState.getClass() == blockState.getClass())
        {
            // Banners are not a part of the API that this plugin is compiled with.
            copyFields(blockState, currentState, "base", "patterns");
            currentState.update();
        }
    }

    private static void copyFields(BlockState from, BlockState to, String... names)
    {
        for (String name : names)
        {
            try
            {
                Field field = from.getClass().getDeclaredField(name);
                field.setAccessible(true);
                field.set(to, field.get(from));
            }
            catch (Exception ignored)
            {
                // Different server version, the block is restored without this value.
            }
        }
    }

    /**
     * Position of a recorded block.
     */
    private static final class Position
    {
        private final World world;
        private final int x;
        private final int y;
        private final int z;

        private Position(Location location)
        {
            this.world = location.getWorld();
            this.x = location.getBlockX();
            this.y = location.getBlockY();
            this.z = location.getBlockZ();
        }

        @Override
        public boolean equals(Object other)
        {
            if (!(other instanceof Position))
            {
                return false;
            }
            Position position = (Position) other;
            return x == position.x && y == position.y && z == position.z && (world == null ? position.world == null : world.equals(position.world));
        }

        @Override
        public int hashCode()
        {
            return x * 73856093 ^ y * 19349663 ^ z * 83492791;
        }
    }
}
