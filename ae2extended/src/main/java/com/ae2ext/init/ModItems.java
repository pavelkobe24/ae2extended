package com.ae2ext.init;

import appeng.api.stacks.AEKeyType;
import appeng.items.materials.StorageComponentItem;
import appeng.items.storage.BasicStorageCell;
import com.ae2ext.AE2Extended;
import com.ae2ext.cell.ExtendedStorageCell;
import net.minecraft.world.item.BlockItem;
import appeng.block.crafting.CraftingBlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AE2Extended.MODID);

    // ========== Storage Components ==========
    // Standard sizes reimplemented for consistency + new tiers
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_1K =
            ITEMS.registerItem("cell_component_1k", p -> new StorageComponentItem(p, 1));
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_4K =
            ITEMS.registerItem("cell_component_4k", p -> new StorageComponentItem(p, 4));
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_16K =
            ITEMS.registerItem("cell_component_16k", p -> new StorageComponentItem(p, 16));
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_64K =
            ITEMS.registerItem("cell_component_64k", p -> new StorageComponentItem(p, 64));
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_256K =
            ITEMS.registerItem("cell_component_256k", p -> new StorageComponentItem(p, 256));
    public static final DeferredItem<StorageComponentItem> CELL_COMPONENT_1024K =
            ITEMS.registerItem("cell_component_1024k", p -> new StorageComponentItem(p, 1024));

    // ========== Item Storage Cells (127 types) ==========
    // BasicStorageCell(props, idleDrain, kilobytes, bytesPerType, totalTypes, keyType)
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_1K =
            ITEMS.registerItem("item_storage_cell_1k",
                    p -> new ExtendedStorageCell(p, 0.5, 1, 4, 127, AEKeyType.items()));
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_4K =
            ITEMS.registerItem("item_storage_cell_4k",
                    p -> new ExtendedStorageCell(p, 1.0, 4, 16, 127, AEKeyType.items()));
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_16K =
            ITEMS.registerItem("item_storage_cell_16k",
                    p -> new ExtendedStorageCell(p, 1.5, 16, 64, 127, AEKeyType.items()));
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_64K =
            ITEMS.registerItem("item_storage_cell_64k",
                    p -> new ExtendedStorageCell(p, 2.0, 64, 256, 127, AEKeyType.items()));
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_256K =
            ITEMS.registerItem("item_storage_cell_256k",
                    p -> new ExtendedStorageCell(p, 2.5, 256, 1024, 127, AEKeyType.items()));
    public static final DeferredItem<ExtendedStorageCell> ITEM_CELL_1024K =
            ITEMS.registerItem("item_storage_cell_1024k",
                    p -> new ExtendedStorageCell(p, 3.5, 1024, 4096, 127, AEKeyType.items()));
    // ========== Item Storage Cells (63 types) ==========
    public static final DeferredItem<BasicStorageCell> ITEM_CELL_1024K_63 =
            ITEMS.registerItem("item_storage_cell_1024k_63",
                    p -> new BasicStorageCell(p.stacksTo(1), 3.5, 1024, 4096, 63, AEKeyType.items()));


    // ========== Fluid Storage Cells (36 types) ==========
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_1K =
            ITEMS.registerItem("fluid_storage_cell_1k",
                    p -> new BasicStorageCell(p, 0.5, 1, 8, 36, AEKeyType.fluids()));
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_4K =
            ITEMS.registerItem("fluid_storage_cell_4k",
                    p -> new BasicStorageCell(p, 1.0, 4, 32, 36, AEKeyType.fluids()));
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_16K =
            ITEMS.registerItem("fluid_storage_cell_16k",
                    p -> new BasicStorageCell(p, 1.5, 16, 128, 36, AEKeyType.fluids()));
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_64K =
            ITEMS.registerItem("fluid_storage_cell_64k",
                    p -> new BasicStorageCell(p, 2.0, 64, 512, 36, AEKeyType.fluids()));
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_256K =
            ITEMS.registerItem("fluid_storage_cell_256k",
                    p -> new BasicStorageCell(p, 2.5, 256, 2048, 36, AEKeyType.fluids()));
    public static final DeferredItem<BasicStorageCell> FLUID_CELL_1024K =
            ITEMS.registerItem("fluid_storage_cell_1024k",
                    p -> new BasicStorageCell(p, 3.5, 1024, 8192, 36, AEKeyType.fluids()));

    // ========== Block Items ==========
    public static final DeferredItem<BlockItem> QUARTZ_CRYSTALIZER =
            ITEMS.registerItem("quartz_crystalizer",
                    p -> new BlockItem(ModBlocks.QUARTZ_CRYSTALIZER.get(), p));

    // Crafting storage block items (1024k)
    public static final DeferredItem<BlockItem> CRAFTING_STORAGE_1024K =
            ITEMS.registerItem("1024k_crafting_storage",
                    p -> new CraftingBlockItem(ModBlocks.CRAFTING_STORAGE_1024K.get(), p));

    // Co-processing units (2 / 4 / 8 threads)
    public static final DeferredItem<BlockItem> CRAFTING_ACCELERATOR_2 =
            ITEMS.registerItem("2_crafting_accelerator",
                    p -> new CraftingBlockItem(ModBlocks.CRAFTING_ACCELERATOR_2.get(), p));
    public static final DeferredItem<BlockItem> CRAFTING_ACCELERATOR_4 =
            ITEMS.registerItem("4_crafting_accelerator",
                    p -> new CraftingBlockItem(ModBlocks.CRAFTING_ACCELERATOR_4.get(), p));
    public static final DeferredItem<BlockItem> CRAFTING_ACCELERATOR_8 =
            ITEMS.registerItem("8_crafting_accelerator",
                    p -> new CraftingBlockItem(ModBlocks.CRAFTING_ACCELERATOR_8.get(), p));
}
