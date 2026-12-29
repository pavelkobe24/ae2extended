package com.ae2ext.init;

import java.util.concurrent.atomic.AtomicReference;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.crafting.CraftingBlockEntity;
import com.ae2ext.AE2Extended;
import com.ae2ext.block.entity.ExtCraftingBlockEntity;
import com.ae2ext.block.entity.QuartzCrystalizerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2Extended.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuartzCrystalizerBlockEntity>> QUARTZ_CRYSTALIZER =
            BLOCK_ENTITIES.register("quartz_crystalizer",
                    () -> BlockEntityType.Builder.of(QuartzCrystalizerBlockEntity::new,
                            ModBlocks.QUARTZ_CRYSTALIZER.get()).build(null));

    /**
     * Type is BlockEntityType&lt;CraftingBlockEntity&gt; but factory creates ExtCraftingBlockEntity.
     * This keeps AEBaseEntityBlock&lt;CraftingBlockEntity&gt;.setBlockEntity happy while
     * still using our subclass that always exposes sides.
     */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftingBlockEntity>> CRAFTING_UNIT =
            BLOCK_ENTITIES.register("crafting_unit", () -> {
                AtomicReference<BlockEntityType<CraftingBlockEntity>> typeRef = new AtomicReference<>();

                BlockEntityType<CraftingBlockEntity> type = BlockEntityType.Builder.<CraftingBlockEntity>of(
                        (pos, state) -> new ExtCraftingBlockEntity(typeRef.get(), pos, state),
                        ModBlocks.CRAFTING_STORAGE_1024K.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_2.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_4.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_8.get()
                ).build(null);

                typeRef.set(type);

                net.minecraft.world.level.block.entity.BlockEntityTicker<CraftingBlockEntity> serverTicker =
                        (level, pos, state, be) -> {
                            if (be instanceof ExtCraftingBlockEntity ext) {
                                ext.tickConnect();
                            }
                        };

                @SuppressWarnings("unchecked")
                AEBaseEntityBlock<CraftingBlockEntity>[] blocks = new AEBaseEntityBlock[] {
                        ModBlocks.CRAFTING_STORAGE_1024K.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_2.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_4.get(),
                        ModBlocks.CRAFTING_ACCELERATOR_8.get()
                };

                for (var block : blocks) {
                    // Use CraftingBlockEntity.class so getBlockEntity() instanceof checks pass
                    block.setBlockEntity(CraftingBlockEntity.class, type, null, serverTicker);
                }

                //AEBaseBlockEntity.registerBlockEntityItem(type, ModItems.CRAFTING_STORAGE_512K.get());

                return type;
            });
}
