package com.ae2ext.client;

import java.util.Map;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import appeng.api.client.StorageCellModels;
import appeng.block.crafting.AbstractCraftingUnitBlock;

import com.ae2ext.AE2Extended;
import com.ae2ext.block.crafting.ExtCraftingUnitType;
import com.ae2ext.init.ModBlocks;
import com.ae2ext.init.ModItems;
import com.ae2ext.init.ModMenus;
import com.ae2ext.menu.QuartzCrystalizerScreen;

@EventBusSubscriber(modid = AE2Extended.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClient {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.QUARTZ_CRYSTALIZER.get(), QuartzCrystalizerScreen::new);
    }

    /**
     * 3D-модели ячеек внутри ME Drive / ME Chest.
     * LED рисуется отдельно по CellState; здесь только «пластина» в слоте.
     *
     * Правильные id моделей AE2: block/drive/cells/{N}k_item_cell
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Extended 127-type cells
            registerDriveCell(ModItems.ITEM_CELL_1K.get(), "1k_item_cell");
            registerDriveCell(ModItems.ITEM_CELL_4K.get(), "4k_item_cell");
            registerDriveCell(ModItems.ITEM_CELL_16K.get(), "16k_item_cell");
            registerDriveCell(ModItems.ITEM_CELL_64K.get(), "64k_item_cell");
            registerDriveCell(ModItems.ITEM_CELL_256K.get(), "256k_item_cell");
            // 1024k нет в AE2 — берём 256k
            registerDriveCell(ModItems.ITEM_CELL_1024K.get(), "256k_item_cell");

            // 63-type BasicStorageCell 1024k
            registerDriveCell(ModItems.ITEM_CELL_1024K_63.get(), "256k_item_cell");

            // Fluid cells (если тоже нужны пластины в драйве)
            registerDriveCell(ModItems.FLUID_CELL_1K.get(), "1k_fluid_cell");
            registerDriveCell(ModItems.FLUID_CELL_4K.get(), "4k_fluid_cell");
            registerDriveCell(ModItems.FLUID_CELL_16K.get(), "16k_fluid_cell");
            registerDriveCell(ModItems.FLUID_CELL_64K.get(), "64k_fluid_cell");
            registerDriveCell(ModItems.FLUID_CELL_256K.get(), "256k_fluid_cell");
            registerDriveCell(ModItems.FLUID_CELL_1024K.get(), "256k_fluid_cell");
        });
    }

    private static void registerDriveCell(Item item, String ae2CellModel) {
        StorageCellModels.registerModel(item,
                ResourceLocation.fromNamespaceAndPath("ae2", "block/drive/cells/" + ae2CellModel));
    }

    @SubscribeEvent
    public static void onModelBake(ModelEvent.ModifyBakingResult event) {
        var textureGetter = event.getTextureGetter();
        var models = event.getModels();

        replaceFormed(models, textureGetter, ModBlocks.CRAFTING_STORAGE_1024K.get().defaultBlockState(),
                ExtCraftingUnitType.STORAGE_1024K);
        replaceFormed(models, textureGetter, ModBlocks.CRAFTING_ACCELERATOR_2.get().defaultBlockState(),
                ExtCraftingUnitType.ACCELERATOR_2);
        replaceFormed(models, textureGetter, ModBlocks.CRAFTING_ACCELERATOR_4.get().defaultBlockState(),
                ExtCraftingUnitType.ACCELERATOR_4);
        replaceFormed(models, textureGetter, ModBlocks.CRAFTING_ACCELERATOR_8.get().defaultBlockState(),
                ExtCraftingUnitType.ACCELERATOR_8);
    }

    private static void replaceFormed(
            Map<ModelResourceLocation, BakedModel> models,
            java.util.function.Function<net.minecraft.client.resources.model.Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> textureGetter,
            BlockState defaultState,
            ExtCraftingUnitType type) {

        BakedModel connected = new ExtCraftingUnitModelProvider(type).getBakedModel(textureGetter);

        for (boolean powered : new boolean[] { false, true }) {
            BlockState formed = defaultState
                    .setValue(AbstractCraftingUnitBlock.FORMED, true)
                    .setValue(AbstractCraftingUnitBlock.POWERED, powered);
            ModelResourceLocation key = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(formed);
            models.put(key, connected);
        }
    }
}
