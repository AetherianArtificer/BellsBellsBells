package com.aetherianartificer.bellsbellsbells;

import com.aetherianartificer.bellsbellsbells.registry.ModBlockEntities;
import com.aetherianartificer.bellsbellsbells.registry.ModBlocks;
import com.aetherianartificer.bellsbellsbells.registry.ModCreativeTab;
import com.aetherianartificer.bellsbellsbells.registry.ModItems;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//?} else if forge {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BellsBellsBells.MOD_ID)
public class BellsBellsBells {
    public static final String MOD_ID = "bellsbellsbells";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    //? if neoforge {
    public BellsBellsBells(IEventBus modBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTab.CREATIVE_TABS.register(modBus);
        LOGGER.info("Bells Bells Bells loaded");
    }
    //?} else if forge {
    /*public BellsBellsBells() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTab.CREATIVE_TABS.register(modBus);
        LOGGER.info("Bells Bells Bells loaded");
    }
    *///?}
}
