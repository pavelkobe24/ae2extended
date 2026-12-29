package com.ae2ext;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import com.ae2ext.init.ModBlockEntities;
import com.ae2ext.init.ModBlocks;
import com.ae2ext.init.ModCreativeTabs;
import com.ae2ext.init.ModItems;
import com.ae2ext.init.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AE2Extended.MODID)
public class AE2Extended {
    public static final String MODID = "ae2ext";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public AE2Extended(IEventBus modEventBus) {
        // Order matters: blocks before block entities (BE registration calls ModBlocks.*.get())
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.ae2ext.cell.CellRegistration.register();

            Upgrades.add(AEItems.SPEED_CARD, ModItems.QUARTZ_CRYSTALIZER, 4,
                    "group.ae2ext.quartz_crystalizer");

            LOGGER.info("AE2 Extended cells and upgrades registered");
        });
    }
}
