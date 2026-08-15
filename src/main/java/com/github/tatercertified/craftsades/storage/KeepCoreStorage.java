package com.github.tatercertified.craftsades.storage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;

import java.util.*;

public class KeepCoreStorage implements Storage<ItemVariant> {

    // Maps a chest's position to its storage interface
    private final Map<BlockPos, Storage<ItemVariant>> networkStorages = new HashMap<>();

    // Keeps a snapshot of what was previously in a storage container
    private final Map<BlockPos, Map<ItemVariant, Long>> storageSnapshots = new HashMap<>();

    // Global cache for the current inventory of the Keep Core
    private final Map<ItemVariant, Long> globalCache = new HashMap<>();

    /**
     * Adds a Storage container to the Keep Core network.
     * INTERNAL USE ONLY
     * Use {@link com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity#linkNewContainer(BlockPos)} to add a container to the network via a player interaction
     * @param pos The position of the Storage container
     * @param storage The Storage container instance
     */
    public void addStorageToNetwork(BlockPos pos, Storage<ItemVariant> storage) {
        this.networkStorages.put(pos, storage);
        // Create a new snapshot
        updateSingleStorageContainer(pos);
    }

    /**
     * Removes a Storage container from the Keep Core network.
     * INTERNAL USE ONLY
     * Use {@link com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity#unlinkContainer(BlockPos)} to remove a container from the network via a player interaction
     * @param pos The position of the Storage container
     */
    public void removeStorageFromNetwork(BlockPos pos) {
        this.networkStorages.remove(pos);
        Map<ItemVariant, Long> oldSnapshot = this.storageSnapshots.remove(pos);

        // Subtract the removed chest's contents from the global cache
        if (oldSnapshot != null) {
            oldSnapshot.forEach((variant, amount) ->
                    globalCache.merge(variant, -amount, (a, b) -> a + b <= 0 ? null : a + b)
            );
        }
    }

    /**
     * Recalculates a single storage container
     */
    public void updateSingleStorageContainer(BlockPos pos) {
        Storage<ItemVariant> storage = networkStorages.get(pos);
        if (storage == null) {
            return;
        }

        Map<ItemVariant, Long> oldSnapshot = storageSnapshots.getOrDefault(pos, Collections.emptyMap());
        Map<ItemVariant, Long> newSnapshot = new HashMap<>();

        // Read the chest's new state
        for (StorageView<ItemVariant> view : storage) {
            if (!view.isResourceBlank()) {
                newSnapshot.merge(view.getResource(), view.getAmount(), Long::sum);
            }
        }

        // Remove old state from global cache
        oldSnapshot.forEach((variant, amount) ->
                globalCache.merge(variant, -amount, (a, b) -> a + b <= 0 ? null : a + b)
        );

        // Add new state to global cache
        newSnapshot.forEach((variant, amount) ->
                globalCache.merge(variant, amount, Long::sum)
        );

        // Save new snapshot
        storageSnapshots.put(pos, newSnapshot);
    }

    /**
     * Gets the amount of an item available.
     * INTERNAL USE ONLY
     * Use {@link com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity#getAvailableAmount}
     * @param variant The type of item
     * @return The quantity available of that item
     */
    public long getAvailableAmount(ItemVariant variant) {
        return globalCache.getOrDefault(variant, 0L);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long totalInserted = 0;
        for (Storage<ItemVariant> storage : networkStorages.values()) {
            totalInserted += storage.insert(resource, maxAmount - totalInserted, transaction);
            if (totalInserted >= maxAmount) {
                break;
            }
        }
        return totalInserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long totalExtracted = 0;
        for (Storage<ItemVariant> storage : networkStorages.values()) {
            totalExtracted += storage.extract(resource, maxAmount - totalExtracted, transaction);
            if (totalExtracted >= maxAmount) {
                break;
            }
        }
        return totalExtracted;
    }

    @Override
    public Iterator<StorageView<ItemVariant>> iterator() {
        return networkStorages.values().stream().flatMap(s -> {
            List<StorageView<ItemVariant>> views = new ArrayList<>();
            s.iterator().forEachRemaining(views::add);
            return views.stream();
        }).iterator();
    }
}
