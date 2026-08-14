package com.github.tatercertified.craftsades.storage;

import com.github.tatercertified.craftsades.interfaces.KeepControlled;

public class KingdomChestEntry {
    private int count;
    private final KeepControlled instance;

    public KingdomChestEntry(int count, KeepControlled instance) {
        this.count = count;
        this.instance = instance;
    }

    public int getCount() {
        return this.count;
    }

    /**
     * Returns true if the entry is empty
     * @param amount The amount to modify the count by
     * @return True if the entry is empty
     */
    public boolean modifyCountBy(int amount) {
        this.count += amount;
        return this.count <= 0;
    }

    public KeepControlled getInstance() {
        return this.instance;
    }
}
