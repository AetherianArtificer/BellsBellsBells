package com.aetherianartificer.bellsbellsbells.registry;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.BellsBellsBells;
import com.aetherianartificer.bellsbellsbells.block.MaterialBellBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
//? if neoforge {
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else if forge {
/*import net.minecraftforge.registries.DeferredRegister;
*///?}

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, BellsBellsBells.MOD_ID);

    private static final Map<BellMaterial, Supplier<MaterialBellBlock>> BELL_BLOCKS = new EnumMap<>(BellMaterial.class);

    static {
        for (BellMaterial material : BellMaterial.values()) {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .mapColor(material.getMapColor())
                    .strength(material.getHardness(), material.getResistance())
                    .sound(material.getSoundType())
                    .noOcclusion();
            if (material.requiresTool()) {
                props = props.requiresCorrectToolForDrops();
            }

            final BlockBehaviour.Properties finalProps = props;
            Supplier<MaterialBellBlock> block = BLOCKS.register(material.getBlockId(),
                    () -> new MaterialBellBlock(finalProps, material));
            BELL_BLOCKS.put(material, block);
        }
    }

    public static MaterialBellBlock getBellBlock(BellMaterial material) {
        return BELL_BLOCKS.get(material).get();
    }

    public static Block[] getAllBellBlocks() {
        return BELL_BLOCKS.values().stream()
                .map(Supplier::get)
                .toArray(Block[]::new);
    }
}
