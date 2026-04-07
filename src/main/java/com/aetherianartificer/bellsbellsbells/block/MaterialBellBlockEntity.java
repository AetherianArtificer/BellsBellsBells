package com.aetherianartificer.bellsbellsbells.block;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
//? if neoforge {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialBellBlockEntity extends BellBlockEntity {
    private BellMaterial material;
    private int ringCount;
    private long lastRingTick;
    private CompoundTag customData = new CompoundTag();

    public MaterialBellBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        this.material = BellMaterial.IRON;
    }

    public MaterialBellBlockEntity(BlockPos pos, BlockState state, BellMaterial material) {
        super(pos, state);
        this.material = material;
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.MATERIAL_BELL.get();
    }

    public void onRing(long gameTick) {
        this.ringCount++;
        this.lastRingTick = gameTick;
        setChanged();
    }

    public BellMaterial getMaterial() { return material; }
    public int getRingCount() { return ringCount; }
    public long getLastRingTick() { return lastRingTick; }
    public CompoundTag getCustomData() { return customData; }

    public boolean isFirstRing() { return ringCount == 1; }

    //? if neoforge {
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveBellData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadBellData(tag);
    }
    //?} else if forge {
    /*@Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveBellData(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        loadBellData(tag);
    }
    *///?}

    private void saveBellData(CompoundTag tag) {
        tag.putString("Material", material.getName());
        tag.putInt("RingCount", ringCount);
        tag.putLong("LastRingTick", lastRingTick);
        if (!customData.isEmpty()) {
            tag.put("CustomData", customData.copy());
        }
    }

    private void loadBellData(CompoundTag tag) {
        String materialName = tag.getString("Material");
        for (BellMaterial m : BellMaterial.values()) {
            if (m.getName().equals(materialName)) {
                this.material = m;
                break;
            }
        }
        this.ringCount = tag.getInt("RingCount");
        this.lastRingTick = tag.getLong("LastRingTick");
        if (tag.contains("CustomData")) {
            this.customData = tag.getCompound("CustomData").copy();
        }
    }

    // Delegate to vanilla's public static tick methods — they handle animation + raider glow
    public static void tickClient(Level level, BlockPos pos, BlockState state, MaterialBellBlockEntity entity) {
        BellBlockEntity.clientTick(level, pos, state, entity);
    }

    public static void tickServer(Level level, BlockPos pos, BlockState state, MaterialBellBlockEntity entity) {
        BellBlockEntity.serverTick(level, pos, state, entity);
    }
}
