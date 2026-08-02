package com.github.tatercertified.craftsades.mixin;

import com.github.tatercertified.craftsades.blocks.entity.KeepCoreBlockEntity;
import com.github.tatercertified.craftsades.interfaces.KeepControlled;
import com.github.tatercertified.craftsades.storage.KeepEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.*;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerBlockEntityMixin extends BaseContainerBlockEntity implements KeepControlled {
    private BlockPos keepPos;

    protected RandomizableContainerBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public void setKeep(@Nullable BlockPos keepPos) {
        this.keepPos = keepPos;
    }

    @Override
    public BlockPos getKeep() {
        return this.keepPos;
    }

    @Override
    public void pushAllItemsToKeep(KeepCoreBlockEntity keepCore) {
        HashMap<String, ArrayList<KeepEntry>> keepCoreStorage = keepCore.getStorage();
        for (ItemStack stack : this.getItems()) {
            String itemId = stack.getItem().getDescriptionId();
            if (keepCoreStorage.containsKey(itemId)) {
                ArrayList<KeepEntry> list = keepCoreStorage.get(itemId);
                for (KeepEntry entry : list) {
                    if (entry.getInstance().isEqual(this)) {
                        entry.modifyCountBy(stack.count());
                        return;
                    }
                }
                // Existing item not found from this container
                list.add(new KeepEntry(stack.count(), this));
            } else {
                ArrayList<KeepEntry> list = new ArrayList<>();
                list.add(new KeepEntry(stack.count(), this));
                keepCoreStorage.put(itemId, list);
            }
        }
    }

    @Override
    public Set<String> getUniqueItemTypes() {
        Set<String> itemTypes = new HashSet<>();
        for (ItemStack stack : this.getItems()) {
            itemTypes.add(stack.getItem().getDescriptionId());
        }
        return itemTypes;
    }

    @Override
    public BlockPos getStoragePosition() {
        return this.worldPosition;
    }

    @Override
    public boolean hasKeepAssigned() {
        return this.keepPos != null;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        Optional<Long> potentialPos = input.getLong("keep_pos");
        this.keepPos = potentialPos.map(BlockPos::of).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.keepPos != null) {
            output.putLong("keep_pos", this.keepPos.asLong());
        }
    }

    // TODO See if this covers all item modification scenarios (It probably doesn't). We need to see wherever setChanged() is called and wrap it. Or we can somehow get the changed items from the container before the packet is sent
    @Override
    public void setItem(int slot, ItemStack itemStack) {
        if (!this.level.isClientSide()) {
            ItemStack priorItem = this.getItem(slot);
            int priorItemCount = priorItem.count();
            Item priorItemType = priorItem.getItem();
            super.setItem(slot, itemStack);
            KeepCoreBlockEntity keepCore = this.getKeepInstance((ServerLevel) this.level);
            if (itemStack.is(priorItemType)) {
                // Item Type is the Same
                int amountChange = itemStack.count() - priorItemCount;
                keepCore.pushChanges(this, priorItemType.getDescriptionId(), amountChange);
            } else {
                // Item Type Changed
                keepCore.pushChanges(this, priorItemType.getDescriptionId(), -priorItemCount);
                keepCore.pushChanges(this, itemStack.getItem().getDescriptionId(), itemStack.count());
            }
        } else {
            super.setItem(slot, itemStack);
        }
    }
}
