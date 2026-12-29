package com.ae2ext.jei;

import appeng.core.definitions.AEBlocks;
import com.ae2ext.AE2Extended;
import com.ae2ext.block.entity.QuartzCrystalizerBlockEntity;
import com.ae2ext.init.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class QuartzCrystalizerCategory implements IRecipeCategory<QuartzCrystalizerCategory.CrystalizerRecipe> {

    public static final RecipeType<CrystalizerRecipe> RECIPE_TYPE =
            RecipeType.create(AE2Extended.MODID, "quartz_crystalizing", CrystalizerRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawableAnimated arrow;

    public QuartzCrystalizerCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(136, 46);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.QUARTZ_CRYSTALIZER.get()));
        this.slotDrawable = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.drawableBuilder(
                        ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png"),
                        176, 14, 24, 17)
                .buildAnimated(QuartzCrystalizerBlockEntity.PROCESS_TIME, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public RecipeType<CrystalizerRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.ae2ext.quartz_crystalizer");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CrystalizerRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 10)
                .setBackground(slotDrawable, -1, -1)
                .addItemStack(recipe.input());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 76, 10)
                .setBackground(slotDrawable, -1, -1)
                .addItemStack(recipe.clusterOutput());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 98, 10)
                .setBackground(slotDrawable, -1, -1)
                .addItemStack(recipe.blockOutput());
    }

    @Override
    public void draw(CrystalizerRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        arrow.draw(guiGraphics, 40, 10);
        Component energyText = Component.literal(String.format("%,d FE (%d s)",
                QuartzCrystalizerBlockEntity.ENERGY_PER_OPERATION,
                QuartzCrystalizerBlockEntity.PROCESS_TIME / 20));
        guiGraphics.drawString(Minecraft.getInstance().font, energyText, 10, 34, 0xFF555555, false);
    }

    public record CrystalizerRecipe(ItemStack input, ItemStack clusterOutput, ItemStack blockOutput) {
        public static List<CrystalizerRecipe> getAllRecipes() {
            ItemStack quartzBlock = new ItemStack(AEBlocks.QUARTZ_BLOCK.asItem(), 1);
            return List.of(
                    new CrystalizerRecipe(AEBlocks.FLAWLESS_BUDDING_QUARTZ.stack(), AEBlocks.QUARTZ_CLUSTER.stack(16), quartzBlock),
                    new CrystalizerRecipe(AEBlocks.FLAWED_BUDDING_QUARTZ.stack(), AEBlocks.QUARTZ_CLUSTER.stack(12), quartzBlock),
                    new CrystalizerRecipe(AEBlocks.CHIPPED_BUDDING_QUARTZ.stack(), AEBlocks.QUARTZ_CLUSTER.stack(8), quartzBlock),
                    new CrystalizerRecipe(AEBlocks.DAMAGED_BUDDING_QUARTZ.stack(), AEBlocks.QUARTZ_CLUSTER.stack(4), quartzBlock)
            );
        }
    }
}
