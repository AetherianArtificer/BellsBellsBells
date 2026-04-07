package com.aetherianartificer.bellsbellsbells.mixin;

import com.aetherianartificer.bellsbellsbells.block.MaterialBellBlock;
import com.aetherianartificer.bellsbellsbells.event.BellRingEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(BellBlock.class)
public class BellBlockMixin {
    //? if neoforge {
    @Inject(method = "attemptToRing(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
            at = @At("RETURN"))
    //?} else if forge {
    /*@Inject(method = "m_152188_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
            at = @At("RETURN"), remap = false)
    *///?}
    private void bellsbellsbells$onBellRing(@Nullable Entity entity, Level level, BlockPos pos,
                                            @Nullable Direction direction, CallbackInfoReturnable<Boolean> cir) {
        // Only fire for vanilla bells — MaterialBellBlock handles its own events
        if ((Object) this instanceof MaterialBellBlock) return;
        if (!level.isClientSide && cir.getReturnValue()) {
            Player player = entity instanceof Player p ? p : null;
            BellRingEventHandler.onVanillaBellRing(level, pos, player);
        }
    }
}
