package com.aetherianartificer.bellsbellsbells;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public enum BellMaterial {
    // Wood variants — Do (C, low octave), pitch 0.5
    OAK("oak", "wood", 1.0f, 1.5f, MapColor.WOOD, SoundType.WOOD, false, 0.5f),
    SPRUCE("spruce", "wood", 1.0f, 1.5f, MapColor.PODZOL, SoundType.WOOD, false, 0.5f),
    BIRCH("birch", "wood", 1.0f, 1.5f, MapColor.SAND, SoundType.WOOD, false, 0.5f),
    JUNGLE("jungle", "wood", 1.0f, 1.5f, MapColor.DIRT, SoundType.WOOD, false, 0.5f),
    ACACIA("acacia", "wood", 1.0f, 1.5f, MapColor.COLOR_ORANGE, SoundType.WOOD, false, 0.5f),
    DARK_OAK("dark_oak", "wood", 1.0f, 1.5f, MapColor.COLOR_BROWN, SoundType.WOOD, false, 0.5f),
    MANGROVE("mangrove", "wood", 1.0f, 1.5f, MapColor.COLOR_RED, SoundType.WOOD, false, 0.5f),
    CHERRY("cherry", "wood", 1.0f, 1.5f, MapColor.TERRACOTTA_WHITE, SoundType.CHERRY_WOOD, false, 0.5f),
    BAMBOO("bamboo", "wood", 1.0f, 1.5f, MapColor.COLOR_YELLOW, SoundType.BAMBOO_WOOD, false, 0.5f),
    CRIMSON("crimson", "wood", 1.0f, 1.5f, MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD, false, 0.5f),
    WARPED("warped", "wood", 1.0f, 1.5f, MapColor.WARPED_STEM, SoundType.NETHER_WOOD, false, 0.5f),

    // Stone variants — Re (D), pitch 0.561
    STONE("stone", "stone", 2.0f, 6.0f, MapColor.STONE, SoundType.STONE, true, 0.561f),
    DEEPSLATE("deepslate", "stone", 3.0f, 6.0f, MapColor.DEEPSLATE, SoundType.DEEPSLATE, true, 0.561f),
    GRANITE("granite", "stone", 2.0f, 6.0f, MapColor.DIRT, SoundType.STONE, true, 0.561f),
    DIORITE("diorite", "stone", 2.0f, 6.0f, MapColor.QUARTZ, SoundType.STONE, true, 0.561f),
    ANDESITE("andesite", "stone", 2.0f, 6.0f, MapColor.STONE, SoundType.STONE, true, 0.561f),
    SANDSTONE("sandstone", "stone", 2.0f, 6.0f, MapColor.SAND, SoundType.STONE, true, 0.561f),
    RED_SANDSTONE("red_sandstone", "stone", 2.0f, 6.0f, MapColor.COLOR_ORANGE, SoundType.STONE, true, 0.561f),
    BLACKSTONE("blackstone", "stone", 2.0f, 6.0f, MapColor.COLOR_BLACK, SoundType.STONE, true, 0.561f),
    END_STONE("end_stone", "stone", 3.0f, 9.0f, MapColor.SAND, SoundType.STONE, true, 0.561f),
    PRISMARINE("prismarine", "stone", 2.0f, 6.0f, MapColor.COLOR_CYAN, SoundType.STONE, true, 0.561f),

    // Metal variants
    COPPER("copper", "metal", 3.0f, 6.0f, MapColor.COLOR_ORANGE, SoundType.COPPER, true, 0.63f),   // Mi (E)
    IRON("iron", "metal", 4.0f, 6.0f, MapColor.METAL, SoundType.METAL, true, 0.667f),              // Fa (F)

    // Gem/Rare variants
    DIAMOND("diamond", "gem", 5.0f, 6.0f, MapColor.DIAMOND, SoundType.METAL, true, 1.122f),         // La (A)
    NETHERITE("netherite", "gem", 50.0f, 1200.0f, MapColor.COLOR_BLACK, SoundType.NETHERITE_BLOCK, true, 1.26f); // Si (B)

    private final String name;
    private final String category;
    private final float hardness;
    private final float resistance;
    private final MapColor mapColor;
    private final SoundType soundType;
    private final boolean requiresTool;
    private final float pitch;

    BellMaterial(String name, String category, float hardness, float resistance, MapColor mapColor, SoundType soundType, boolean requiresTool, float pitch) {
        this.name = name;
        this.category = category;
        this.hardness = hardness;
        this.resistance = resistance;
        this.mapColor = mapColor;
        this.soundType = soundType;
        this.requiresTool = requiresTool;
        this.pitch = pitch;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public float getHardness() { return hardness; }
    public float getResistance() { return resistance; }
    public MapColor getMapColor() { return mapColor; }
    public SoundType getSoundType() { return soundType; }
    public boolean requiresTool() { return requiresTool; }
    public float getPitch() { return pitch; }

    public String getBlockId() { return name + "_bell"; }
    public String getTranslationKey() { return "block.bellsbellsbells." + name + "_bell"; }
}
