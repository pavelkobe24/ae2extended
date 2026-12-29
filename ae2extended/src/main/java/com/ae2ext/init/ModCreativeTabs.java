package com.ae2ext.init;

import com.ae2ext.AE2Extended;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AE2Extended.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ae2ext"))
                    .icon(() -> new ItemStack(ModItems.ITEM_CELL_64K.get()))
                    .displayItems((params, output) -> {
                        // Components
                        output.accept(ModItems.CELL_COMPONENT_1K.get());
                        output.accept(ModItems.CELL_COMPONENT_4K.get());
                        output.accept(ModItems.CELL_COMPONENT_16K.get());
                        output.accept(ModItems.CELL_COMPONENT_64K.get());
                        output.accept(ModItems.CELL_COMPONENT_256K.get());
                        output.accept(ModItems.CELL_COMPONENT_1024K.get());

                        // Item cells
                        output.accept(ModItems.ITEM_CELL_1K.get());
                        output.accept(ModItems.ITEM_CELL_4K.get());
                        output.accept(ModItems.ITEM_CELL_16K.get());
                        output.accept(ModItems.ITEM_CELL_64K.get());
                        output.accept(ModItems.ITEM_CELL_256K.get());
                        output.accept(ModItems.ITEM_CELL_1024K.get());
                        output.accept(ModItems.ITEM_CELL_1024K_63.get());

                        // Fluid cells
                        output.accept(ModItems.FLUID_CELL_1K.get());
                        output.accept(ModItems.FLUID_CELL_4K.get());
                        output.accept(ModItems.FLUID_CELL_16K.get());
                        output.accept(ModItems.FLUID_CELL_64K.get());
                        output.accept(ModItems.FLUID_CELL_256K.get());
                        output.accept(ModItems.FLUID_CELL_1024K.get());

                        // Machine & crafting storage
                        output.accept(ModItems.QUARTZ_CRYSTALIZER.get());
                        output.accept(ModItems.CRAFTING_STORAGE_1024K.get());
                        output.accept(ModItems.CRAFTING_ACCELERATOR_2.get());
                        output.accept(ModItems.CRAFTING_ACCELERATOR_4.get());
                        output.accept(ModItems.CRAFTING_ACCELERATOR_8.get());
                    })
                    .build());
}
