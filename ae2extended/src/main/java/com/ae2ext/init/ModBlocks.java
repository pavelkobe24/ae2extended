package com.ae2ext.init;

import appeng.block.crafting.CraftingUnitBlock;
import com.ae2ext.AE2Extended;
import com.ae2ext.block.QuartzCrystalizerBlock;
import com.ae2ext.block.crafting.ExtCraftingUnitType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AE2Extended.MODID);

    public static final DeferredBlock<QuartzCrystalizerBlock> QUARTZ_CRYSTALIZER =
            BLOCKS.register("quartz_crystalizer",
                    () -> new QuartzCrystalizerBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.5f, 6f)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL)
                            .noOcclusion()));

    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_STORAGE_1024K =
            BLOCKS.register("1024k_crafting_storage",
                    () -> new CraftingUnitBlock(ExtCraftingUnitType.STORAGE_1024K));

    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_2 =
            BLOCKS.register("2_crafting_accelerator",
                    () -> new CraftingUnitBlock(ExtCraftingUnitType.ACCELERATOR_2));

    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_4 =
            BLOCKS.register("4_crafting_accelerator",
                    () -> new CraftingUnitBlock(ExtCraftingUnitType.ACCELERATOR_4));

    public static final DeferredBlock<CraftingUnitBlock> CRAFTING_ACCELERATOR_8 =
            BLOCKS.register("8_crafting_accelerator",
                    () -> new CraftingUnitBlock(ExtCraftingUnitType.ACCELERATOR_8));
}
