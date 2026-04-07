package com.aetherianartificer.bellsbellsbells.block;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.event.BellRingEventHandler;
import com.aetherianartificer.bellsbellsbells.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public class MaterialBellBlock extends BellBlock {
    private final BellMaterial material;

    public MaterialBellBlock(Properties properties, BellMaterial material) {
        super(properties);
        this.material = material;
    }

    public BellMaterial getMaterial() {
        return material;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MaterialBellBlockEntity(pos, state, material);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0f, material.getPitch());
        }
    }

    @Override
    public boolean attemptToRing(@Nullable Entity entity, Level level, BlockPos pos, @Nullable Direction direction) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!level.isClientSide && be instanceof MaterialBellBlockEntity bellEntity) {
            if (direction == null) {
                direction = level.getBlockState(pos).getValue(FACING);
            }

            // Trigger vanilla ring animation and raider detection
            bellEntity.onHit(direction);

            // Play vanilla bell sound at material-specific pitch (Do-Re-Mi scale)
            level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0f, material.getPitch());

            // Fire vanilla game event (villager gathering, sculk sensors, etc.)
            level.gameEvent(entity, GameEvent.BLOCK_CHANGE, pos);

            // Update our ring state tracking
            bellEntity.onRing(level.getGameTime());

            // Fire datapack event hooks
            Player player = entity instanceof Player p ? p : null;
            BellRingEventHandler.onBellRing(level, pos, material, bellEntity, player);

            return true;
        }
        return false;
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.MATERIAL_BELL.get(),
                level.isClientSide
                        ? MaterialBellBlockEntity::tickClient
                        : MaterialBellBlockEntity::tickServer);
    }
}
