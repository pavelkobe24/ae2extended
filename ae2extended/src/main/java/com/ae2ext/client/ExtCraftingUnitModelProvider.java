package com.ae2ext.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

import appeng.client.render.crafting.AbstractCraftingUnitModelProvider;
import appeng.client.render.crafting.LightBakedModel;
import appeng.core.AppEng;

import com.ae2ext.block.crafting.ExtCraftingUnitType;

/**
 * Materials + bake for AE2-style connected crafting cubes using our light textures.
 */
public class ExtCraftingUnitModelProvider extends AbstractCraftingUnitModelProvider<ExtCraftingUnitType> {

    private static final List<Material> MATERIALS = new ArrayList<>();

    private static final Material RING_CORNER = ae2("ring_corner");
    private static final Material RING_SIDE_HOR = ae2("ring_side_hor");
    private static final Material RING_SIDE_VER = ae2("ring_side_ver");
    private static final Material LIGHT_BASE = ae2ext("light_base");

    private static final Material LIGHT_1024K = ae2ext("1024k_crafting_storage_light");
    private static final Material LIGHT_ACCEL_2 = ae2ext("2_crafting_accelerator_light");
    private static final Material LIGHT_ACCEL_4 = ae2ext("4_crafting_accelerator_light");
    private static final Material LIGHT_ACCEL_8 = ae2ext("8_crafting_accelerator_light");

    public ExtCraftingUnitModelProvider(ExtCraftingUnitType type) {
        super(type);
    }

    @Override
    public List<Material> getMaterials() {
        return Collections.unmodifiableList(MATERIALS);
    }

    private Material lightForType() {
        return switch (type) {
            case STORAGE_1024K -> LIGHT_1024K;
            case ACCELERATOR_2 -> LIGHT_ACCEL_2;
            case ACCELERATOR_4 -> LIGHT_ACCEL_4;
            case ACCELERATOR_8 -> LIGHT_ACCEL_8;
        };
    }

    @Override
    public BakedModel getBakedModel(Function<Material, TextureAtlasSprite> spriteGetter) {
        return new LightBakedModel(
                spriteGetter.apply(RING_CORNER),
                spriteGetter.apply(RING_SIDE_HOR),
                spriteGetter.apply(RING_SIDE_VER),
                spriteGetter.apply(LIGHT_BASE),
                spriteGetter.apply(lightForType()));
    }

    private static Material ae2(String name) {
        var mat = new Material(TextureAtlas.LOCATION_BLOCKS, AppEng.makeId("block/crafting/" + name));
        MATERIALS.add(mat);
        return mat;
    }

    private static Material ae2ext(String name) {
        var mat = new Material(TextureAtlas.LOCATION_BLOCKS,
                ResourceLocation.fromNamespaceAndPath("ae2ext", "block/crafting/" + name));
        MATERIALS.add(mat);
        return mat;
    }
}
