package com.github.tatercertified.craftsades.blocks.entity;

import com.github.tatercertified.craftsades.interfaces.KeepControlled;
import com.github.tatercertified.craftsades.kingdom.Kingdom;
import com.github.tatercertified.craftsades.storage.KeepEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

public class KeepCoreBlockEntity extends BlockEntity {
    private final HashMap<String, ArrayList<KeepEntry>> STORAGE = new HashMap<>();
    private final Set<KeepControlled> TRACKED_STORAGE = new HashSet<>();
    private final Kingdom kingdom;

    // TODO Register in BlockEntityTypes.java
    public static BlockEntityType<KeepCoreBlockEntity> KEEP_CORE;

    public KeepCoreBlockEntity(BlockPos worldPosition, BlockState blockState, Kingdom kingdom) {
        super(KEEP_CORE, worldPosition, blockState);
        this.kingdom = kingdom;
    }

    /**
     * When villagers are looking for materials, they will ask the Keep Core where the items they need are stored.
     * This method provides those locations (as many locations as necessary to get the desired number of an item)
     * @param type The type of item to look for
     * @param amount The amount of that item needed
     * @return The list of locations for the items, or null if the keep does not have enough of that item
     */
    public List<KeepEntry> getItemLocations(String type, int amount) {
        ArrayList<KeepEntry> entries = STORAGE.get(type);
        if (entries == null) {
            return null;
        }

        List<KeepEntry> keepEntries = new ArrayList<>();
        int index = 0;
        while (amount > 0 && index < entries.size()) {
            KeepEntry keepEntry = entries.get(index);
            amount -= keepEntry.getCount();
            keepEntries.add(keepEntry);
            index++;
        }

        if (amount > 0) {
            // There are not a sufficient number of items stored
            return null;
        } else {
            return keepEntries;
        }
    }

    /**
     * Adds a {@link net.minecraft.world.Container} to the Keep Core to be tracked
     * @param controlled The container (one that extends KeepControlled) to be tracked
     */
    public void addStorageBlock(KeepControlled controlled) {
        if (!this.TRACKED_STORAGE.contains(controlled)) {
            controlled.setKeep(this.worldPosition);
            this.TRACKED_STORAGE.add(controlled);
            controlled.pushAllItemsToKeep(this);
        }
    }

    /**
     * Removes a tracked Container from the Keep Core
     * @param controlled The Container (that extends KeepControlled) to remove
     */
    public void removeStorageBlock(KeepControlled controlled) {
        for (String itemType : controlled.getUniqueItemTypes()) {
            Iterator<KeepEntry> entryIterator = STORAGE.get(itemType).listIterator();
            while (entryIterator.hasNext()) {
                KeepEntry entry = entryIterator.next();
                if (entry.getInstance().isEqual(controlled)) {
                    entryIterator.remove();
                    break;
                }
            }
        }
        this.TRACKED_STORAGE.remove(controlled);
    }

    /**
     * Removes all tracked Containers when the BlockEntity is removed
     */
    public void removeAllTrackedStorage() {
        for (KeepControlled controlled : this.TRACKED_STORAGE) {
            controlled.setKeep(null);
        }
        // This is only called when the Keep Core is broken, so all data structures will be automatically cleared by the GC
    }

    /**
     * Pushes a change to a remote inventory to the Keep Core
     * @param controlled The remote Container that has been changed
     * @param itemType The item type that was changed
     * @param by The amount it was changed by (+ for adding, - for removing)
     */
    public void pushChanges(KeepControlled controlled, String itemType, int by) {
        List<KeepEntry> list = STORAGE.get(itemType);

        if (list == null) {
            // Item not present in Keep Core
            ArrayList<KeepEntry> newList = new ArrayList<>();
            newList.add(new KeepEntry(by, controlled));
            STORAGE.put(itemType, newList);
        } else {
            Iterator<KeepEntry> entryIterator = list.listIterator();
            while (entryIterator.hasNext()) {
                KeepEntry entry = entryIterator.next();
                if (entry.getInstance().isEqual(controlled)) {
                    if (entry.modifyCountBy(by)) {
                        // The entry is empty and should be removed
                        if (list.size() == 1) {
                            // Remove all if this was the only entry
                            STORAGE.remove(itemType);
                        } else {
                            entryIterator.remove();
                        }
                    }
                    return;
                }
            }

            // Not found, adding entry
            list.add(new KeepEntry(by, controlled));
        }
    }

    /**
     * This should only be used sparsely when adding a new storage block
     * @return Access to all storage
     */
    public HashMap<String, ArrayList<KeepEntry>> getStorage() {
        return this.STORAGE;
    }
}
