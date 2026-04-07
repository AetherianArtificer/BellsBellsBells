package com.aetherianartificer.bellsbellsbells.event;

import com.aetherianartificer.bellsbellsbells.BellMaterial;
import com.aetherianartificer.bellsbellsbells.BellsBellsBells;
import com.aetherianartificer.bellsbellsbells.ModRL;
import com.aetherianartificer.bellsbellsbells.block.MaterialBellBlockEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.CommandStorage;
import org.jetbrains.annotations.Nullable;

public class BellRingEventHandler {
    private static final ResourceLocation STORAGE_ID = ModRL.of("ring_event");

    public static void onBellRing(Level level, BlockPos pos, BellMaterial material,
                                   MaterialBellBlockEntity bellEntity, @Nullable Player player) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        MinecraftServer server = serverLevel.getServer();
        CommandStorage storage = server.getCommandStorage();

        // Write event data to data storage for datapacks to read
        CompoundTag eventData = new CompoundTag();
        eventData.put("pos", new IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()}));
        eventData.putString("material", material.getName());
        eventData.putInt("ring_count", bellEntity.getRingCount());
        eventData.putBoolean("first_ring", bellEntity.isFirstRing());
        eventData.putString("dimension", serverLevel.dimension().location().toString());
        if (player != null) {
            eventData.putUUID("player", player.getUUID());
            eventData.putString("player_name", player.getGameProfile().getName());
        }
        storage.set(STORAGE_ID, eventData);

        // Execute general bell ring function tag
        runFunctionTag(server, serverLevel, pos, "on_bell_ring");

        // Execute category-specific function tag (wood, stone, metal, gem)
        runFunctionTag(server, serverLevel, pos, "on_" + material.getCategory() + "_bell_ring");

        // Execute first-ring-only function tag
        if (bellEntity.isFirstRing()) {
            runFunctionTag(server, serverLevel, pos, "on_first_ring");
        }
    }

    public static void onVanillaBellRing(Level level, BlockPos pos, @Nullable Player player) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        MinecraftServer server = serverLevel.getServer();
        CommandStorage storage = server.getCommandStorage();

        CompoundTag eventData = new CompoundTag();
        eventData.put("pos", new IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()}));
        eventData.putString("material", "gold");
        eventData.putInt("ring_count", -1); // vanilla bell has no ring tracking
        eventData.putBoolean("first_ring", false);
        eventData.putString("dimension", serverLevel.dimension().location().toString());
        if (player != null) {
            eventData.putUUID("player", player.getUUID());
            eventData.putString("player_name", player.getGameProfile().getName());
        }
        storage.set(STORAGE_ID, eventData);

        runFunctionTag(server, serverLevel, pos, "on_bell_ring");
        runFunctionTag(server, serverLevel, pos, "on_gold_bell_ring");
    }

    private static void runFunctionTag(MinecraftServer server, ServerLevel level, BlockPos pos, String tagName) {
        ResourceLocation tagId = ModRL.of(tagName);
        var functionTag = server.getFunctions().getTag(tagId);
        if (functionTag.isEmpty()) return;

        CommandSourceStack source = server.createCommandSourceStack()
                .withLevel(level)
                .withPosition(net.minecraft.world.phys.Vec3.atCenterOf(pos))
                .withSuppressedOutput();

        for (var function : functionTag) {
            server.getFunctions().execute(function, source);
        }
    }
}
