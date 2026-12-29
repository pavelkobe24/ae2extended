package com.ae2ext.init;

import com.ae2ext.block.entity.QuartzCrystalizerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = "ae2ext", bus = EventBusSubscriber.Bus.MOD)
public class ModCapabilities {
    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.QUARTZ_CRYSTALIZER.get(),
                (be, side) -> be.getEnergyCapability(side));

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.QUARTZ_CRYSTALIZER.get(),
                (be, side) -> be.getItemCapability(side));
    }
}
