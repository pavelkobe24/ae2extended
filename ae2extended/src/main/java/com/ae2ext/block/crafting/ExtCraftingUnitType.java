package com.ae2ext.block.crafting;

import com.ae2ext.init.ModItems;
import net.minecraft.world.item.Item;
import appeng.block.crafting.ICraftingUnitType;

/**
 * Crafting CPU unit types for AE2 Extended.
 * Accelerators provide 2 / 4 / 8 co-processor threads.
 * Storage provides 1024k bytes for the multiblock CPU.
 */
public enum ExtCraftingUnitType implements ICraftingUnitType {
    STORAGE_1024K(1024, 0),
    ACCELERATOR_2(0, 2),
    ACCELERATOR_4(0, 4),
    ACCELERATOR_8(0, 8);

    private final int storageKb;
    private final int threads;

    ExtCraftingUnitType(int storageKb, int threads) {
        this.storageKb = storageKb;
        this.threads = threads;
    }

    @Override
    public long getStorageBytes() {
        return 1024L * this.storageKb;
    }

    @Override
    public int getAcceleratorThreads() {
        // AE2 hard-limit is 16 threads per single block
        return this.threads;
    }

    @Override
    public Item getItemFromType() {
        return switch (this) {
            case STORAGE_1024K -> ModItems.CRAFTING_STORAGE_1024K.get();
            case ACCELERATOR_2 -> ModItems.CRAFTING_ACCELERATOR_2.get();
            case ACCELERATOR_4 -> ModItems.CRAFTING_ACCELERATOR_4.get();
            case ACCELERATOR_8 -> ModItems.CRAFTING_ACCELERATOR_8.get();
        };
    }
}
