package com.aetherianartificer.bellsbellsbells;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public enum BellMaterial {
    WOOD("wood", 1.0f, 1.5f, MapColor.WOOD, SoundType.WOOD, false, 0.5f),          // Do (C, low octave)
    STONE("stone", 2.0f, 6.0f, MapColor.STONE, SoundType.STONE, true, 0.561f),    // Re (D)
    COPPER("copper", 3.0f, 6.0f, MapColor.COLOR_ORANGE, SoundType.COPPER, true, 0.63f), // Mi (E)
    IRON("iron", 4.0f, 6.0f, MapColor.METAL, SoundType.METAL, true, 0.667f),      // Fa (F)
    DIAMOND("diamond", 5.0f, 6.0f, MapColor.DIAMOND, SoundType.METAL, true, 1.122f), // La (A)
    NETHERITE("netherite", 50.0f, 1200.0f, MapColor.COLOR_BLACK, SoundType.NETHERITE_BLOCK, true, 1.26f); // Si (B)

    private final String name;
    private final float hardness;
    private final float resistance;
    private final MapColor mapColor;
    private final SoundType soundType;
    private final boolean requiresTool;
    private final float pitch;

    BellMaterial(String name, float hardness, float resistance, MapColor mapColor, SoundType soundType, boolean requiresTool, float pitch) {
        this.name = name;
        this.hardness = hardness;
        this.resistance = resistance;
        this.mapColor = mapColor;
        this.soundType = soundType;
        this.requiresTool = requiresTool;
        this.pitch = pitch;
    }

    public String getName() { return name; }
    public float getHardness() { return hardness; }
    public float getResistance() { return resistance; }
    public MapColor getMapColor() { return mapColor; }
    public SoundType getSoundType() { return soundType; }
    public boolean requiresTool() { return requiresTool; }
    public float getPitch() { return pitch; }

    public String getBlockId() { return name + "_bell"; }
    public String getTranslationKey() { return "block.bellsbellsbells." + name + "_bell"; }
}
