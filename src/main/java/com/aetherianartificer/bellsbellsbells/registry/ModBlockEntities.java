package com.aetherianartificer.bellsbellsbells.registry;

import com.aetherianartificer.bellsbellsbells.BellsBellsBells;
import com.aetherianartificer.bellsbellsbells.block.MaterialBellBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
//? if neoforge {
import net.neoforged.neoforge.registries.DeferredRegister;
//?} else if forge {
/*import net.minecraftforge.registries.DeferredRegister;
*///?}

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, BellsBellsBells.MOD_ID);

    public static final Supplier<BlockEntityType<MaterialBellBlockEntity>> MATERIAL_BELL =
            BLOCK_ENTITIES.register("material_bell", () ->
                    BlockEntityType.Builder.of(
                            MaterialBellBlockEntity::new,
                            ModBlocks.getAllBellBlocks()
                    ).build(null)
            );
}
