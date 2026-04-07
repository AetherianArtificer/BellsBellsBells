package com.aetherianartificer.bellsbellsbells;

import net.minecraft.resources.ResourceLocation;

public final class ModRL {
    private ModRL() {}

    public static ResourceLocation of(String path) {
        //? if neoforge {
        return ResourceLocation.fromNamespaceAndPath(BellsBellsBells.MOD_ID, path);
        //?} else if forge {
        /*return new ResourceLocation(BellsBellsBells.MOD_ID, path);
        *///?}
    }

    public static ResourceLocation mc(String path) {
        //? if neoforge {
        return ResourceLocation.withDefaultNamespace(path);
        //?} else if forge {
        /*return new ResourceLocation(path);
        *///?}
    }
}
