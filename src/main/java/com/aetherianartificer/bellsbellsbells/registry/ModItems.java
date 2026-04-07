package com.aetherianartificer.bellsbellsbells.registry;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.BellsBellsBells;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if neoforge {
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else if forge {
/*import net.minecraftforge.registries.DeferredRegister;
*///?}

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, BellsBellsBells.MOD_ID);

    private static final Map<BellMaterial, Supplier<BlockItem>> BELL_ITEMS = new EnumMap<>(BellMaterial.class);

    static {
        for (BellMaterial material : BellMaterial.values()) {
            Supplier<BlockItem> item = ITEMS.register(material.getBlockId(),
                    () -> new BlockItem(ModBlocks.getBellBlock(material), new Item.Properties()));
            BELL_ITEMS.put(material, item);
        }
    }

    public static BlockItem getBellItem(BellMaterial material) {
        return BELL_ITEMS.get(material).get();
    }
}
