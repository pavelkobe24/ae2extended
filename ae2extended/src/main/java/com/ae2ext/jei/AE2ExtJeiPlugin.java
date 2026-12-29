package com.ae2ext.jei;

import com.ae2ext.AE2Extended;
import com.ae2ext.init.ModBlocks;
import com.ae2ext.init.ModItems;
import com.ae2ext.menu.QuartzCrystalizerScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@JeiPlugin
public class AE2ExtJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(AE2Extended.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new QuartzCrystalizerCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Регистрируем 4 рецепта переработки кварца
        registration.addRecipes(
                QuartzCrystalizerCategory.RECIPE_TYPE,
                QuartzCrystalizerCategory.CrystalizerRecipe.getAllRecipes()
        );

        // Инфо-вкладка для Quartz Crystalizer
        registration.addIngredientInfo(
                new ItemStack(ModBlocks.QUARTZ_CRYSTALIZER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.ae2ext.quartz_crystalizer.info")
        );

        // Все предметные ячейки на 127 типов
        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.ITEM_CELL_1K.get()),
                        new ItemStack(ModItems.ITEM_CELL_4K.get()),
                        new ItemStack(ModItems.ITEM_CELL_16K.get()),
                        new ItemStack(ModItems.ITEM_CELL_64K.get()),
                        new ItemStack(ModItems.ITEM_CELL_256K.get()),
                        new ItemStack(ModItems.ITEM_CELL_1024K.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.ae2ext.item_cell_127.info")
        );

        // Предметные ячейки на 63 типа
        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.ITEM_CELL_1024K_63.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.ae2ext.item_cell_63.info")
        );

        // Все жидкостные ячейки на 36 типов
        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.FLUID_CELL_1K.get()),
                        new ItemStack(ModItems.FLUID_CELL_4K.get()),
                        new ItemStack(ModItems.FLUID_CELL_16K.get()),
                        new ItemStack(ModItems.FLUID_CELL_64K.get()),
                        new ItemStack(ModItems.FLUID_CELL_256K.get()),
                        new ItemStack(ModItems.FLUID_CELL_1024K.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.ae2ext.fluid_cell.info")
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // Привязываем машину к её собственной категории рецептов вместо верстака
        registration.addRecipeCatalyst(
                new ItemStack(ModBlocks.QUARTZ_CRYSTALIZER.get()),
                QuartzCrystalizerCategory.RECIPE_TYPE
        );
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // Клик по стрелке прогресса (x=76, y=36, w=24, h=15) открывает рецепты кристаллизатора
        registration.addRecipeClickArea(
                QuartzCrystalizerScreen.class,
                76, 36, 24, 15,
                QuartzCrystalizerCategory.RECIPE_TYPE
        );
    }
}
