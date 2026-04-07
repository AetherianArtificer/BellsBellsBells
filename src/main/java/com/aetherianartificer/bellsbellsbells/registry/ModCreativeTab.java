package com.aetherianartificer.bellsbellsbells.registry;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.BellsBellsBells;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if neoforge {
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else if forge {
/*import net.minecraftforge.registries.DeferredRegister;
*///?}

import java.util.function.Supplier;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BellsBellsBells.MOD_ID);

    public static final Supplier<CreativeModeTab> BELLS_TAB = CREATIVE_TABS.register("bells_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.bellsbellsbells"))
                    .icon(() -> new ItemStack(Items.BELL))
                    .displayItems((params, output) -> {
                        // Vanilla golden bell first
                        output.accept(Items.BELL);
                        // Then all modded bells
                        for (BellMaterial material : BellMaterial.values()) {
                            output.accept(ModItems.getBellItem(material));
                        }
                    })
                    .build()
    );
}
