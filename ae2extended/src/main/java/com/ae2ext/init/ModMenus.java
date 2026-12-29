package com.ae2ext.init;

import com.ae2ext.AE2Extended;
import com.ae2ext.menu.QuartzCrystalizerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AE2Extended.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<QuartzCrystalizerMenu>> QUARTZ_CRYSTALIZER =
            MENUS.register("quartz_crystalizer",
                    () -> IMenuTypeExtension.create(QuartzCrystalizerMenu::new));
}
